package it.unimib.livinhood.ui.home;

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

import android.app.Application;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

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
import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.ui.welcome.UserViewModelFactory;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.HoodsParser;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.SharedPreferencesUtil;

public class PostPreferencesFragment extends Fragment {

    private static final String TAG = PostPreferencesFragment.class.getSimpleName();

    public static final String BICOCCA = "Bicocca";
    public static final String DUOMO = "Duomo";
    public static final String SANSIRO = "San Siro";

    private Spinner spinnerCountries;

    // Mantiene traccia della casella di controllo selezionata
    final CheckBox[] casellaSelezionata = new CheckBox[1];
    final Double[] lat = new Double[1];
    final Double[] lon = new Double[1];

    private LinearProgressIndicator linearProgressIndicator;

    private UserViewModel userViewModel;

    public static PostPreferencesFragment newInstance() {
        return new PostPreferencesFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_post_preferences, container, false);

        IUserRepository userRepository = ServiceLocator.getInstance().getUserRepository((Application) requireContext().getApplicationContext());
        userViewModel = new ViewModelProvider(this, new UserViewModelFactory(userRepository)).get(UserViewModel.class);

        spinnerCountries = rootView.findViewById(R.id.spinner_countries);
        linearProgressIndicator = rootView.findViewById(R.id.progress_bar);

        final Button buttonNext = rootView.findViewById(R.id.button_next);

        linearProgressIndicator.setVisibility(View.VISIBLE);

        userViewModel.getUserPreferences(userViewModel.getLoggedUser().getIdToken()).observe(getViewLifecycleOwner(), result -> {
            linearProgressIndicator.setVisibility(View.GONE);
            setViewsChecked();
        });

        final String[] city = {spinnerCountries.getSelectedItem().toString()};

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(),  // Usa requireContext() per ottenere il contesto del Fragment
                R.array.city_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCountries.setAdapter(adapter);


        spinnerCountries.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                LinearLayout layoutCheckbox = rootView.findViewById(R.id.ll_dynamic_checkbox);

                layoutCheckbox.removeAllViews();
                city[0] = parentView.getItemAtPosition(position).toString();

                List<Hood> hoods = HoodsParser.parseHoods(requireActivity().getApplication(), city[0]);

                for (Hood hood : hoods) {
                    CheckBox checkBox = new CheckBox(requireContext());
                    checkBox.setText(hood.getName());
                    layoutCheckbox.addView(checkBox);

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        checkBox.setButtonTintList(requireContext().getColorStateList(R.color.md_theme_light_primary));
                    }

                    checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                            if (isChecked) {
                                if (casellaSelezionata[0] != null) {
                                    casellaSelezionata[0].setChecked(false);
                                }
                                casellaSelezionata[0] = checkBox;
                                lat[0] = hood.getLat();
                                lon[0] = hood.getLon();
                            } else {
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
                // Gestisci il caso in cui non è selezionato nulla
            }
        });

        buttonNext.setOnClickListener(v -> {
            if (isCountryOfInterestSelected() && isTopicOfInterestSelected()) {
                Log.d(TAG, "One country of interest and at least one topic has been chosen");
                saveInformation();
                Navigation.findNavController(requireView()).navigate(
                        R.id.action_postPreferencesFragment_to_fragment_home);
            }
        });

        return rootView;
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

        // permette di aggiornare la checkbox selezionata in precedenza
        setViewsChecked();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        Log.d(TAG, "onSaveInstanceState");
    }

    private boolean isCountryOfInterestSelected() {
        if (spinnerCountries.getSelectedItem() != null) {
            return true;
        }

        Snackbar.make(requireView(), R.string.alert_text_city_of_interest, Snackbar.LENGTH_SHORT).show();
        return false;
    }

    private boolean isTopicOfInterestSelected() {
        if (casellaSelezionata[0] != null) {
            return true;
        }

        Snackbar.make(requireView(), R.string.alert_text_place_of_interest, Snackbar.LENGTH_SHORT).show();
        return false;
    }

    private void saveInformation() {
        String country = spinnerCountries.getSelectedItem().toString();
        String countryShortName = getShortNameCountryOfInterest(country);

        Set<String> topics = new HashSet<>();
        topics.add(casellaSelezionata[0].getText().toString());
        String pointOfInterest = casellaSelezionata[0].getText().toString();

        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(requireActivity().getApplication());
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

        DataEncryptionUtil dataEncryptionUtil = new DataEncryptionUtil(requireActivity().getApplication());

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

    private void setViewsChecked() {
        SharedPreferencesUtil sharedPreferencesUtil = new SharedPreferencesUtil(requireActivity().getApplication());

        String countryOfInterest = sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_CITY_OF_INTEREST);
        Set<String> topicsOfInterest = sharedPreferencesUtil.readStringSetData(SHARED_PREFERENCES_FILE_NAME,
                SHARED_PREFERENCES_TOPICS_OF_INTEREST);
        String pointOfInterest = sharedPreferencesUtil.readStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_TOPIC_OF_INTEREST);

        if (countryOfInterest != null) {
            spinnerCountries.setSelection(getSpinnerPositionBasedOnValue(getUserVisibleCountryOfInterest(countryOfInterest)));
        }

        // Otteniamo il layout in cui vogliamo aggiungere le checkbox
        LinearLayout layoutCheckbox = getView().findViewById(R.id.ll_dynamic_checkbox);

        if (topicsOfInterest != null && pointOfInterest != null) {
            for (int i = 0; i < layoutCheckbox.getChildCount(); i++) {
                View child = layoutCheckbox.getChildAt(i);
                if (child instanceof CheckBox) {
                    CheckBox checkBox = (CheckBox) child;
                    String labelText = checkBox.getText().toString();
                    Log.d(TAG, "labelText: "+ labelText);
                    if (pointOfInterest.equals(labelText)) {
                        checkBox.setChecked(true);
                        Log.d(TAG, "setViewsChecked: TRUE");
                        break;
                    }
                }
            }
        }

        sharedPreferencesUtil.writeStringData(
                SHARED_PREFERENCES_FILE_NAME, SHARED_PREFERENCES_TOPIC_OF_INTEREST, pointOfInterest);

    }

    private int getSpinnerPositionBasedOnValue(String value) {
        String[] countries = getResources().getStringArray(R.array.city_array);

        for (int i = 0; i < countries.length; i++) {
            if (countries[i].equals(value)) {
                return i;
            }
        }

        return 0;
    }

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
