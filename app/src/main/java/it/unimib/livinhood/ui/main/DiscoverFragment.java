package it.unimib.livinhood.ui.main;

import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;

import android.graphics.Point;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
//import com.google.android.gms.maps.model.PointOfInterest;
import com.google.android.material.search.SearchBar;
import com.google.android.material.search.SearchView;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.PointOfInterestRecyclerViewAdapter;
import it.unimib.livinhood.data.repository.point_of_interest.IPointOfInterestRepositoryWithLiveData;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.point_of_interest.PointOfInterestResponse;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.util.Constants;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.ErrorMessagesUtil;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;


public class DiscoverFragment extends Fragment implements OnMapReadyCallback {

    private static final String TAG = DiscoverFragment.class.getSimpleName();

    private PointOfInterestViewModel pointOfInterestViewModel;
    private SearchBar searchBar;
    private SearchView searchView;

    private GoogleMap mMap;

    DataEncryptionUtil dataEncryptionUtil;

    private RecyclerView recyclerViewSuggestionDiscover;
    private PointOfInterestRecyclerViewAdapter adapter;
    private List<PointOfInterest> pointOfInterestList;

    public DiscoverFragment() {
        // Required empty public constructor
    }

    public static DiscoverFragment newInstance() {
        return new DiscoverFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        IPointOfInterestRepositoryWithLiveData pointOfInterestRepositoryWithLiveData =
                ServiceLocator.getInstance().getPointOfInterestRepository(
                        requireActivity().getApplication());

        if (pointOfInterestRepositoryWithLiveData != null) {
            // This is the way to create a ViewModel with custom parameters
            // (see PostViewModelFactory class for the implementation details)
            pointOfInterestViewModel = new ViewModelProvider(
                    requireActivity(),
                    new PointOfInterestViewModelFactory(pointOfInterestRepositoryWithLiveData)).get(PointOfInterestViewModel.class);
        } else {
            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                    getString(R.string.unexpected_error), Snackbar.LENGTH_SHORT).show();
        }
        pointOfInterestList = new ArrayList<>();

        dataEncryptionUtil = new DataEncryptionUtil(requireActivity().getApplication());
    }

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_discover, container, false);

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        return view;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menu.clear();
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                return false;
            }
        });

        recyclerViewSuggestionDiscover = view.findViewById(R.id.recyclerViewSuggestionDiscover);
        recyclerViewSuggestionDiscover.setLayoutManager(new GridLayoutManager(requireContext(), 3));

        adapter = new PointOfInterestRecyclerViewAdapter(pointOfInterestList, requireActivity().getApplication(), new PointOfInterestRecyclerViewAdapter.OnItemClickListener() {
            @Override
            public void onPointOfInterestItemClick(PointOfInterest pointOfInterest) {
                Snackbar snackbar = Snackbar
                        .make(getView(), pointOfInterest.getName(), Snackbar.LENGTH_LONG);
                snackbar.show();
            }

            @Override
            public void onFavoriteButtonPressed(int position) {
                // Azioni da eseguire quando viene premuto il pulsante Preferiti
            }
        });

        recyclerViewSuggestionDiscover.setAdapter(adapter);

        SharedPreferencesUtil sharedPreferencesUtil =
                new SharedPreferencesUtil(requireActivity().getApplication());

//        boolean isFirstLoading = sharedPreferencesUtil.readBooleanData(Constants.SHARED_PREFERENCES_FILE_NAME,
//                Constants.SHARED_PREFERENCES_FIRST_LOADING);
        boolean isFirstLoading = true;

        String lastUpdate = "0";
        if (sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE) != null) {
            lastUpdate = sharedPreferencesUtil.readStringData(
                    SHARED_PREFERENCES_FILE_NAME, LAST_UPDATE);
        }


        searchView = view.findViewById(R.id.search_view);
        String finalLastUpdate = lastUpdate;
        searchView
                .getEditText()
                .setOnEditorActionListener(
                        (v, actionId, event) -> {
//                            Log.d(TAG, "" + searchView.getText());

                            pointOfInterestViewModel.getPointOfInterest(Long.parseLong(finalLastUpdate)).observe(getViewLifecycleOwner(), result -> {
                                if (result != null) {
                                    if (result.isSuccess()) {

                                        PointOfInterestResponse pointOfInterestResponse = ((Result.PointOfInterestResponseSuccess) result).getData();
                                        List<PointOfInterest> fetchedPost = pointOfInterestResponse.getPointOfInterestList();

//                                        Log.d(TAG, "POILIST: " + fetchedPost);

                                        pointOfInterestList.clear();
//                                        pointOfInterestList.addAll(((Result.PointOfInterestResponseSuccess) result).getData().getPointOfInterestList());
                                        pointOfInterestList.addAll(fetchedPost);
                                        adapter.notifyDataSetChanged();
                                        if (isFirstLoading) {
                                            sharedPreferencesUtil.writeBooleanData(Constants.SHARED_PREFERENCES_FILE_NAME,
                                                    Constants.SHARED_PREFERENCES_FIRST_LOADING, false);
                                        }
                                        Log.d(TAG, "POI LIST: " + pointOfInterestList);
                                        if (pointOfInterestList.isEmpty()) {
//                                            cardViewNoPost.setVisibility(View.VISIBLE);
//                                            cardViewRecyclerView.setVisibility(View.GONE);
                                        }
                                    } else {
                                        ErrorMessagesUtil errorMessagesUtil =
                                                new ErrorMessagesUtil(requireActivity().getApplication());
                                        Snackbar.make(view, errorMessagesUtil.
                                                        getErrorMessage(((Result.Error) result).getMessage()),
                                                Snackbar.LENGTH_SHORT).show();
                                    }
//                progressBar.setVisibility(View.GONE);
                                }
                            });

                            return false;
                        });


        final Button buttonNextDiscover = view.findViewById(R.id.button_next_discover);
        buttonNextDiscover.setOnClickListener(v -> {
//            Navigation.findNavController(v).navigate(
//                    R.id.action_fragment_discover_to_searchHoodFragment);
            Log.d(TAG, "" + searchView.getEditText());
            String query = searchView.getEditText().toString();
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker and move the camera.
        LatLng latLng = new LatLng(45.518270, 9.213830);
        mMap.addMarker(new MarkerOptions().position(latLng).title("Marker in Sydney"));

        float zoomLevel = 20.0f;
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, zoomLevel));
    }
}