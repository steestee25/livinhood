package it.unimib.livinhood.ui.home;

import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_HOOD_LATITUDE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_HOOD_LONGITUDE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_TOPIC_OF_INTEREST;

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
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.zip.Inflater;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.PostRecyclerViewAdapter;
import it.unimib.livinhood.adapter.ReportRecyclerViewAdapter;
import it.unimib.livinhood.data.repository.post.IPostRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.report.IReportRepositoryWithLiveData;
import it.unimib.livinhood.databinding.FragmentHomeReportBinding;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.model.report.ReportApiResponse;
import it.unimib.livinhood.model.report.ReportResponse;
import it.unimib.livinhood.ui.main.HomeFragmentDirections;
import it.unimib.livinhood.ui.main.MainActivityWithBottomNavigationView;
import it.unimib.livinhood.ui.main.PostViewModel;
import it.unimib.livinhood.ui.main.PostViewModelFactory;
import it.unimib.livinhood.util.ErrorMessagesUtil;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;

/**
 * Fragment that shows the post associated with a Country.
 */
public class HomeReportFragment extends Fragment {

    private static final String TAG = HomeReportFragment.class.getSimpleName();

    private FragmentHomeReportBinding fragmentHomeReportBinding;

    private List<Report> reportList;
    private ReportRecyclerViewAdapter reportRecyclerViewAdapter;
    private ReportViewModel reportViewModel;
    private SharedPreferencesUtil sharedPreferencesUtil;

    public HomeReportFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment.
     *
     * @return A new instance of fragment HomeFragment.
     */
    public static HomeReportFragment newInstance() {
        return new HomeReportFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedPreferencesUtil = new SharedPreferencesUtil(requireActivity().getApplication());

        IReportRepositoryWithLiveData reportRepositoryWithLiveData =
                ServiceLocator.getInstance().geReportRepository(
                        requireActivity().getApplication()
                );

        if (reportRepositoryWithLiveData != null) {
            // This is the way to create a ViewModel with custom parameters
            // (see PostViewModelFactory class for the implementation details)
            reportViewModel = new ViewModelProvider(
                    requireActivity(),
                    new ReportViewModelFactory(reportRepositoryWithLiveData)).get(ReportViewModel.class);
        } else {
            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                    getString(R.string.unexpected_error), Snackbar.LENGTH_SHORT).show();
        }
        reportList = new ArrayList<>();

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        fragmentHomeReportBinding = FragmentHomeReportBinding.inflate(inflater, container, false);

        /*toolbar = getActivity().findViewById(R.id.top_appbar);
        toolbar.setVisibility(View.GONE);
*/
        return fragmentHomeReportBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String pointOfInterest = sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_TOPIC_OF_INTEREST);
//        Log.d(TAG, "ACTIONBARTITLE: " + pointOfInterest);

        ((MainActivityWithBottomNavigationView) getActivity()).getSupportActionBar().setTitle(pointOfInterest + " - " +  getResources().getString(R.string.reports));

        String topic = pointOfInterest;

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
                return false; // Restituisce true se l'evento del menu è stato gestito, altrimenti restituisci false
            }

        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        RecyclerView recyclerViewReport = view.findViewById(R.id.recyclerview_home_report);
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(requireContext(),
                        LinearLayoutManager.VERTICAL, false);

        // Use one of these three methods to get the list of Report
        // 1) getPostListWithJsonReader(), 2) getPostListJSONObjectArray(),
        // 3) getPostListWithWithGSon()
        //List<Report> reportList = getPostListWithWithGSon();

        reportRecyclerViewAdapter = new ReportRecyclerViewAdapter(reportList,
                requireActivity().getApplication(),
                new ReportRecyclerViewAdapter.OnItemClickListener() {
                    @Override
                    public void onReportItemClick(Report report) {
                       /* HomeFragmentDirections.ActionFragmentHomeToPostDetailFragment action =
                                HomeFragmentDirections.actionFragmentHomeToPostDetailFragment(report);
                        Navigation.findNavController(view).navigate(action);*/
                        Log.d(TAG, "onReportItemClick: CLICK");
                    }

                    @Override
                    public void onFavoriteButtonPressed(int position) {
                        /*reportList.get(position).setFavorite(!reportList.get(position).isFavorite());
                        reportViewModel.updatePost(reportList.get(position));*/
                    }
                });
        recyclerViewReport.setLayoutManager(layoutManager);
        recyclerViewReport.setAdapter(reportRecyclerViewAdapter);


        String lastUpdate = "0";
        if (sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE) != null) {
            lastUpdate = sharedPreferencesUtil.readStringData(
                    SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE);
        }

        if (reportViewModel != null)
            Log.d(TAG, "HOME: " + reportViewModel.toString());
        else
            Log.d(TAG, "ERRORE");

        String lat = sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_HOOD_LATITUDE);

        String lon = sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_HOOD_LONGITUDE);
        //fragmentHomeBinding.progressBar.setVisibility(View.VISIBLE);


        reportViewModel.getReport(topic, Long.parseLong(lastUpdate), lat, lon).observe(getViewLifecycleOwner(),
                result -> {
                    if (result.isSuccess()) {

                        Log.d(TAG, "onViewCreated: YESSSS");

                        ReportResponse reportResponse = ((Result.ReportResponseSuccess) result).getData();
                        List<Report> fetchedReport = reportResponse.getReportList();

                        Log.d(TAG, "onViewCreated: " + fetchedReport);

                        if (!reportViewModel.isLoading()) {
                            if (reportViewModel.isFirstLoading()) {
                                reportViewModel.setTotalResults(((ReportApiResponse) reportResponse).getTotalResults());
                                reportViewModel.setFirstLoading(false);
                                reportList.clear();
                                this.reportList.addAll(fetchedReport);
                                Log.d(TAG, "onViewCreated: POSTLIST HOME" + reportList);
//                                reportRecyclerViewAdapter.notifyItemRangeInserted(0,
//                                        this.reportList.size());
                                reportRecyclerViewAdapter.notifyDataSetChanged();

                            } else {
                                // Updates related to the favorite status of the post
                                Log.d(TAG, "onViewCreated: POSTLIST ELSE" + reportList);

                                reportList.clear();
                                reportList.addAll(fetchedReport);
//                                reportRecyclerViewAdapter.notifyItemChanged(0, fetchedPost.size());
                                reportRecyclerViewAdapter.notifyDataSetChanged();
                            }
                            //fragmentHomeBinding.progressBar.setVisibility(View.GONE);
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

        /*final ImageView buttonNextHome = view.findViewById(R.id.imageview_see_details);
        buttonNextHome.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(
                    R.id.action_fragment_home_to_detailsHomeFragment);
        });*//*

        RecyclerView recyclerViewPost = view.findViewById(R.id.recyclerview_home);
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(requireContext(),
                        LinearLayoutManager.VERTICAL, false);

        // Use one of these three methods to get the list of Report
        // 1) getPostListWithJsonReader(), 2) getPostListJSONObjectArray(),
        // 3) getPostListWithWithGSon()
        //List<Report> reportList = getPostListWithWithGSon();

        reportRecyclerViewAdapter = new PostRecyclerViewAdapter(reportList,
                requireActivity().getApplication(),
                new PostRecyclerViewAdapter.OnItemClickListener() {
                    @Override
                    public void onPostItemClick(Report post) {
                        HomeFragmentDirections.ActionFragmentHomeToPostDetailFragment action =
                                HomeFragmentDirections.actionFragmentHomeToPostDetailFragment(post);
                        Navigation.findNavController(view).navigate(action);
                    }

                    @Override
                    public void onFavoriteButtonPressed(int position) {
                        *//*reportList.get(position).setFavorite(!reportList.get(position).isFavorite());
                        reportViewModel.updatePost(reportList.get(position));*//*
                    }
                });
        recyclerViewPost.setLayoutManager(layoutManager);
        recyclerViewPost.setAdapter(reportRecyclerViewAdapter);

        String lastUpdate = "0";
        if (sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE) != null) {
            lastUpdate = sharedPreferencesUtil.readStringData(
                    SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE);
        }


        if (reportViewModel != null)
            Log.d(TAG, "HOME: " + reportViewModel.toString());
        else
            Log.d(TAG, "ERRORE");

        String lat = sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_HOOD_LATITUDE);

        String lon = sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_HOOD_LONGITUDE);
        //fragmentHomeBinding.progressBar.setVisibility(View.VISIBLE);

        // Observe the LiveData associated with the MutableLiveData containing all the post
        // returned by the method getPost(String, long) of PostViewModel class.
        // Pay attention to which LifecycleOwner you give as value to
        // the method observe(LifecycleOwner, Observer).
        // In this case, getViewLifecycleOwner() refers to
        // androidx.fragment.app.FragmentViewLifecycleOwner and not to the Fragment itself.
        // You can read more details here: https://stackoverflow.com/a/58663143/4255576
        reportViewModel.getPost(topic, Long.parseLong(lastUpdate), lat, lon).observe(getViewLifecycleOwner(),
                result -> {
                    if (result.isSuccess()) {

                        Log.d(TAG, "onViewCreated: YESSSS");

                        PostResponse postResponse = ((Result.PostResponseSuccess) result).getData();
                        List<Report> fetchedPost = postResponse.getPostList();

                        Log.d(TAG, "onViewCreated: " + fetchedPost);

                        if (!reportViewModel.isLoading()) {
                            if (reportViewModel.isFirstLoading()) {
                                reportViewModel.setTotalResults(((PostApiResponse) postResponse).getTotalResults());
                                reportViewModel.setFirstLoading(false);
                                reportList.clear();
                                this.reportList.addAll(fetchedPost);
                                Log.d(TAG, "onViewCreated: POSTLIST HOME" + reportList);
//                                reportRecyclerViewAdapter.notifyItemRangeInserted(0,
//                                        this.reportList.size());
                                reportRecyclerViewAdapter.notifyDataSetChanged();

                            } else {
                                // Updates related to the favorite status of the post
                                Log.d(TAG, "onViewCreated: POSTLIST ELSE" + reportList);

                                reportList.clear();
                                reportList.addAll(fetchedPost);
//                                reportRecyclerViewAdapter.notifyItemChanged(0, fetchedPost.size());
                                reportRecyclerViewAdapter.notifyDataSetChanged();
                            }
                            //fragmentHomeBinding.progressBar.setVisibility(View.GONE);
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
*/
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
        reportViewModel.setFirstLoading(true);
        reportViewModel.setLoading(false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //toolbar.setVisibility(View.VISIBLE); // ripristina la toolbar
        fragmentHomeReportBinding = null;
    }
}
