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

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import com.firebase.geofire.GeoFireUtils;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.GeoPoint;

import java.util.HashMap;
import java.util.Map;

import it.unimib.livinhood.R;
import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.databinding.FragmentAddPoiBinding;
import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.ui.welcome.UserViewModelFactory;
import it.unimib.livinhood.util.ServiceLocator;


public class AddPoiFragment extends AddContentFragment {

    private static final String TAG = AddPoiFragment.class.getSimpleName();

    private FragmentAddPoiBinding fragmentAddPoiBinding;

    private UserViewModel userViewModel;

    private FusedLocationProviderClient fusedLocationClient;

    public AddPoiFragment() {
        // Required empty public constructor
    }

    public static AddPoiFragment newInstance() {
        return new AddPoiFragment();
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
        fragmentAddPoiBinding = FragmentAddPoiBinding.inflate(inflater, container, false);

        galleryLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    Uri selectedImageUri = data.getData();
                    // show chosen image using URI
                    fragmentAddPoiBinding.imageviewChosenImage.setImageURI(selectedImageUri);

                    // hide icon to add an image
                    fragmentAddPoiBinding.imageviewAddPoi.setVisibility(View.GONE);

                    // hide address textview
                    fragmentAddPoiBinding.textInputLayoutPoiAddress.setVisibility(View.GONE);

                    chosenImage = fragmentAddPoiBinding.imageviewChosenImage;
                }
            }
        });

        fragmentAddPoiBinding.cardviewAddPoi.setOnClickListener(v -> openGallery());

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

        fragmentAddPoiBinding.buttonSavePoi.setVisibility(View.GONE);
        fragmentAddPoiBinding.textInputLayoutPoiAddress.setVisibility(View.GONE);

        return fragmentAddPoiBinding.getRoot();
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

        fragmentAddPoiBinding.extendedFabArea.setOnClickListener(v -> {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener((Activity) getContext(), location -> {
                        fragmentAddPoiBinding.buttonSavePoi.setVisibility(View.VISIBLE);
                        fragmentAddPoiBinding.textInputLayoutPoiAddress.setVisibility(View.VISIBLE);

                        if (location != null) {

                            lng = location.getLongitude();
                            lat = location.getLatitude();

                            String textViewAddress = makeAddress(lat, lng);

                            fragmentAddPoiBinding.textInputEditTextPoiAddress.setText(textViewAddress);
                        }
                    });
        });

        fragmentAddPoiBinding.buttonSavePoi.setOnClickListener(v -> {
            /*Log.d(TAG, String.valueOf(binding.textInputEditTextPoiName.getText()));*/
            /*Log.d(TAG, String.valueOf(binding.textInputEditTextPoiDescription.getText()));*/
            /*Log.d(TAG, address);*/

            boolean isConnected = isConnected();

            String nameTmp = String.valueOf(fragmentAddPoiBinding.textInputEditTextPoiName.getText()).trim();
            String descriptionTmp = String.valueOf(fragmentAddPoiBinding.textInputEditTextPoiDescription.getText()).trim();

            if (isConnected) {
                if (!nameTmp.equals("") && !descriptionTmp.equals("")) {
                    // Create a new POI
                    Map<String, Object> poiFirestore = new HashMap<>();
                    poiFirestore.put("address", addressFirestore);
                    poiFirestore.put("area", new GeoPoint(lat, lng));

                    String geohash = GeoFireUtils.getGeoHashForLocation(new GeoLocation(lat, lng));
                    geohash = geohash.substring(0, 7);
                    poiFirestore.put("geohash", geohash);

                    String description = String.valueOf(fragmentAddPoiBinding.textInputEditTextPoiDescription.getText()).trim();
                    description = description.substring(0, 1).toUpperCase() + description.substring(1);
                    poiFirestore.put("description", description);

                    String name = String.valueOf(fragmentAddPoiBinding.textInputEditTextPoiName.getText()).trim();
                    name = name.substring(0, 1).toUpperCase() + name.substring(1);
                    poiFirestore.put("name", name);

                    Timestamp dateTime = Timestamp.now();
                    poiFirestore.put("creationDate", dateTime);

                    poiFirestore.put("poiAuthor", getAuthor());

                    poiFirestore.put("poiAuthorUsername", getAuthorUsername());

                    Log.d(TAG, "onViewCreated: CLICK");

                    userViewModel.userUploadPOI(poiFirestore, chosenImage).observe(getViewLifecycleOwner(), result -> {
                        Log.d(TAG, "onViewCreated: CLICK DENTRO" + result);

                        if (result) {
//                            Navigation.findNavController(view).navigate(
//                                    R.id.action_addPoiFragment_to_fragment_account);
                            Navigation.findNavController(view).navigate(R.id.fragment_account);
                            Snackbar snackbar = Snackbar.make(v, R.string.poi_saved, Snackbar.LENGTH_INDEFINITE);
                            snackbar.setAction(R.string.close, v1 -> {
                                snackbar.dismiss(); // Chiudi lo Snackbar quando l'azione "Chiudi" viene premuta
                            });
                            snackbar.show();
                        } else {
                            Snackbar snackbar = Snackbar.make(v, R.string.error_uploading_poi, Snackbar.LENGTH_INDEFINITE);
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
                        .make(getView(), R.string.no_connection, Snackbar.LENGTH_LONG);
                snackbar.show();
            }
        });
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
    public void onDestroyView() {
        super.onDestroyView();
        //toolbar.setVisibility(View.VISIBLE); // ripristina la toolbar
        fragmentAddPoiBinding = null;
    }
}