package it.unimib.livinhood.ui.home.reportDetail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import it.unimib.livinhood.R;

public class BottomSheetReportDetailFragment extends BottomSheetDialogFragment implements OnMapReadyCallback {
    private static final String TAG = BottomSheetReportDetailFragment.class.getSimpleName();

    private TextView textViewAuthor;
    private TextView textViewTitle;
    private TextView textViewDescription;
    private TextView textViewDate;

    private String textLatitude;
    private String textLongitude;
    private String textTitle;
    private String textDescription;
    private String textDate;

    private GoogleMap mMap;

    public BottomSheetReportDetailFragment() {
        // Required empty public constructor
    }

    public static BottomSheetReportDetailFragment newInstance() {
        return new BottomSheetReportDetailFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_bottom_sheet_report_detail, container, false);
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map_bottom_sheet);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //imageViewAddPost = view.findViewById(R.id.image_add_post);
        textViewAuthor = view.findViewById(R.id.text_view_username);
        //imageViewAddReport = view.findViewById(R.id.image_add_report);
        textViewTitle = view.findViewById(R.id.text_view_title);
        textViewDescription = view.findViewById(R.id.text_view_description);
        textViewDescription = view.findViewById(R.id.chip_date);

        Bundle bundle = getArguments();
        if (bundle != null) {

            String textAuthor = bundle.getString("textAuthorUsername");
            textViewAuthor.setText(textAuthor);

            textLatitude = bundle.getString("textLatitude");
            textLongitude = bundle.getString("textLongitude");

            textTitle = bundle.getString("textTitle");
            textViewTitle.setText(textTitle);

            textDescription = bundle.getString("textDescription");
            textViewDescription.setText(textDescription);

            textDate = bundle.getString("date");
            textViewDate.setText(textDate);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker and move the camera.
        LatLng latLng = new LatLng(Double.parseDouble(textLatitude), Double.parseDouble(textLongitude));
        mMap.addMarker(new MarkerOptions().position(latLng).title(textTitle));

        float zoomLevel = 20.0f;
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, zoomLevel));
    }
}
