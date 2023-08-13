package it.unimib.livinhood.ui.preferences;

import static it.unimib.livinhood.util.Constants.EMAIL_ADDRESS;
import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ID_TOKEN;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_CITY_OF_INTEREST;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FIRST_LOADING;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_HOOD_LATITUDE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_HOOD_LONGITUDE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_TOPICS_OF_INTEREST;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_TOPIC_OF_INTEREST;
import static it.unimib.livinhood.util.Constants.USERNAME;

import android.content.Intent;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import it.unimib.livinhood.R;
import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.model.Hood;
import it.unimib.livinhood.model.weather.Weather;
import it.unimib.livinhood.ui.main.MainActivityWithBottomNavigationView;
import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.ui.welcome.UserViewModelFactory;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.HoodsParser;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;
import it.unimib.livinhood.util.WeatherParser;

/**
 * Activity to allow user to choose her news preferences.
 */
public class PostPreferencesActivity extends AppCompatActivity {

    private static final String TAG = PostPreferencesActivity.class.getSimpleName();

    private Spinner spinnerCountries;

    // Mantiene traccia della casella di controllo selezionata
    final CheckBox[] casellaSelezionata = new CheckBox[1];
    final Double[] lat = new Double[1];
    final Double[] lon = new Double[1];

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

        linearProgressIndicator = findViewById(R.id.progress_bar);

        final Button buttonNext = findViewById(R.id.button_next);

        linearProgressIndicator.setVisibility(View.VISIBLE);

        userViewModel.getUserPreferences(userViewModel.getLoggedUser().getIdToken()).
                observe(this, result -> {
                    linearProgressIndicator.setVisibility(View.GONE);
                    setViewsChecked();
                });

        final String[] city = {spinnerCountries.getSelectedItem().toString()};

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.city_array,  // R.array.spinner_items deve essere definito nelle risorse
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCountries.setAdapter(adapter);

        // Aggiungi l'OnItemSelectedListener al tuo Spinner
        spinnerCountries.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                // Otteniamo il layout in cui vogliamo aggiungere le checkbox
                LinearLayout layoutCheckbox = findViewById(R.id.ll_dynamic_checkbox);
                layoutCheckbox.removeAllViews();

                // Esegui l'azione desiderata quando un elemento è selezionato
                city[0] = parentView.getItemAtPosition(position).toString();

                List<Hood> hoods = null;
                hoods = HoodsParser.parseHoods(getApplication(), city[0]);

                // Manteniamo traccia della casella di controllo selezionata
                //final CheckBox[] casellaSelezionata = {null};

                // Ora ho l'array di stringhe hoodArray a disposizione per l'uso.
                // Posso iterare attraverso di esso o fare qualsiasi altra operazione necessaria.
                for (Hood hood : hoods) {
                    // Fai qualcosa con ogni elemento dell'array.
                    CheckBox checkBox = new CheckBox(getApplicationContext());
                    checkBox.setText(hood.getName());
                    layoutCheckbox.addView(checkBox);

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        checkBox.setButtonTintList(getColorStateList(R.color.md_theme_light_primary));
                    }

                    // Aggiungiamo un listener per l'evento di cambiamento dello stato della checkbox
                    checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                            if (isChecked) {
                                // Deseleziona la casella di controllo precedente, se presente
                                if (casellaSelezionata[0] != null) {
                                    casellaSelezionata[0].setChecked(false);
                                }
                                // Imposta la casella di controllo attuale come casella selezionata
                                casellaSelezionata[0] = checkBox;
                                lat[0] = hood.getLat();
                                lon[0] = hood.getLon();
                            } else {
                                // Se la casella di controllo attuale è deselezionata, rimuoviamo il riferimento
                                if (checkBox == casellaSelezionata[0]) {
                                    casellaSelezionata[0] = null;
                                }
                            }
                        }
                    });
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                // Azione da intraprendere quando non è stato selezionato nulla
            }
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
     *
     * @return true if a country has been selected, false otherwise
     */
    private boolean isCountryOfInterestSelected() {

        if (spinnerCountries.getSelectedItem() != null) {
            return true;
        }

        Snackbar.make(findViewById(android.R.id.content), R.string.alert_text_city_of_interest,
                Snackbar.LENGTH_SHORT).show();
        return false;
    }

    /**
     * Checks if at least one topic of interest has been chosen.
     *
     * @return true if at least one topic has been chosen, false otherwise
     */
    private boolean isTopicOfInterestSelected() {

        if (casellaSelezionata[0] != null) {
            return true;
        }

        Snackbar.make(findViewById(android.R.id.content), R.string.alert_text_place_of_interest,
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
        topics.add(casellaSelezionata[0].getText().toString());
        String pointOfInterest = casellaSelezionata[0].getText().toString();

        Log.d(TAG, "saveInformation: " + casellaSelezionata[0].getText().toString());
        Log.d(TAG, "saveInformation: lat " + lat[0]);
        Log.d(TAG, "saveInformation: lon " + lon[0]);

        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(getApplication());
        sharedPreferencesUtil.writeStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_CITY_OF_INTEREST,
                countryShortName);

        sharedPreferencesUtil.writeStringSetData(SHARED_PREFERENCES_FILE_NAME,
                SHARED_PREFERENCES_TOPICS_OF_INTEREST, topics);

        sharedPreferencesUtil.writeStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_TOPIC_OF_INTEREST, pointOfInterest);

        sharedPreferencesUtil.writeStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_HOOD_LATITUDE, lat[0].toString());

        sharedPreferencesUtil.writeStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_HOOD_LONGITUDE, lon[0].toString());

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

        // Otteniamo il layout in cui vogliamo aggiungere le checkbox
        LinearLayout layoutCheckbox = findViewById(R.id.ll_dynamic_checkbox);

        if (topicsOfInterest != null && pointOfInterest != null) {
            for (int i = 0; i < layoutCheckbox.getChildCount(); i++) {
                View child = layoutCheckbox.getChildAt(i);
                if (child instanceof CheckBox) {
                    CheckBox checkBox = (CheckBox) child;
                    String labelText = checkBox.getText().toString();
                    if (pointOfInterest.equals(labelText)) {
                        checkBox.setChecked(true);
                        break;
                    }
                }
            }
        }

        sharedPreferencesUtil.writeStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_TOPIC_OF_INTEREST, pointOfInterest);
        // TODO capire se devo risalvare lat e lon
    }

    /**
     * Allows to get the position of a given country in the string array
     * used to fill the spinner.
     *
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
     *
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
     *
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
