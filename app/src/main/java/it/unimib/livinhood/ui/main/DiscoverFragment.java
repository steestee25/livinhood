package it.unimib.livinhood.ui.main;

import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.chip.Chip;
import com.google.android.material.search.SearchBar;
import com.google.android.material.search.SearchView;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.PointOfInterestRecyclerViewAdapter;
import it.unimib.livinhood.adapter.PostRecyclerViewAdapter;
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

    private RecyclerView recyclerViewMap;
    private PostRecyclerViewAdapter adapterMap;
    private List<Post> postListMap;
    private PostViewModel postViewModelMap;

    private HashMap<Marker, Post> markerPostMap;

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

        postListMap = new ArrayList<>();
        postViewModelMap = new ViewModelProvider(requireActivity()).get(PostViewModel.class);

        markerPostMap = new HashMap<>();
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
        recyclerViewSuggestionDiscover.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        adapter = new PointOfInterestRecyclerViewAdapter(pointOfInterestList, requireActivity().getApplication(), new PointOfInterestRecyclerViewAdapter.OnItemClickListener() {
            @Override
            public void onPointOfInterestItemClick(PointOfInterest pointOfInterest) {
                /*Snackbar snackbar = Snackbar
                        .make(getView(), pointOfInterest.getName(), Snackbar.LENGTH_LONG);
                snackbar.show();*/
                DiscoverFragmentDirections.ActionFragmentDiscoverToSearchHoodFragment action =
                        DiscoverFragmentDirections.actionFragmentDiscoverToSearchHoodFragment(pointOfInterest);
                Navigation.findNavController(view).navigate(action);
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


        List<PointOfInterest> pointOfInterestListTmp = new ArrayList<>();

        searchView.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                // Non è necessario alcun codice qui.
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                String querySearchView = searchView.getText().toString();

                Log.d(TAG, "SEARCH: " + querySearchView);

                List<PointOfInterest> filteredList = new ArrayList<>();
                for (PointOfInterest poi : pointOfInterestList) {
                    if (poi.getName().toLowerCase().contains(querySearchView.toLowerCase())) {
                        Log.d(TAG, "DENTRO IF: " + poi);
                        filteredList.add(poi);
                    }
                }

                if (pointOfInterestListTmp.size() == 0 || (pointOfInterestListTmp.size()<pointOfInterestList.size())) {
                    pointOfInterestListTmp.clear();
                    pointOfInterestListTmp.addAll(pointOfInterestList);
                }

                if (querySearchView.equals("")){
                    Log.d(TAG, "VUOTO: " + pointOfInterestListTmp);
                    pointOfInterestList.clear();
                    pointOfInterestList.addAll(pointOfInterestListTmp);
                    Log.d(TAG, "VUOTO: " + pointOfInterestList);
                }else {

                    pointOfInterestList.clear();
                    pointOfInterestList.addAll(filteredList);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Non è necessario alcun codice qui.
            }
        });

        postViewModelMap.getAllPostLiveData().observe(getViewLifecycleOwner(),
                result -> {
                    if (result.isSuccess()) {

                        PostResponse postResponse = ((Result.PostResponseSuccess) result).getData();
                        List<Post> fetchedPost = postResponse.getPostList();

                        postListMap.clear();
                        postListMap.addAll(fetchedPost);

                        Log.d(TAG, "MAP: " + postListMap);

                        updateMarkersOnMap();
                    } else {
                        ErrorMessagesUtil errorMessagesUtil =
                                new ErrorMessagesUtil(requireActivity().getApplication());
                        Snackbar.make(view, errorMessagesUtil.
                                        getErrorMessage(((Result.Error) result).getMessage()),
                                Snackbar.LENGTH_SHORT).show();
                        //fragmentHomeBinding.progressBar.setVisibility(View.GONE);
                    }
                });

        Chip chipUseLocation = view.findViewById(R.id.chip_use_location);
        chipUseLocation.setOnClickListener(view1 -> {
            Navigation.findNavController(view1).navigate(
                    R.id.action_fragment_discover_to_chipUseLocationFragment);
        });

        /*final Button buttonNextDiscover = view.findViewById(R.id.button_next_discover);
        buttonNextDiscover.setOnClickListener(v -> {
//            Navigation.findNavController(v).navigate(
//                    R.id.action_fragment_discover_to_searchHoodFragment);
            Log.d(TAG, "" + searchView.getEditText());
            String query = searchView.getEditText().toString();
        });*/
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Ciclo per aggiungere i marker per tutte le coordinate nella lista
        for (Post post : postListMap) {
            LatLng latLng = new LatLng(Double.parseDouble(post.getLatitude()), Double.parseDouble(post.getLongitude()));
            mMap.addMarker(new MarkerOptions().position(latLng));
        }

        // Centra la mappa sulla prima coordinata della lista, o su una coordinata di default se la lista è vuota.
        if (!postListMap.isEmpty()) {
            Post post = postListMap.get(0);
            LatLng firstCoordinate = new LatLng(Double.parseDouble(post.getLatitude()), Double.parseDouble(post.getLongitude()));
            float zoomLevel = 10.0f; // Puoi regolare il livello di zoom a tuo piacimento.
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(firstCoordinate, zoomLevel));
        } else {
            // Coordinate di default se la lista è vuota
            LatLng defaultCoordinate = new LatLng(0, 0);
            float defaultZoomLevel = 5.0f;
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultCoordinate, defaultZoomLevel));
        }
    }


    private void updateMarkersOnMap() {
        // Assicurati che la mappa sia pronta
        if (mMap == null) {
            return;
        }

        // Rimuovi tutti i marker esistenti dalla mappa
        mMap.clear();

        // Ciclo per aggiungere i marker per tutte le coordinate nella lista postListMap
        for (Post post : postListMap) {
            LatLng latLng = new LatLng(Double.parseDouble(post.getLatitude()), Double.parseDouble(post.getLongitude()));
            Marker marker = mMap.addMarker(new MarkerOptions().position(latLng).title(post.getTitle()));
            // Associa il marker all'oggetto Post nell'HashMap
            markerPostMap.put(marker, post);
        }

        // Centra la mappa sulla prima coordinata della lista, o su una coordinata di default se la lista è vuota.
        if (!postListMap.isEmpty()) {
            Post post = postListMap.get(0);
            LatLng firstCoordinate = new LatLng(Double.parseDouble(post.getLatitude()), Double.parseDouble(post.getLongitude()));
            float zoomLevel = 10.0f; // Puoi regolare il livello di zoom a tuo piacimento.
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(firstCoordinate, zoomLevel));
        } else {
            // Coordinate di default se la lista è vuota
            LatLng defaultCoordinate = new LatLng(0, 0);
            float defaultZoomLevel = 5.0f;
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultCoordinate, defaultZoomLevel));
        }

        // Imposta il listener per i click sui marker
        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(@NonNull Marker marker) {
                marker.showInfoWindow();

                // Centra la mappa sul marker cliccato con uno zoom appropriato
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(marker.getPosition(), 15.0f));

                // Ritorna true per indicare che l'evento di click sul marker è stato gestito
                return true;
            }
        });

        // Imposta l'InfoWindowClickListener sulla mappa
        mMap.setOnInfoWindowClickListener(new GoogleMap.OnInfoWindowClickListener() {
            @Override
            public void onInfoWindowClick(Marker marker) {
                // Esegui l'azione desiderata quando l'InfoWindow viene cliccato
                String title = marker.getTitle();
                Log.d(TAG, "INFO: " + title);

                // Recupera il Post associato a questo marker
                Post post = getPostFromMarker(marker);
                Log.d(TAG, "INFO POST: " + post);

                DiscoverFragmentDirections.ActionFragmentDiscoverToPostDetailFragment action =
                        DiscoverFragmentDirections.actionFragmentDiscoverToPostDetailFragment(post);
                Navigation.findNavController(getView()).navigate(action);
            }
        });
    }

    // Metodo per recuperare il Post associato a un Marker
    private Post getPostFromMarker(Marker marker) {
        if (markerPostMap.containsKey(marker)) {
            return markerPostMap.get(marker);
        }
        return null;
    }
}