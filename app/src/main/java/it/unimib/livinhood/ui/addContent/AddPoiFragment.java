package it.unimib.livinhood.ui.addContent;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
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

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;

import it.unimib.livinhood.R;
import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.databinding.FragmentAddPoiBinding;
import it.unimib.livinhood.databinding.FragmentRegisterBinding;
import it.unimib.livinhood.ui.welcome.LoginFragment;
import it.unimib.livinhood.ui.welcome.RegisterFragment;
import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.ui.welcome.UserViewModelFactory;
import it.unimib.livinhood.util.ServiceLocator;


public class AddPoiFragment extends Fragment {

    private static final String TAG = AddPoiFragment.class.getSimpleName();
    private static final boolean USE_NAVIGATION_COMPONENT = true;

    private FragmentAddPoiBinding binding;

    private ActivityResultLauncher<String> singlePermissionLauncher;
    private ActivityResultContracts.RequestPermission singlePermissionContract;

    private ActivityResultLauncher<String[]> multiplePermissionLauncher;
    private ActivityResultContracts.RequestMultiplePermissions multiplePermissionsContract;

    private UserViewModel userViewModel;

    private final String[] PERMISSIONS = {
            Manifest.permission.SEND_SMS,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    private FusedLocationProviderClient fusedLocationClient;

    private Double lat = null;
    private Double lng = null;
    private String address = null;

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
        binding = FragmentAddPoiBinding.inflate(inflater, container, false);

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

        // TODO rendere visibile quando si ottiene la posizione
        binding.buttonSavePoi.setVisibility(View.GONE);
        binding.textInputLayoutPoiAddress.setVisibility(View.GONE);

        return binding.getRoot();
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

        binding.extendedFabArea.setOnClickListener(v -> {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener((Activity) getContext(), new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            // Got last known location. In some rare situations this can be null.
                            lat = 45.5236;
                            lng = 9.2197;
                            address = "Milano - Viale Sarca, 336";
                            Log.d(TAG, String.valueOf(lat));
                            Log.d(TAG, String.valueOf(lng));
                            binding.buttonSavePoi.setVisibility(View.VISIBLE);
                            binding.textInputLayoutPoiAddress.setVisibility(View.VISIBLE);
                            binding.textInputEditTextPoiAddress.setText(address);

                            if (location != null) {
                                Log.d(TAG, Double.toString(location.getLongitude()));
                                Log.d(TAG, Double.toString(location.getLatitude()));
                            }
                        }
                    });
        });

        binding.buttonSavePoi.setOnClickListener(v -> {
            Log.d(TAG, String.valueOf(binding.textInputEditTextPoiName.getText()));
            Log.d(TAG, String.valueOf(binding.textInputEditTextPoiDescription.getText()));
            Log.d(TAG, address);
            // Create a new poi
            Map<String, Object> poiFirestore = new HashMap<>();
            poiFirestore.put("address", address);
            poiFirestore.put("description", String.valueOf(binding.textInputEditTextPoiDescription.getText()));
            poiFirestore.put("name", String.valueOf(binding.textInputEditTextPoiName.getText()));

            Timestamp dateTime = null;
            dateTime = Timestamp.now();
            poiFirestore.put("creationDate", dateTime);

            // TODO ottenere poiId e poiAuthor

            userViewModel.addPoi(poiFirestore);
        });

    }
}