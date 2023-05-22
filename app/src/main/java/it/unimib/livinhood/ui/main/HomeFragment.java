package it.unimib.livinhood.ui.main;

import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_PAGE_SIZE_VALUE;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.NewsRecyclerViewAdapter;
import it.unimib.livinhood.data.repository.news.INewsRepositoryWithLiveData;
import it.unimib.livinhood.databinding.FragmentHomeBinding;
import it.unimib.livinhood.model.News;
import it.unimib.livinhood.model.NewsApiResponse;
import it.unimib.livinhood.model.NewsResponse;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.util.ErrorMessagesUtil;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;

/**
 * Fragment that shows the news associated with a Country.
 */
public class HomeFragment extends Fragment {

    private static final String TAG = HomeFragment.class.getSimpleName();

    private FragmentHomeBinding fragmentHomeBinding;

    private List<News> newsList;
    private NewsRecyclerViewAdapter newsRecyclerViewAdapter;
    private NewsViewModel newsViewModel;
    private SharedPreferencesUtil sharedPreferencesUtil;

    private int totalItemCount; // Total number of news
    private int lastVisibleItem; // The position of the last visible news item
    private int visibleItemCount; // Number or total visible news items

    // Based on this value, the process of loading more news is anticipated or postponed
    // Look at the if condition at line 237 to see how it is used
    private final int threshold = 1;

    private String actionBarTitle = null;
    //private Toolbar toolbar;

    public HomeFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment.
     *
     * @return A new instance of fragment HomeFragment.
     */
    public static HomeFragment newInstance() {
        return new HomeFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedPreferencesUtil = new SharedPreferencesUtil(requireActivity().getApplication());

        INewsRepositoryWithLiveData newsRepositoryWithLiveData =
                ServiceLocator.getInstance().getNewsRepository(
                        requireActivity().getApplication(),
                        requireActivity().getApplication().getResources().getBoolean(R.bool.debug_mode)
                );

        if (newsRepositoryWithLiveData != null) {
            // This is the way to create a ViewModel with custom parameters
            // (see NewsViewModelFactory class for the implementation details)
            newsViewModel = new ViewModelProvider(
                    requireActivity(),
                    new NewsViewModelFactory(newsRepositoryWithLiveData)).get(NewsViewModel.class);
        } else {
            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                    getString(R.string.unexpected_error), Snackbar.LENGTH_SHORT).show();
        }
        newsList = new ArrayList<>();

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        fragmentHomeBinding = FragmentHomeBinding.inflate(inflater, container, false);

        /*toolbar = getActivity().findViewById(R.id.top_appbar);
        toolbar.setVisibility(View.GONE);
*/
        return fragmentHomeBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        actionBarTitle = "Bicocca";

        ((MainActivityWithBottomNavigationView) getActivity()).getSupportActionBar().setTitle(actionBarTitle);

        String country = "IT";

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menu.clear();
                // It adds the menu item in the toolbar
                menuInflater.inflate(R.menu.top_app_bar_home, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                return false;
            }
        });

        /*final ImageView buttonNextHome = view.findViewById(R.id.imageview_see_details);
        buttonNextHome.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(
                    R.id.action_fragment_home_to_detailsHomeFragment);
        });*/

        RecyclerView recyclerViewCountryNews = view.findViewById(R.id.recyclerview_home);
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(requireContext(),
                        LinearLayoutManager.VERTICAL, false);

        // Use one of these three methods to get the list of News
        // 1) getNewsListWithJsonReader(), 2) getNewsListJSONObjectArray(),
        // 3) getNewsListWithWithGSon()
        //List<News> newsList = getNewsListWithWithGSon();

        newsRecyclerViewAdapter = new NewsRecyclerViewAdapter(newsList,
                requireActivity().getApplication(),
                new NewsRecyclerViewAdapter.OnItemClickListener() {
                    @Override
                    public void onNewsItemClick(News news) {
                        // TODO HOME
                        HomeFragmentDirections.ActionFragmentHomeToNewsDetailFragment action =
                                HomeFragmentDirections.actionFragmentHomeToNewsDetailFragment(news);
                        Navigation.findNavController(view).navigate(action);
                    }

                    @Override
                    public void onFavoriteButtonPressed(int position) {
                        newsList.get(position).setFavorite(!newsList.get(position).isFavorite());
                        newsViewModel.updateNews(newsList.get(position));
                    }
                });
        recyclerViewCountryNews.setLayoutManager(layoutManager);
        recyclerViewCountryNews.setAdapter(newsRecyclerViewAdapter);

        String lastUpdate = "0";
        if (sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE) != null) {
            lastUpdate = sharedPreferencesUtil.readStringData(
                    SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE);
        }

        //fragmentHomeBinding.progressBar.setVisibility(View.VISIBLE);

        // Observe the LiveData associated with the MutableLiveData containing all the news
        // returned by the method getNews(String, long) of NewsViewModel class.
        // Pay attention to which LifecycleOwner you give as value to
        // the method observe(LifecycleOwner, Observer).
        // In this case, getViewLifecycleOwner() refers to
        // androidx.fragment.app.FragmentViewLifecycleOwner and not to the Fragment itself.
        // You can read more details here: https://stackoverflow.com/a/58663143/4255576
        newsViewModel.getNews(country, Long.parseLong(lastUpdate)).observe(getViewLifecycleOwner(),
                result -> {
                    if (result.isSuccess()) {

                        NewsResponse newsResponse = ((Result.NewsResponseSuccess) result).getData();
                        List<News> fetchedNews = newsResponse.getNewsList();

                        if (!newsViewModel.isLoading()) {
                            if (newsViewModel.isFirstLoading()) {
                                newsViewModel.setTotalResults(((NewsApiResponse) newsResponse).getTotalResults());
                                newsViewModel.setFirstLoading(false);
                                this.newsList.addAll(fetchedNews);
                                newsRecyclerViewAdapter.notifyItemRangeInserted(0,
                                        this.newsList.size());
                            } else {
                                // Updates related to the favorite status of the news
                                newsList.clear();
                                newsList.addAll(fetchedNews);
                                newsRecyclerViewAdapter.notifyItemChanged(0, fetchedNews.size());
                            }
                            //fragmentHomeBinding.progressBar.setVisibility(View.GONE);
                        } else {
                            newsViewModel.setLoading(false);
                            newsViewModel.setCurrentResults(newsList.size());

                            int initialSize = newsList.size();

                            for (int i = 0; i < newsList.size(); i++) {
                                if (newsList.get(i) == null) {
                                    newsList.remove(newsList.get(i));
                                }
                            }
                            int startIndex = (newsViewModel.getPage() * TOP_HEADLINES_PAGE_SIZE_VALUE) -
                                    TOP_HEADLINES_PAGE_SIZE_VALUE;
                            for (int i = startIndex; i < fetchedNews.size(); i++) {
                                newsList.add(fetchedNews.get(i));
                            }
                            newsRecyclerViewAdapter.notifyItemRangeInserted(initialSize, newsList.size());
                        }
                    } else {
                        ErrorMessagesUtil errorMessagesUtil =
                                new ErrorMessagesUtil(requireActivity().getApplication());
                        Snackbar.make(view, errorMessagesUtil.
                                        getErrorMessage(((Result.Error) result).getMessage()),
                                Snackbar.LENGTH_SHORT).show();
                        //fragmentHomeBinding.progressBar.setVisibility(View.GONE);
                    }
                });

        recyclerViewCountryNews.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                boolean isConnected = isConnected();

                if (isConnected && totalItemCount != newsViewModel.getTotalResults()) {

                    totalItemCount = layoutManager.getItemCount();
                    lastVisibleItem = layoutManager.findLastVisibleItemPosition();
                    visibleItemCount = layoutManager.getChildCount();

                    // Condition to enable the loading of other news while the user is scrolling the list
                    if (totalItemCount == visibleItemCount ||
                            (totalItemCount <= (lastVisibleItem + threshold) &&
                                    dy > 0 &&
                                    !newsViewModel.isLoading()
                            ) &&
                                    newsViewModel.getNewsResponseLiveData().getValue() != null &&
                                    newsViewModel.getCurrentResults() != newsViewModel.getTotalResults()
                    ) {
                        MutableLiveData<Result> newsListMutableLiveData = newsViewModel.getNewsResponseLiveData();

                        if (newsListMutableLiveData.getValue() != null &&
                                newsListMutableLiveData.getValue().isSuccess()) {

                            newsViewModel.setLoading(true);
                            newsList.add(null);
                            newsRecyclerViewAdapter.notifyItemRangeInserted(newsList.size(),
                                    newsList.size() + 1);

                            int page = newsViewModel.getPage() + 1;
                            newsViewModel.setPage(page);
                            newsViewModel.fetchNews(country);
                        }
                    }
                }
            }
        });
    }


    /**
     * Checks if the device is connected to Internet.
     * See: https://developer.android.com/training/monitoring-device-state/connectivity-status-type#DetermineConnection
     *
     * @return true if the device is connected to Internet; false otherwise.
     */
    private boolean isConnected() {
        ConnectivityManager cm =
                (ConnectivityManager) requireActivity().getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        newsViewModel.setFirstLoading(true);
        newsViewModel.setLoading(false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //toolbar.setVisibility(View.VISIBLE); // ripristina la toolbar
        fragmentHomeBinding = null;
    }
}
