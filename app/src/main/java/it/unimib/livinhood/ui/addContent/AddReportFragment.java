package it.unimib.livinhood.ui.addContent;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.firebase.geofire.GeoFireUtils;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.GeoPoint;
import com.google.gson.JsonObject;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.grpc.internal.JsonParser;
import it.unimib.livinhood.R;
import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.data.service.SendNotificationApiService;
import it.unimib.livinhood.databinding.FragmentAddReportBinding;
import it.unimib.livinhood.model.weather.Weather;
import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.ui.welcome.UserViewModelFactory;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.WeatherParser;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AddReportFragment extends AddContentFragment {

    private static final String TAG = AddReportFragment.class.getSimpleName();

    private FragmentAddReportBinding fragmentAddReportBinding;

    private UserViewModel userViewModel;

    private FusedLocationProviderClient fusedLocationClient;

    public AddReportFragment() {
        // Required empty public constructor
    }

    public static AddReportFragment newInstance() {
        return new AddReportFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        IUserRepository userRepository = ServiceLocator.getInstance().
                getUserRepository(getActivity().getApplication());
        userViewModel = new ViewModelProvider(
                this, new UserViewModelFactory(userRepository)).get(UserViewModel.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        fragmentAddReportBinding = FragmentAddReportBinding.inflate(inflater, container, false);

        galleryLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    Uri selectedImageUri = data.getData();
                    // show chosen image using URI
                    fragmentAddReportBinding.imageviewChosenImage.setImageURI(selectedImageUri);

                    // hide icon to add an image
                    fragmentAddReportBinding.imageviewAddReport.setVisibility(View.GONE);

                    fragmentAddReportBinding.textInputLayoutReportAddress.setVisibility(View.GONE);

                    chosenImage = fragmentAddReportBinding.imageviewChosenImage;
                }
            }
        });

        fragmentAddReportBinding.cardviewAddReport.setOnClickListener(v -> openGallery());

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

        fragmentAddReportBinding.buttonSaveReport.setVisibility(View.GONE);
        fragmentAddReportBinding.textInputLayoutReportAddress.setVisibility(View.GONE);


        return fragmentAddReportBinding.getRoot();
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
                if (menuItem.getItemId() == android.R.id.home) {
                    Navigation.findNavController(requireView()).navigateUp();
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        fragmentAddReportBinding.extendedFabArea.setOnClickListener(v -> {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener((Activity) getContext(), location -> {
                        fragmentAddReportBinding.buttonSaveReport.setVisibility(View.VISIBLE);
                        fragmentAddReportBinding.textInputLayoutReportAddress.setVisibility(View.VISIBLE);

                        if (location != null) {

                            lng = location.getLongitude();
                            lat = location.getLatitude();

                            String textViewAddress = makeAddress(lat, lng);

                            fragmentAddReportBinding.textInputEditTextReportAddress.setText(textViewAddress);
                        }
                    });
        });

        fragmentAddReportBinding.buttonSaveReport.setOnClickListener(v -> {
            boolean isConnected = isConnected();

            String nameTmp = String.valueOf(fragmentAddReportBinding.textInputEditTextReportName.getText()).trim();
            String descriptionTmp = String.valueOf(fragmentAddReportBinding.textInputEditTextReportDescription.getText()).trim();

            if (isConnected) {
                if (chosenImage != null) {
                    if (!nameTmp.equals("") && !descriptionTmp.equals("")) {
                        Map<String, Object> reportFirestore = new HashMap<>();
                        reportFirestore.put("address", addressFirestore);
                        reportFirestore.put("area", new GeoPoint(lat, lng));

                        String geohash = GeoFireUtils.getGeoHashForLocation(new GeoLocation(lat, lng));
                        geohash = geohash.substring(0, 7);
                        reportFirestore.put("geohash", geohash);

                        String description = String.valueOf(fragmentAddReportBinding.textInputEditTextReportDescription.getText()).trim();
                        description = description.substring(0, 1).toUpperCase() + description.substring(1);
                        reportFirestore.put("description", description);

                        String name = String.valueOf(fragmentAddReportBinding.textInputEditTextReportName.getText()).trim();
                        name = name.substring(0, 1).toUpperCase() + name.substring(1);
                        reportFirestore.put("name", name);

                        Timestamp dateTime = Timestamp.now();
                        reportFirestore.put("creationDate", dateTime);

                        reportFirestore.put("reportAuthor", getAuthor());

                        reportFirestore.put("reportAuthorUsername", getAuthorUsername());


                        userViewModel.userUploadReport(reportFirestore, chosenImage).observe(getViewLifecycleOwner(), result -> {
                            if (result) {
                                Log.d(TAG, "onViewCreated: " + result);
//                            Navigation.findNavController(view).navigate(
//                                    R.id.action_addPoiFragment_to_fragment_account);
                                Navigation.findNavController(view).navigate(R.id.fragment_account);
                                Snackbar snackbar = Snackbar.make(v, R.string.report_saved, Snackbar.LENGTH_INDEFINITE);
                                snackbar.setAction(R.string.close, v1 -> {
                                    snackbar.dismiss(); // Chiudi lo Snackbar quando l'azione "Chiudi" viene premuta
                                });
                                snackbar.show();
                            } else {
                                Log.d(TAG, "onViewCreated: " + result);
                                Snackbar snackbar = Snackbar.make(v, R.string.error_uploading_report, Snackbar.LENGTH_INDEFINITE);
                                snackbar.setAction(R.string.close, v1 -> {
                                    snackbar.dismiss(); // Chiudi lo Snackbar quando l'azione "Chiudi" viene premuta
                                });
                                snackbar.show();
                            }
                        });
                    } else {
                        Snackbar snackbar = Snackbar
                                .make(getView(), R.string.missing_data, Snackbar.LENGTH_LONG);
                        snackbar.show();
                    }
                } else {
                    Snackbar snackbar = Snackbar
                            .make(getView(), R.string.missing_image, Snackbar.LENGTH_LONG);
                    snackbar.show();
                }
            } else {
                Snackbar snackbar = Snackbar
                        .make(getView(), R.string.no_connection, Snackbar.LENGTH_LONG);
                snackbar.show();
            }
        });
    }
}