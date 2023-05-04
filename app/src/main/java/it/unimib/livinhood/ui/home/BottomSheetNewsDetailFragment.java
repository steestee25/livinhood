package it.unimib.livinhood.ui.home;

import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.navigation.fragment.NavHostFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import it.unimib.livinhood.R;

public class BottomSheetNewsDetailFragment extends BottomSheetDialogFragment implements OnMapReadyCallback {
    private static final String TAG = BottomSheetNewsDetailFragment.class.getSimpleName();

    private ImageView imageViewAddPost;
    private TextView textViewAuthor;
    private CardView cardViewAddPost;

    private ImageView imageViewAddReport;
    private TextView textViewTitle;
    private CardView cardViewAddReport;

    private TextView textViewDescription;

    private GoogleMap mMap;

    public BottomSheetNewsDetailFragment() {
        // Required empty public constructor
    }

    public static BottomSheetNewsDetailFragment newInstance() {
        return new BottomSheetNewsDetailFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_bottom_sheet_news_detail, container, false);
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map_bottom_sheet);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
        return view;}

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //imageViewAddPost = view.findViewById(R.id.image_add_post);
        textViewAuthor = view.findViewById(R.id.text_author);
        //imageViewAddReport = view.findViewById(R.id.image_add_report);
        textViewTitle = view.findViewById(R.id.text_title);
        textViewDescription = view.findViewById(R.id.text_description);

        Drawable drawable;

        Bundle bundle = getArguments();
        if (bundle != null) {
            /*int imgAddPost = bundle.getInt("imgAddPost");
            drawable = getResources().getDrawable(imgAddPost);
            imageViewAddPost.setImageDrawable(drawable);

            int imgAddReport = bundle.getInt("imgAddReport");
            drawable = getResources().getDrawable(imgAddReport);
            imageViewAddReport.setImageDrawable(drawable);*/

            String textAuthor = bundle.getString("textAuthor");
            textViewAuthor.setText(textAuthor);
            String textTitle = bundle.getString("textTitle");
            textViewTitle.setText(textTitle);
            String textDescription = bundle.getString("textDescription");
            textViewDescription.setText(textDescription);
        }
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
