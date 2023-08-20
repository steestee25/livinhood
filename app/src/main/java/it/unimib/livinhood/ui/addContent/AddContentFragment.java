package it.unimib.livinhood.ui.addContent;

import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ID_TOKEN;
import static it.unimib.livinhood.util.Constants.USERNAME;

import android.content.Context;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;

import androidx.activity.result.ActivityResultLauncher;
import androidx.fragment.app.Fragment;

import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.provider.MediaStore;
import android.widget.ImageView;


import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.util.DataEncryptionUtil;


public abstract class AddContentFragment extends Fragment {

    public UserViewModel userViewModel;

    public ActivityResultLauncher<Intent> galleryLauncher;

    public Double lat = null;
    public Double lng = null;
    public String address = null;
    public String imageUrl = null;
    public ImageView chosenImage = null;
    public Map<String, Object> addressFirestore = new HashMap<>();

    // convert geocode into an address
    public String makeAddress(Double lat, Double lng) {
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

                return textViewAddress;

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    // read DataEncriptionUtil to obtain username
    public String getAuthorUsername() {
        DataEncryptionUtil dataEncryptionUtil = new DataEncryptionUtil(getActivity().getApplication());

        String username = null;

        // recupero idToken
        try {
            username = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, USERNAME);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }

        return username;
    }

    // read DataEncriptionUtil to obtain userId
    public String getAuthor() {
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
    public void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    /**
     * Checks if the device is connected to Internet.
     * See: https://developer.android.com/training/monitoring-device-state/connectivity-status-type#DetermineConnection
     *
     * @return true if the device is connected to Internet; false otherwise.
     */
    boolean isConnected() {
        ConnectivityManager cm =
                (ConnectivityManager) requireActivity().getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }

}