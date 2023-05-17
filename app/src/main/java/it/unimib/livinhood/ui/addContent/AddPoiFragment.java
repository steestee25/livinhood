package it.unimib.livinhood.ui.addContent;

import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ID_TOKEN;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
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

import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.databinding.FragmentAddPoiBinding;
import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.ui.welcome.UserViewModelFactory;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.ServiceLocator;


public class AddPoiFragment extends AddContentFragment {

    private static final String TAG = AddPoiFragment.class.getSimpleName();
    private static final boolean USE_NAVIGATION_COMPONENT = true;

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

                    FirebaseStorage storage = FirebaseStorage.getInstance();

                    // Create a storage reference from app
                    StorageReference storageRef = storage.getReference();

                    // generate an imageId
                    String imageId = UUID.randomUUID().toString();

                    // Create a reference to 'pointOfInterests/{imageId}.jpg'
                    StorageReference pointOfInterestsRef = storageRef.child("pointOfInterests/" + imageId + ".jpg");

                    // Get the data from an ImageView as bytes
                    fragmentAddPoiBinding.imageviewChosenImage.setDrawingCacheEnabled(true);
                    fragmentAddPoiBinding.imageviewChosenImage.buildDrawingCache();
                    Bitmap bitmap = ((BitmapDrawable) fragmentAddPoiBinding.imageviewChosenImage.getDrawable()).getBitmap();
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
                    byte[] dataImage = baos.toByteArray();

                    String collectionName = "pointOfInterests";

                    UploadTask uploadTask = pointOfInterestsRef.putBytes(dataImage);
                    uploadTask.addOnFailureListener(exception -> {
                        // Handle unsuccessful uploads
                    }).addOnSuccessListener(taskSnapshot -> {
                        imageUrl = "https://firebasestorage.googleapis.com/v0/b/livinhood-e6dab.appspot.com/o/"+collectionName+"%2F" + imageId + ".jpg?alt=media&token=210e6820-cf72-4e32-a241-d52d1c3bf123";
                        Log.d(TAG, "Image URL: " + imageUrl);
                    });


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
                    .addOnSuccessListener((Activity) getContext(), new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            fragmentAddPoiBinding.buttonSavePoi.setVisibility(View.VISIBLE);
                            fragmentAddPoiBinding.textInputLayoutPoiAddress.setVisibility(View.VISIBLE);

                            if (location != null) {

                                lng = location.getLongitude();
                                lat = location.getLatitude();
                                /*Log.d(TAG, "LNG real:" + lng);
                                Log.d(TAG, "LAT real:" + lat);*/

                                String textViewAddress = makeAddress(lat, lng);

                                fragmentAddPoiBinding.textInputEditTextPoiAddress.setText(textViewAddress);                            }
                        }
                    });
        });

        fragmentAddPoiBinding.buttonSavePoi.setOnClickListener(v -> {
            /*Log.d(TAG, String.valueOf(binding.textInputEditTextPoiName.getText()));*/
            /*Log.d(TAG, String.valueOf(binding.textInputEditTextPoiDescription.getText()));*/
            /*Log.d(TAG, address);*/

            // Create a new POI
            Map<String, Object> poiFirestore = new HashMap<>();
            poiFirestore.put("address", addressFirestore);
            poiFirestore.put("area", new GeoPoint(lat, lng));

            String description  = String.valueOf(fragmentAddPoiBinding.textInputEditTextPoiDescription.getText()).trim();
            description = description.substring(0, 1).toUpperCase() + description.substring(1);
            poiFirestore.put("description", description);
            poiFirestore.put("image", imageUrl);

            String name  = String.valueOf(fragmentAddPoiBinding.textInputEditTextPoiName.getText()).trim();
            name = name.substring(0, 1).toUpperCase() + name.substring(1);
            poiFirestore.put("name", name);

            Timestamp dateTime = null;
            dateTime = Timestamp.now();
            poiFirestore.put("creationDate", dateTime);

            poiFirestore.put("poiAuthor", getAuthor());

            // TODO mettere osservatore che fa tornare ad accountFragment se operazione è andata a buon fine
            userViewModel.addPoi(poiFirestore);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //toolbar.setVisibility(View.VISIBLE); // ripristina la toolbar
        fragmentAddPoiBinding = null;
    }
}