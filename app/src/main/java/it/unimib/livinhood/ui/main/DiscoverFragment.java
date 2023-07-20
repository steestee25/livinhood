package it.unimib.livinhood.ui.main;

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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PointOfInterest;
import com.google.android.material.search.SearchBar;
import com.google.android.material.search.SearchView;

import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.adapter.PostUserRecyclerViewAdapter;


public class DiscoverFragment extends Fragment implements OnMapReadyCallback {

    private static final String TAG = DiscoverFragment.class.getSimpleName();

    private SearchBar searchBar;
    private SearchView searchView;

    private GoogleMap mMap;

    private RecyclerView recyclerViewSuggestionDiscover;
    // TODO mettere pointOfInterest
    private PostUserRecyclerViewAdapter adapter;
    private List<PointOfInterest> pointOfInterestsList;

    public DiscoverFragment() {
        // Required empty public constructor
    }

    public static DiscoverFragment newInstance() {
        return new DiscoverFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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

        recyclerViewSuggestionDiscover = view.findViewById(R.id.recyclerViewSuggestionDiscover);
        recyclerViewSuggestionDiscover.setLayoutManager(new GridLayoutManager(requireContext(), 3));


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

        searchView = view.findViewById(R.id.search_view);
        /*searchView
                .getEditText()
                .setOnEditorActionListener(
                        (v, actionId, event) -> {
                            Log.d(TAG, ""+searchView.getText());
                            return false;
                        });*/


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