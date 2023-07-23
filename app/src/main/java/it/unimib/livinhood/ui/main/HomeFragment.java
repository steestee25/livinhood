package it.unimib.livinhood.ui.main;

import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_TOPIC_OF_INTEREST;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_PAGE_SIZE_VALUE;

import android.content.Context;
import android.content.Intent;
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

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.PostRecyclerViewAdapter;
import it.unimib.livinhood.data.repository.post.IPostRepositoryWithLiveData;
import it.unimib.livinhood.databinding.FragmentHomeBinding;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.ui.preferences.PostPreferencesActivity;
import it.unimib.livinhood.util.ErrorMessagesUtil;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;

/**
 * Fragment that shows the post associated with a Country.
 */
public class HomeFragment extends Fragment {

    private static final String TAG = HomeFragment.class.getSimpleName();
    private static final boolean USE_NAVIGATION_COMPONENT = true;

    private FragmentHomeBinding fragmentHomeBinding;

    private List<Post> postList;
    private PostRecyclerViewAdapter postRecyclerViewAdapter;
    private PostViewModel postViewModel;
    private SharedPreferencesUtil sharedPreferencesUtil;

    private int totalItemCount; // Total number of post
    private int lastVisibleItem; // The position of the last visible post item
    private int visibleItemCount; // Number or total visible post items

    // Based on this value, the process of loading more post is anticipated or postponed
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

        IPostRepositoryWithLiveData postRepositoryWithLiveData =
                ServiceLocator.getInstance().getPostRepository(
                        requireActivity().getApplication(),
                        requireActivity().getApplication().getResources().getBoolean(R.bool.debug_mode)
                );

        if (postRepositoryWithLiveData != null) {
            // This is the way to create a ViewModel with custom parameters
            // (see PostViewModelFactory class for the implementation details)
            postViewModel = new ViewModelProvider(
                    requireActivity(),
                    new PostViewModelFactory(postRepositoryWithLiveData)).get(PostViewModel.class);
        } else {
            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                    getString(R.string.unexpected_error), Snackbar.LENGTH_SHORT).show();
        }
        postList = new ArrayList<>();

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

        String pointOfInterest = sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_TOPIC_OF_INTEREST);
//        Log.d(TAG, "ACTIONBARTITLE: " + pointOfInterest);

        ((MainActivityWithBottomNavigationView) getActivity()).getSupportActionBar().setTitle(pointOfInterest);

        String topic = pointOfInterest;

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menu.clear();
                // It adds the menu item in the toolbar
                menuInflater.inflate(R.menu.top_app_bar_home, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                Log.d(TAG, "CLICCATO");
                startActivityBasedOnCondition(PostPreferencesActivity.class,
                        R.id.action_fragment_home_to_postPreferencesActivity);
                return false;
            }
        });

        /*final ImageView buttonNextHome = view.findViewById(R.id.imageview_see_details);
        buttonNextHome.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(
                    R.id.action_fragment_home_to_detailsHomeFragment);
        });*/

        RecyclerView recyclerViewCountryPost = view.findViewById(R.id.recyclerview_home);
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(requireContext(),
                        LinearLayoutManager.VERTICAL, false);

        // Use one of these three methods to get the list of Post
        // 1) getPostListWithJsonReader(), 2) getPostListJSONObjectArray(),
        // 3) getPostListWithWithGSon()
        //List<Post> postList = getPostListWithWithGSon();

        postRecyclerViewAdapter = new PostRecyclerViewAdapter(postList,
                requireActivity().getApplication(),
                new PostRecyclerViewAdapter.OnItemClickListener() {
                    @Override
                    public void onPostItemClick(Post post) {
                        // TODO HOME
                        HomeFragmentDirections.ActionFragmentHomeToPostDetailFragment action =
                                HomeFragmentDirections.actionFragmentHomeToPostDetailFragment(post);
                        Navigation.findNavController(view).navigate(action);
                    }

                    @Override
                    public void onFavoriteButtonPressed(int position) {
                        /*postList.get(position).setFavorite(!postList.get(position).isFavorite());
                        postViewModel.updatePost(postList.get(position));*/
                    }
                });
        recyclerViewCountryPost.setLayoutManager(layoutManager);
        recyclerViewCountryPost.setAdapter(postRecyclerViewAdapter);

        String lastUpdate = "0";
        if (sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE) != null) {
            lastUpdate = sharedPreferencesUtil.readStringData(
                    SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE);
        }


        if (postViewModel != null)
            Log.d(TAG, "HOME: " + postViewModel.toString());
        else
            Log.d(TAG, "ERRORE");


        //fragmentHomeBinding.progressBar.setVisibility(View.VISIBLE);

        // Observe the LiveData associated with the MutableLiveData containing all the post
        // returned by the method getPost(String, long) of PostViewModel class.
        // Pay attention to which LifecycleOwner you give as value to
        // the method observe(LifecycleOwner, Observer).
        // In this case, getViewLifecycleOwner() refers to
        // androidx.fragment.app.FragmentViewLifecycleOwner and not to the Fragment itself.
        // You can read more details here: https://stackoverflow.com/a/58663143/4255576
        postViewModel.getPost(topic, Long.parseLong(lastUpdate)).observe(getViewLifecycleOwner(),
                result -> {
                    if (result.isSuccess()) {

                        PostResponse postResponse = ((Result.PostResponseSuccess) result).getData();
                        List<Post> fetchedPost = postResponse.getPostList();

                        if (!postViewModel.isLoading()) {
                            if (postViewModel.isFirstLoading()) {
                                postViewModel.setTotalResults(((PostApiResponse) postResponse).getTotalResults());
                                postViewModel.setFirstLoading(false);
                                this.postList.addAll(fetchedPost);
                                postRecyclerViewAdapter.notifyItemRangeInserted(0,
                                        this.postList.size());
                            } else {
                                // Updates related to the favorite status of the post
                                postList.clear();
                                postList.addAll(fetchedPost);
                                postRecyclerViewAdapter.notifyItemChanged(0, fetchedPost.size());
                            }
                            //fragmentHomeBinding.progressBar.setVisibility(View.GONE);
                        } else {
                            postViewModel.setLoading(false);
                            postViewModel.setCurrentResults(postList.size());

                            int initialSize = postList.size();

                            for (int i = 0; i < postList.size(); i++) {
                                if (postList.get(i) == null) {
                                    postList.remove(postList.get(i));
                                }
                            }
                            int startIndex = (postViewModel.getPage() * TOP_HEADLINES_PAGE_SIZE_VALUE) -
                                    TOP_HEADLINES_PAGE_SIZE_VALUE;
                            for (int i = startIndex; i < fetchedPost.size(); i++) {
                                postList.add(fetchedPost.get(i));
                            }
                            postRecyclerViewAdapter.notifyItemRangeInserted(initialSize, postList.size());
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

        recyclerViewCountryPost.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                boolean isConnected = isConnected();

                if (isConnected && totalItemCount != postViewModel.getTotalResults()) {

                    totalItemCount = layoutManager.getItemCount();
                    lastVisibleItem = layoutManager.findLastVisibleItemPosition();
                    visibleItemCount = layoutManager.getChildCount();

                    // Condition to enable the loading of other post while the user is scrolling the list
                    if (totalItemCount == visibleItemCount ||
                            (totalItemCount <= (lastVisibleItem + threshold) &&
                                    dy > 0 &&
                                    !postViewModel.isLoading()
                            ) &&
                                    postViewModel.getPostResponseLiveData().getValue() != null &&
                                    postViewModel.getCurrentResults() != postViewModel.getTotalResults()
                    ) {
                        MutableLiveData<Result> postListMutableLiveData = postViewModel.getPostResponseLiveData();

                        if (postListMutableLiveData.getValue() != null &&
                                postListMutableLiveData.getValue().isSuccess()) {

                            postViewModel.setLoading(true);
                            postList.add(null);
                            postRecyclerViewAdapter.notifyItemRangeInserted(postList.size(),
                                    postList.size() + 1);

                            int page = postViewModel.getPage() + 1;
                            postViewModel.setPage(page);
                            postViewModel.fetchPost(topic);
                        }
                    }
                }
            }
        });
    }

    /**
     * Starts another Activity using Intent or NavigationComponent.
     *
     * @param destinationActivity The class of Activity to start.
     * @param destination         The ID associated with the action defined in welcome_nav_graph.xml.
     */
    private void startActivityBasedOnCondition(Class<?> destinationActivity, int destination) {
        if (USE_NAVIGATION_COMPONENT) {
            Navigation.findNavController(requireView()).navigate(destination);
        } else {
            Intent intent = new Intent(requireContext(), destinationActivity);
            startActivity(intent);
        }
        requireActivity().finish();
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
        postViewModel.setFirstLoading(true);
        postViewModel.setLoading(false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //toolbar.setVisibility(View.VISIBLE); // ripristina la toolbar
        fragmentHomeBinding = null;
    }
}
