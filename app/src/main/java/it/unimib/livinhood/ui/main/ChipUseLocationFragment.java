package it.unimib.livinhood.ui.main;

import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_HOOD_LATITUDE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_HOOD_LONGITUDE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_POST_OR_REPORT_HOME;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_TOPIC_OF_INTEREST;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.PostRecyclerViewAdapter;
import it.unimib.livinhood.adapter.ReportRecyclerViewAdapter;
import it.unimib.livinhood.data.repository.post.IPostRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.report.IReportRepositoryWithLiveData;
import it.unimib.livinhood.databinding.FragmentChipUseLocationBinding;
import it.unimib.livinhood.databinding.FragmentHomeBinding;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.model.report.ReportApiResponse;
import it.unimib.livinhood.model.report.ReportResponse;
import it.unimib.livinhood.ui.home.ReportViewModel;
import it.unimib.livinhood.ui.home.ReportViewModelFactory;
import it.unimib.livinhood.util.Constants;
import it.unimib.livinhood.util.ErrorMessagesUtil;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;

/**
 * Fragment that shows the post associated with a Country.
 */
public class ChipUseLocationFragment extends Fragment {

    private static final String TAG = ChipUseLocationFragment.class.getSimpleName();

    private FragmentChipUseLocationBinding fragmentChipUseLocationBinding;

    public Double lat = null;
    public Double lon = null;

    private List<Post> postList;
    private PostRecyclerViewAdapter postRecyclerViewAdapter;
    private PostViewModel postViewModel;

    private List<Report> reportList;
    private ReportRecyclerViewAdapter reportRecyclerViewAdapter;
    private ReportViewModel reportViewModel;

    private SharedPreferencesUtil sharedPreferencesUtil;

    private FusedLocationProviderClient fusedLocationClient;

    private int totalItemCount; // Total number of post
    private int lastVisibleItem; // The position of the last visible post item
    private int visibleItemCount; // Number or total visible post items

    private MaterialCardView iconCardView1;
    private MaterialCardView iconCardView2;

    public ChipUseLocationFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment.
     *
     * @return A new instance of fragment HomeFragment.
     */
    public static ChipUseLocationFragment newInstance() {
        return new ChipUseLocationFragment();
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
        fragmentChipUseLocationBinding = FragmentChipUseLocationBinding.inflate(inflater, container, false);

        // get permission
        ActivityResultLauncher<String[]> locationPermissionRequest =
                registerForActivityResult(new ActivityResultContracts
                                .RequestMultiplePermissions(), result -> {
                            Boolean fineLocationGranted = null;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                fineLocationGranted = result.getOrDefault(
                                        Manifest.permission.ACCESS_FINE_LOCATION, false);
                            }
                            Boolean coarseLocationGranted = null;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                coarseLocationGranted = result.getOrDefault(
                                        Manifest.permission.ACCESS_COARSE_LOCATION, false);
                            }
                            if (fineLocationGranted != null && fineLocationGranted) {
                                // Precise location access granted.
                            } else if (coarseLocationGranted != null && coarseLocationGranted) {
                                // Only approximate location access granted.
                            } else {
                                // No location access granted.
                            }
                        }
                );

        locationPermissionRequest.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(getContext());

        sharedPreferencesUtil.writeStringData(Constants.SHARED_PREFERENCES_FILE_NAME,
                Constants.SHARED_PREFERENCES_POST_OR_REPORT_HOME, "true");
        return fragmentChipUseLocationBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String pointOfInterest = sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_TOPIC_OF_INTEREST);
//        Log.d(TAG, "ACTIONBARTITLE: " + pointOfInterest);


        String topic = pointOfInterest;

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menu.clear();
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int itemId = menuItem.getItemId();

                switch (itemId) {
                    case R.id.explore:
                        Navigation.findNavController(view).navigate(
                                R.id.action_fragment_home_to_postPreferencesFragment);
                        break;
                    case android.R.id.home:
                        Navigation.findNavController(requireView()).navigateUp();
                        break;
                    default:
                        break;
                }

                return false; // Restituisce true se l'evento del menu è stato gestito, altrimenti restituisci false
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        String checkClick = "false";
        final boolean isCardView1Clicked[] = new boolean[1];
        if (sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_POST_OR_REPORT_HOME) != null) {
            checkClick = sharedPreferencesUtil.readStringData(
                    SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_POST_OR_REPORT_HOME);
            if (checkClick.equals("true")) {
                isCardView1Clicked[0] = true;
            } else {
                isCardView1Clicked[0] = false;
            }
        } else {
            isCardView1Clicked[0] = true;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener((Activity) getContext(), location -> {
                    if (location != null) {

                        lon = location.getLongitude();
                        lat = location.getLatitude();

                        String textViewAddress = makeAddress(lat, lon);
                        ((MainActivityWithBottomNavigationView) getActivity()).getSupportActionBar().setTitle(textViewAddress);
                        Log.d(TAG, "onViewCreated: LOCATION");
                        updateUI(isCardView1Clicked[0], view, lat, lon);
                    } else {
                        Log.d(TAG, "Location is null");
                    }
                });

        RecyclerView recyclerViewReport = view.findViewById(R.id.recyclerview_chip_use_location_report);
        LinearLayoutManager layoutManagerReport =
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
                        HomeFragmentDirections.ActionFragmentHomeToReportDetailFragment action =
                                HomeFragmentDirections.actionFragmentHomeToReportDetailFragment(report);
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

        RecyclerView recyclerViewPost = view.findViewById(R.id.recyclerview_chip_use_location);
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
                        //TODO mettere giusto nav
                        ChipUseLocationFragmentDirections.ActionChipUseLocationFragmentToPostDetailFragment action =
                                ChipUseLocationFragmentDirections.actionChipUseLocationFragmentToPostDetailFragment(post);
                        Navigation.findNavController(view).navigate(action);
                    }

                    @Override
                    public void onFavoriteButtonPressed(int position) {
                        /*postList.get(position).setFavorite(!postList.get(position).isFavorite());
                        postViewModel.updatePost(postList.get(position));*/
                    }
                });
        recyclerViewPost.setLayoutManager(layoutManager);
        recyclerViewPost.setAdapter(postRecyclerViewAdapter);


        iconCardView1 = view.findViewById(R.id.iconCardView1);
        iconCardView2 = view.findViewById(R.id.iconCardView2);

        iconCardView1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isCardView1Clicked[0] = true;

                sharedPreferencesUtil.writeStringData(Constants.SHARED_PREFERENCES_FILE_NAME,
                        Constants.SHARED_PREFERENCES_POST_OR_REPORT_HOME, "true");

                Log.d(TAG, "LAT1: " + lat);

                updateUI(isCardView1Clicked[0], view, lat, lon);
            }
        });

        iconCardView2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isCardView1Clicked[0] = false;

                sharedPreferencesUtil.writeStringData(Constants.SHARED_PREFERENCES_FILE_NAME,
                        Constants.SHARED_PREFERENCES_POST_OR_REPORT_HOME, "false");
                Log.d(TAG, "LAT2: " + lat);

                updateUI(isCardView1Clicked[0], view, lat, lon);
            }
        });

//        updateUI(isCardView1Clicked[0], view, lat, lon);

        NavBackStackEntry navBackStackEntry = Navigation.
                findNavController(view).getPreviousBackStackEntry();

        // Logic to highlight the correct tab in BottomNavigationView when the user
        // goes to SettingsFragment from a tab which is not AccountFragment
        if (navBackStackEntry != null &&
                navBackStackEntry.getDestination().getId() == R.id.fragment_discover) {
            ((BottomNavigationView) requireActivity().findViewById(R.id.bottom_navigation)).
                    getMenu().findItem(R.id.fragment_discover).setChecked(true);
        }
    }

    private void updateUI(boolean isCardView1Clicked, View view, Double lat, Double lon) {
        if (isCardView1Clicked) {
            iconCardView1.setCardBackgroundColor(getResources().getColor(R.color.md_theme_button_post));
            iconCardView2.setCardBackgroundColor(getResources().getColor(R.color.md_theme_button_report));

            fragmentChipUseLocationBinding.recyclerviewChipUseLocation.setVisibility(View.VISIBLE);
            fragmentChipUseLocationBinding.recyclerviewChipUseLocationReport.setVisibility(View.GONE);

            Log.d(TAG, "updateUI: "+lat+" - "+lon);

            postViewModel.getPostUseLocation(lat, lon).observe(getViewLifecycleOwner(),
                    result -> {
                        if (result.isSuccess()) {

                            PostResponse postResponse = ((Result.PostResponseSuccess) result).getData();
                            List<Post> fetchedPost = postResponse.getPostList();

                            if (!postViewModel.isLoading()) {
                                if (postViewModel.isFirstLoading()) {
                                    //postViewModel.setTotalResults(((PostApiResponse) postResponse).getTotalResults());
                                    postViewModel.setFirstLoading(false);
                                    postList.clear();
                                    postList.addAll(fetchedPost);
                                    Log.d(TAG, "onViewCreated: POSTLIST HOME" + postList);
//                                postRecyclerViewAdapter.notifyItemRangeInserted(0,
//                                        this.postList.size());
                                    postRecyclerViewAdapter.notifyDataSetChanged();

                                } else {
                                    // Updates related to the favorite status of the post
                                    Log.d(TAG, "onViewCreated: POSTLIST ELSE" + postList);

                                    postList.clear();
                                    postList.addAll(fetchedPost);
//                                postRecyclerViewAdapter.notifyItemChanged(0, fetchedPost.size());
                                    postRecyclerViewAdapter.notifyDataSetChanged();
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
        } else {
            iconCardView2.setCardBackgroundColor(getResources().getColor(R.color.md_theme_button_post));
            iconCardView1.setCardBackgroundColor(getResources().getColor(R.color.md_theme_button_report));

            fragmentChipUseLocationBinding.recyclerviewChipUseLocationReport.setVisibility(View.VISIBLE);
            fragmentChipUseLocationBinding.recyclerviewChipUseLocation.setVisibility(View.GONE);

            reportViewModel.getReportUseLocation(lat, lon).observe(getViewLifecycleOwner(),
                    result -> {
                        if (result.isSuccess()) {

                            Log.d(TAG, "onViewCreated: YESSSS");

                            ReportResponse reportResponse = ((Result.ReportResponseSuccess) result).getData();
                            List<Report> fetchedReport = reportResponse.getReportList();

                            Log.d(TAG, "onViewCreated: " + fetchedReport);

                            if (!reportViewModel.isLoading()) {
                                if (reportViewModel.isFirstLoading()) {
                                    //reportViewModel.setTotalResults(((ReportApiResponse) reportResponse).getTotalResults());
                                    reportViewModel.setFirstLoading(false);
                                    reportList.clear();
                                    reportList.addAll(fetchedReport);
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
        }
    }

    // convert geocode into an address
    public String makeAddress(Double lat, Double lng) {
        Geocoder geocoder = new Geocoder(getActivity(), Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
            if (addresses.size() > 0) {
                Address address = addresses.get(0);

                // Città
                String city = address.getLocality();
                // Indirizzo
                String addressLine = address.getAddressLine(0);

                // rimuovo virgola e spazio (non è ancora il numero finale)
                String number = addressLine.substring(addressLine.indexOf(',')+2);

//                String textViewAddress = city + " - " + addressLine.substring(0, addressLine.indexOf(',')) + ", " + number.substring(0, number.indexOf(','));
                String textViewAddress = city + " - " + addressLine.substring(0, addressLine.indexOf(','));

                return textViewAddress;

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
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
        fragmentChipUseLocationBinding = null;
    }
}
