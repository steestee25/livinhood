package it.unimib.livinhood.ui.discover;

import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.DiscoverPostRecyclerViewAdapter;
import it.unimib.livinhood.adapter.DiscoverReportRecyclerViewAdapter;
import it.unimib.livinhood.adapter.ReportRecyclerViewAdapter;
import it.unimib.livinhood.adapter.WeatherRecyclerViewAdapter;
import it.unimib.livinhood.data.repository.post_user.IPostUserRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.weather.IWeatherRepositoryWithLiveData;
import it.unimib.livinhood.databinding.FragmentSearchHoodBinding;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.model.report.ReportApiResponse;
import it.unimib.livinhood.model.report.ReportResponse;
import it.unimib.livinhood.model.weather.Weather;
import it.unimib.livinhood.model.weather.WeatherResponse;
import it.unimib.livinhood.ui.home.ReportViewModel;
import it.unimib.livinhood.ui.main.HomeFragmentDirections;
import it.unimib.livinhood.ui.main.MainActivityWithBottomNavigationView;
import it.unimib.livinhood.ui.main.PostUserViewModel;
import it.unimib.livinhood.ui.main.PostUserViewModelFactory;
import it.unimib.livinhood.ui.main.PostViewModel;
import it.unimib.livinhood.ui.main.WeatherViewModel;
import it.unimib.livinhood.ui.main.WeatherViewModelFactory;
import it.unimib.livinhood.util.ErrorMessagesUtil;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;


public class SearchHoodFragment extends Fragment {

    private static final String TAG = SearchHoodFragment.class.getSimpleName();

    private FragmentSearchHoodBinding fragmentSearchHoodBinding;
    private RecyclerView recyclerView;
    private DiscoverPostRecyclerViewAdapter adapter;
    private List<Post> postList;
    private PostViewModel postViewModel;

    private RecyclerView weatherRecyclerView;
    private WeatherRecyclerViewAdapter weatherAdapter;
    private List<Weather> weatherList;
    private WeatherViewModel weatherViewModel;

    private List<Report> reportList;
    private DiscoverReportRecyclerViewAdapter reportRecyclerViewAdapter;
    private ReportViewModel reportViewModel;

    private TextView textViewPostOrReport;

    private MaterialCardView iconCardView1;
    private MaterialCardView iconCardView2;

    public SearchHoodFragment() {
        // Required empty public constructor
    }

    public static SearchHoodFragment newInstance() {
        return new SearchHoodFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        IWeatherRepositoryWithLiveData weatherRepositoryWithLiveData =
                ServiceLocator.getInstance().getWeatherRepository(
                        requireActivity().getApplication());

        if (weatherRepositoryWithLiveData != null) {
            // This is the way to create a ViewModel with custom parameters
            // (see PostViewModelFactory class for the implementation details)
            weatherViewModel = new ViewModelProvider(
                    requireActivity(),
                    new WeatherViewModelFactory(weatherRepositoryWithLiveData)).get(WeatherViewModel.class);
        } else {
            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                    getString(R.string.unexpected_error), Snackbar.LENGTH_SHORT).show();
        }
        weatherList = new ArrayList<>();
        postList = new ArrayList<>();
        postViewModel = new ViewModelProvider(requireActivity()).get(PostViewModel.class);

        reportViewModel = new ViewModelProvider(requireActivity()).get(ReportViewModel.class);
        reportList = new ArrayList<>();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_search_hood, container, false);
        fragmentSearchHoodBinding = FragmentSearchHoodBinding.inflate(inflater, container, false);
        return fragmentSearchHoodBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        PointOfInterest pointOfInterest = SearchHoodFragmentArgs.fromBundle(getArguments()).getPointOfInterest();

        ((MainActivityWithBottomNavigationView) getActivity()).getSupportActionBar().setTitle(pointOfInterest.getName());

        // recycler view for weather
        weatherRecyclerView = view.findViewById(R.id.recyclerView_sh_weather);
        weatherRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 7));

        // recycler view for post
        recyclerView = view.findViewById(R.id.recyclerView_sh_post);
        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 3));

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menu.clear();
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                if (menuItem.getItemId() == android.R.id.home) {
                    Navigation.findNavController(requireView()).navigateUp();
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        NavBackStackEntry navBackStackEntry = Navigation.
                findNavController(view).getPreviousBackStackEntry();

        // Logic to highlight the correct tab in BottomNavigationView when the user
        // goes to SearchHoodFragment from a tab which is not DiscoverFragment
        if (navBackStackEntry != null &&
                navBackStackEntry.getDestination().getId() == R.id.fragment_discover) {
            ((BottomNavigationView) requireActivity().findViewById(R.id.bottom_navigation)).
                    getMenu().findItem(R.id.fragment_discover).setChecked(true);
        }

        adapter = new DiscoverPostRecyclerViewAdapter(postList, requireActivity().getApplication(), new DiscoverPostRecyclerViewAdapter.OnItemClickListener() {
            @Override
            public void onPostItemClick(Post post) {
                SearchHoodFragmentDirections.ActionSearchHoodFragmentToPostDetailFragment action =
                        SearchHoodFragmentDirections.actionSearchHoodFragmentToPostDetailFragment(post);
                Navigation.findNavController(view).navigate(action);
            }

            @Override
            public void onFavoriteButtonPressed(int position) {
                // Azioni da eseguire quando viene premuto il pulsante Preferiti
            }
        });

        recyclerView.setAdapter(adapter);

        RecyclerView recyclerViewReport = view.findViewById(R.id.recyclerView_sh_report);
        LinearLayoutManager layoutManagerReport =
                new LinearLayoutManager(requireContext(),
                        LinearLayoutManager.VERTICAL, false);

        reportRecyclerViewAdapter = new DiscoverReportRecyclerViewAdapter(reportList,
                requireActivity().getApplication(),
                new DiscoverReportRecyclerViewAdapter.OnItemClickListener() {
                    @Override
                    public void onReportItemClick(Report report) {
                        SearchHoodFragmentDirections.ActionSearchHoodFragmentToReportDetailFragment action =
                                SearchHoodFragmentDirections.actionSearchHoodFragmentToReportDetailFragment(report);
                        Navigation.findNavController(view).navigate(action);
                    }

                    @Override
                    public void onFavoriteButtonPressed(int position) {
                        /*reportList.get(position).setFavorite(!reportList.get(position).isFavorite());
                        reportViewModel.updatePost(reportList.get(position));*/
                    }
                });
        recyclerViewReport.setLayoutManager(layoutManagerReport);
        recyclerViewReport.setAdapter(reportRecyclerViewAdapter);

        weatherAdapter = new WeatherRecyclerViewAdapter(weatherList, requireActivity().getApplication(), new WeatherRecyclerViewAdapter.OnItemClickListener() {
            @Override
            public void onWeatherItemClick(Weather weather) {
                Snackbar snackbar = Snackbar
                        .make(getView(), weather.getDate(), Snackbar.LENGTH_LONG);
                snackbar.show();
            }

            @Override
            public void onFavoriteButtonPressed(int position) {
                // Azioni da eseguire quando viene premuto il pulsante Preferiti
            }
        });

        weatherRecyclerView.setAdapter(weatherAdapter);

        adapter = new DiscoverPostRecyclerViewAdapter(postList, requireActivity().getApplication(), new DiscoverPostRecyclerViewAdapter.OnItemClickListener() {
            @Override
            public void onPostItemClick(Post post) {
                SearchHoodFragmentDirections.ActionSearchHoodFragmentToPostDetailFragment action =
                        SearchHoodFragmentDirections.actionSearchHoodFragmentToPostDetailFragment(post);
                Navigation.findNavController(view).navigate(action);
            }

            @Override
            public void onFavoriteButtonPressed(int position) {
                // Azioni da eseguire quando viene premuto il pulsante Preferiti
            }
        });

        recyclerView.setAdapter(adapter);

        weatherViewModel.getWeather(pointOfInterest.getLatitude(), pointOfInterest.getLongitude()).observe(getViewLifecycleOwner(),
                result -> {
                    Log.d(TAG, "Fuori if");
                    if (result.isSuccess()) {
                        Log.d(TAG, "Dentro if");

                        WeatherResponse weatherResponse = ((Result.WeatherResponseSuccess) result).getData();
                        List<Weather> fetchedWeather = weatherResponse.getWeatherList();

                        Log.d(TAG, "" + fetchedWeather);

                        weatherList.clear();
                        weatherList.addAll(fetchedWeather);
                        weatherAdapter.notifyDataSetChanged();

                    } else {
                        ErrorMessagesUtil errorMessagesUtil =
                                new ErrorMessagesUtil(requireActivity().getApplication());
                        Snackbar.make(view, errorMessagesUtil.
                                        getErrorMessage(((Result.Error) result).getMessage()),
                                Snackbar.LENGTH_SHORT).show();
                        //fragmentHomeBinding.progressBar.setVisibility(View.GONE);
                    }
                });


        //        fragmentSearchHoodBinding.textviewShPointOfInterest.setText(pointOfInterest.getName());

        iconCardView1 = view.findViewById(R.id.iconCardView1);
        iconCardView2 = view.findViewById(R.id.iconCardView2);

        textViewPostOrReport = view.findViewById(R.id.text_view_post_or_report);

        iconCardView1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                iconCardView1.setCardBackgroundColor(getResources().getColor(R.color.md_theme_light_surfaceVariant));
                iconCardView2.setCardBackgroundColor(getResources().getColor(R.color.md_theme_light_inverseOnSurface));

                fragmentSearchHoodBinding.recyclerViewShPost.setVisibility(View.VISIBLE);
                fragmentSearchHoodBinding.recyclerViewShReport.setVisibility(View.GONE);

                textViewPostOrReport.setText(R.string.post);

                postViewModel.getDiscoverPostLiveData(pointOfInterest.getLatitude(), pointOfInterest.getLongitude()).observe(getViewLifecycleOwner(),
                        result -> {
                            if (result.isSuccess()) {
                                PostResponse postResponse = ((Result.PostResponseSuccess) result).getData();
                                List<Post> fetchedPost = postResponse.getPostList();

                                postList.clear();
                                postList.addAll(fetchedPost);
                                adapter.notifyDataSetChanged();

                                if (postList.isEmpty()) {
                                    fragmentSearchHoodBinding.cardViewNoPost.setVisibility(View.VISIBLE);
                                    fragmentSearchHoodBinding.cardviewShPost.setVisibility(View.GONE);
                                } else {
                                    fragmentSearchHoodBinding.cardViewNoPost.setVisibility(View.GONE);
                                    fragmentSearchHoodBinding.cardviewShPost.setVisibility(View.VISIBLE);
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

            }
        });

        iconCardView2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                iconCardView2.setCardBackgroundColor(getResources().getColor(R.color.md_theme_light_surfaceVariant));
                iconCardView1.setCardBackgroundColor(getResources().getColor(R.color.md_theme_light_inverseOnSurface));

                fragmentSearchHoodBinding.recyclerViewShPost.setVisibility(View.GONE);
                fragmentSearchHoodBinding.recyclerViewShReport.setVisibility(View.VISIBLE);

                textViewPostOrReport.setText(R.string.report);

                reportViewModel.getDiscoverReportLiveData(pointOfInterest.getLatitude(), pointOfInterest.getLongitude()).observe(getViewLifecycleOwner(), result -> {
                    if (result.isSuccess()) {

                        ReportResponse reportResponse = ((Result.ReportResponseSuccess) result).getData();
                        List<Report> fetchedReport = reportResponse.getReportList();

                        reportList.clear();
                        reportList.addAll(fetchedReport);
                        reportRecyclerViewAdapter.notifyDataSetChanged();

                        if (reportList.isEmpty()) {
                            fragmentSearchHoodBinding.cardViewNoPost.setVisibility(View.VISIBLE);
                            fragmentSearchHoodBinding.cardviewShPost.setVisibility(View.GONE);
                        } else {
                            fragmentSearchHoodBinding.cardViewNoPost.setVisibility(View.GONE);
                            fragmentSearchHoodBinding.cardviewShPost.setVisibility(View.VISIBLE);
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
            }
        });

        postViewModel.getDiscoverPostLiveData(pointOfInterest.getLatitude(), pointOfInterest.getLongitude()).observe(getViewLifecycleOwner(),
                result -> {
                    if (result.isSuccess()) {
                        PostResponse postResponse = ((Result.PostResponseSuccess) result).getData();
                        List<Post> fetchedPost = postResponse.getPostList();

                        postList.clear();
                        postList.addAll(fetchedPost);
                        adapter.notifyDataSetChanged();

                        if (postList.isEmpty()) {
                            fragmentSearchHoodBinding.cardViewNoPost.setVisibility(View.VISIBLE);
                            fragmentSearchHoodBinding.cardviewShPost.setVisibility(View.GONE);
                        } else {
                            fragmentSearchHoodBinding.cardViewNoPost.setVisibility(View.GONE);
                            fragmentSearchHoodBinding.cardviewShPost.setVisibility(View.VISIBLE);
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
    }
}