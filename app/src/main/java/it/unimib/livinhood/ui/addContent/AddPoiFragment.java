package it.unimib.livinhood.ui.addContent;

import static it.unimib.livinhood.util.Constants.EMAIL_ADDRESS;
import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ID_TOKEN;
import static it.unimib.livinhood.util.Constants.USERNAME;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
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
import com.google.android.gms.tasks.OnFailureListener;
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
import java.util.concurrent.Executor;

import it.unimib.livinhood.R;
import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.databinding.FragmentAddPoiBinding;
import it.unimib.livinhood.databinding.FragmentRegisterBinding;
import it.unimib.livinhood.ui.welcome.LoginFragment;
import it.unimib.livinhood.ui.welcome.RegisterFragment;
import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.ui.welcome.UserViewModelFactory;
import it.unimib.livinhood.util.DataEncryptionUtil;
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

    private ImageView chosenImage;
    private ActivityResultLauncher<Intent> galleryLauncher;

    private FusedLocationProviderClient fusedLocationClient;

    private Double lat = null;
    private Double lng = null;
    private String address = null;
    private String imageUrl = null;
    private Map<String, Object> addressFirestore = new HashMap<>();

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

        galleryLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    Uri selectedImageUri = data.getData();
                    // show chosen image using URI
                    binding.imageviewChosenImage.setImageURI(selectedImageUri);

                    // hide icon to add an image
                    binding.imageviewAddPoi.setVisibility(View.GONE);

                    // hide address textview
                    binding.textInputLayoutPoiAddress.setVisibility(View.GONE);

                    FirebaseStorage storage = FirebaseStorage.getInstance();

                    // Create a storage reference from app
                    StorageReference storageRef = storage.getReference();

                    // generate an imageId
                    String imageId = UUID.randomUUID().toString();

                    // Create a reference to 'pointOfInterests/{imageId}.jpg'
                    StorageReference pointOfInterestsRef = storageRef.child("pointOfInterests/" + imageId + ".jpg");

                    // Get the data from an ImageView as bytes
                    binding.imageviewChosenImage.setDrawingCacheEnabled(true);
                    binding.imageviewChosenImage.buildDrawingCache();
                    Bitmap bitmap = ((BitmapDrawable) binding.imageviewChosenImage.getDrawable()).getBitmap();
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

        binding.cardviewAddPoi.setOnClickListener(v -> openGallery());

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
                            binding.buttonSavePoi.setVisibility(View.VISIBLE);
                            binding.textInputLayoutPoiAddress.setVisibility(View.VISIBLE);

                            if (location != null) {

                                lng = location.getLongitude();
                                lat = location.getLatitude();
                                /*Log.d(TAG, "LNG real:" + lng);
                                Log.d(TAG, "LAT real:" + lat);*/

                                makeAddress(lat, lng);
                            }
                        }
                    });
        });

        binding.buttonSavePoi.setOnClickListener(v -> {
            /*Log.d(TAG, String.valueOf(binding.textInputEditTextPoiName.getText()));*/
            /*Log.d(TAG, String.valueOf(binding.textInputEditTextPoiDescription.getText()));*/
            /*Log.d(TAG, address);*/

            // Create a new POI
            Map<String, Object> poiFirestore = new HashMap<>();
            poiFirestore.put("address", addressFirestore);
            poiFirestore.put("area", new GeoPoint(lat, lng));
            poiFirestore.put("description", String.valueOf(binding.textInputEditTextPoiDescription.getText()));
            poiFirestore.put("image", imageUrl);
            poiFirestore.put("name", String.valueOf(binding.textInputEditTextPoiName.getText()));

            Timestamp dateTime = null;
            dateTime = Timestamp.now();
            poiFirestore.put("creationDate", dateTime);

            poiFirestore.put("poiAuthor", getPoiAuthor());

            userViewModel.addPoi(poiFirestore);
        });
    }

    // convert geocode into an address
    private void makeAddress(Double lat, Double lng) {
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

                addressFirestore.put("city", city);
                addressFirestore.put("address", addressLine.substring(0, addressLine.indexOf(',')));
                addressFirestore.put("number", number.substring(0, number.indexOf(',')));
                addressFirestore.put("fullAddress", addressLine);

                String textViewAddress = city + " - " + addressLine.substring(0, addressLine.indexOf(',')) + ", " + number.substring(0, number.indexOf(','));
                Log.d(TAG, textViewAddress);
                binding.textInputEditTextPoiAddress.setText(textViewAddress);

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // read DataEncriptionUtil to obtain userId
    private String getPoiAuthor() {
        // TODO ottenere poiId e poiAuthor
        DataEncryptionUtil dataEncryptionUtil = new DataEncryptionUtil(getActivity().getApplication());

        String idToken = null;

        // recupero idToken
        try {
            idToken = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, ID_TOKEN);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }

        return idToken;
    }

    // show pictures stored on the device
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }
}