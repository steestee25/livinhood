package it.unimib.livinhood.ui.preferences;

import static it.unimib.livinhood.util.Constants.EMAIL_ADDRESS;
import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ID_TOKEN;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_CITY_OF_INTEREST;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FIRST_LOADING;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_TOPICS_OF_INTEREST;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_TOPIC_OF_INTEREST;
import static it.unimib.livinhood.util.Constants.USERNAME;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import it.unimib.livinhood.R;
import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.ui.main.MainActivityWithBottomNavigationView;
import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.ui.welcome.UserViewModelFactory;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;

/**
 * Activity to allow user to choose her news preferences.
 */
public class PostPreferencesActivity extends AppCompatActivity {

    private static final String TAG = PostPreferencesActivity.class.getSimpleName();

    public static final String BICOCCA = "Bicocca";
    public static final String DUOMO = "Duomo";
    public static final String SANSIRO = "San Siro";

    private Spinner spinnerCountries;
    private CheckBox checkboxBicocca;
    private CheckBox checkboxDuomo;
    private CheckBox checkboxSanSiro;

    private LinearProgressIndicator linearProgressIndicator;

    private ActivityResultLauncher<String> singlePermissionLauncher;
    private ActivityResultContracts.RequestPermission singlePermissionContract;

    private ActivityResultLauncher<String[]> multiplePermissionLauncher;
    private ActivityResultContracts.RequestMultiplePermissions multiplePermissionsContract;

    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_post_preferences_constraint_layout);

        IUserRepository userRepository = ServiceLocator.getInstance().
                getUserRepository(getApplication());
        userViewModel = new ViewModelProvider(
                this, new UserViewModelFactory(userRepository)).get(UserViewModel.class);

        spinnerCountries = findViewById(R.id.spinner_countries);

        checkboxBicocca = findViewById(R.id.checkbox_business);
        checkboxDuomo = findViewById(R.id.checkbox_entertainment);
        checkboxSanSiro = findViewById(R.id.checkbox_general);

        linearProgressIndicator = findViewById(R.id.progress_bar);

        final Button buttonNext = findViewById(R.id.button_next);

        linearProgressIndicator.setVisibility(View.VISIBLE);

        userViewModel.getUserPreferences(userViewModel.getLoggedUser().getIdToken()).
                observe(this, result -> {
                    linearProgressIndicator.setVisibility(View.GONE);
                    setViewsChecked();
                });

        buttonNext.setOnClickListener(view -> {
            if (isCountryOfInterestSelected() && isTopicOfInterestSelected()) {
                Log.d(TAG, "One country of interest and at least one topic has been chosen");
                saveInformation();
                Intent intent = new Intent(this, MainActivityWithBottomNavigationView.class);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        Log.d(TAG, "onSaveInstanceState");
    }

    /**
     * Checks if a city of interest has been selected.
     * @return true if a country has been selected, false otherwise
     */
    private boolean isCountryOfInterestSelected() {

        if (spinnerCountries.getSelectedItem() != null) {
            return true;
        }

        Snackbar.make(findViewById(android.R.id.content), R.string.alert_text_country_of_interest,
                Snackbar.LENGTH_SHORT).show();
        return false;
    }

    /**
     * Checks if at least one topic of interest has been chosen.
     * @return true if at least one topic has been chosen, false otherwise
     */
    private boolean isTopicOfInterestSelected() {

        if (checkboxBicocca.isChecked() || checkboxDuomo.isChecked() ||
                checkboxSanSiro.isChecked()) {
            return true;
        }

        Snackbar.make(findViewById(android.R.id.content), R.string.alert_text_topic_of_interest,
                Snackbar.LENGTH_SHORT).show();
        return false;
    }

    /**
     * Stores the city and the topics of interest chosen by the user
     * in the file system through the use of SharedPreferences API.
     */
    private void saveInformation() {

        String country = spinnerCountries.getSelectedItem().toString();
        String countryShortName = getShortNameCountryOfInterest(country);

        Set<String> topics = new HashSet<>();
        String pointOfInterest = null;

        if (checkboxBicocca.isChecked()) {
            topics.add(BICOCCA);
            pointOfInterest = BICOCCA;
        }
        if (checkboxDuomo.isChecked()) {
            topics.add(DUOMO);
            pointOfInterest = DUOMO;
        }
        if (checkboxSanSiro.isChecked()) {
            topics.add(SANSIRO);
            pointOfInterest = SANSIRO;
        }

        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(getApplication());
        sharedPreferencesUtil.writeStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_CITY_OF_INTEREST,
                countryShortName);

        sharedPreferencesUtil.writeStringSetData(SHARED_PREFERENCES_FILE_NAME,
                SHARED_PREFERENCES_TOPICS_OF_INTEREST, topics);

        sharedPreferencesUtil.writeStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_TOPIC_OF_INTEREST, pointOfInterest);

        sharedPreferencesUtil.writeBooleanData(SHARED_PREFERENCES_FILE_NAME,
                SHARED_PREFERENCES_FIRST_LOADING, true);

        DataEncryptionUtil dataEncryptionUtil = new DataEncryptionUtil(getApplication());


        String email = null;
        String username = null;
        String idToken = null;

        // recupero idToken
        try {
            email = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, EMAIL_ADDRESS);
            username = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, USERNAME);
            idToken = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, ID_TOKEN);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }

        // salvo preferenze
        userViewModel.saveUserPreferences(countryShortName, topics, idToken);
    }

    /**
     * Sets the spinner and the checkbox values based on what it has been saved in the
     * SharedPreferences file.
     */
    private void setViewsChecked() {
        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(getApplication());

        String countryOfInterest = sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_CITY_OF_INTEREST);
        Set<String> topicsOfInterest = sharedPreferencesUtil.readStringSetData(SHARED_PREFERENCES_FILE_NAME,
                SHARED_PREFERENCES_TOPICS_OF_INTEREST);
        String pointOfInterest = sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_TOPIC_OF_INTEREST);

        if (countryOfInterest != null) {
            spinnerCountries.setSelection(
                    getSpinnerPositionBasedOnValue(getUserVisibleCountryOfInterest(countryOfInterest)));
        }
        if (topicsOfInterest != null) {
            if (topicsOfInterest.contains(BICOCCA)) {
                checkboxBicocca.setChecked(true);
                pointOfInterest = BICOCCA;
            }
            if (topicsOfInterest.contains(DUOMO)) {
                checkboxDuomo.setChecked(true);
                pointOfInterest = DUOMO;
            }
            if (topicsOfInterest.contains(SANSIRO)) {
                checkboxSanSiro.setChecked(true);
                pointOfInterest = SANSIRO;
            }
        }

        sharedPreferencesUtil.writeStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_TOPIC_OF_INTEREST, pointOfInterest);


        checkboxBicocca.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkboxDuomo.setChecked(false);
                checkboxSanSiro.setChecked(false);
            }
        });

        checkboxDuomo.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkboxBicocca.setChecked(false);
                checkboxSanSiro.setChecked(false);
            }
        });

        checkboxSanSiro.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkboxBicocca.setChecked(false);
                checkboxDuomo.setChecked(false);
            }
        });
    }

    /**
     * Allows to get the position of a given country in the string array
     * used to fill the spinner.
     * @param value the country to be checked in the string array
     * @return the position of the country in the string array
     */
    private int getSpinnerPositionBasedOnValue(String value) {

        String[] countries = getResources().getStringArray(R.array.city_array);

        for (int i = 0; i < countries.length; i++) {
            if (countries[i].equals(value)) {
                return i;
            }
        }

        return 0;
    }

    /**
     * Gets the country name shown to the user.
     * @param shortNameCountryOfInterest the country short name used with NewsAPI.org
     * @return the country name shown to the user
     */
    private String getUserVisibleCountryOfInterest(String shortNameCountryOfInterest) {
        switch (shortNameCountryOfInterest) {
            case "Milano":
                return "Milano";
            case "Napoli":
                return "Napoli";
            case "Roma":
                return "Roma";
            default:
                return null;
        }
    }

    /**
     * Gets the country short name used with NewsAPI.org
     * @param userVisibleCountryOfInterest the country name shown to the user
     * @return the country short name used with NewsAPI.org
     */
    private String getShortNameCountryOfInterest(String userVisibleCountryOfInterest) {
        if (userVisibleCountryOfInterest.equals("Milano")) {
            return "Milano";
        } else if (userVisibleCountryOfInterest.equals("Napoli")) {
            return "Napoli";
        } else if (userVisibleCountryOfInterest.equals("Roma")) {
            return "Roma";
        }
        return null;
    }
}
