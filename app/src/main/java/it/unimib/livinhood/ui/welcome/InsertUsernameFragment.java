package it.unimib.livinhood.ui.welcome;

import static it.unimib.livinhood.util.Constants.EMAIL_ADDRESS;
import static it.unimib.livinhood.util.Constants.ENCRYPTED_DATA_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ID_TOKEN;
import static it.unimib.livinhood.util.Constants.PASSWORD;
import static it.unimib.livinhood.util.Constants.USERNAME;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.security.GeneralSecurityException;

import it.unimib.livinhood.R;
import it.unimib.livinhood.ui.preferences.NewsPreferencesActivity;
import it.unimib.livinhood.util.DataEncryptionUtil;

public class InsertUsernameFragment extends Fragment {

    private static final String TAG = InsertUsernameFragment.class.getSimpleName();
    private static final boolean USE_NAVIGATION_COMPONENT = true;

    private DataEncryptionUtil dataEncryptionUtil;

    public InsertUsernameFragment() {
        // Required empty public constructor
    }

    public static InsertUsernameFragment newInstance() {
        return new InsertUsernameFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_insert_username, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dataEncryptionUtil = new DataEncryptionUtil(requireActivity().getApplication());

        String email = null;
        String idToken = null;
        try {
            email = dataEncryptionUtil.
                    readSecretDataWithEncryptedSharedPreferences(
                            ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, EMAIL_ADDRESS);
            // TODO valutare se scrivere anche password su firestore
            /*Log.d(TAG, "Password from encrypted SharedPref: " + dataEncryptionUtil.
                    readSecretDataWithEncryptedSharedPreferences(
                            ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, PASSWORD));*/
            idToken = dataEncryptionUtil.
                    readSecretDataWithEncryptedSharedPreferences(
                            ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, ID_TOKEN);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }

        final Button buttonNext = view.findViewById(R.id.button_next);

        final TextInputEditText textUsername = view.findViewById(R.id.text_input_edit_text_username);

        // TODO impostare i controlli sullo username
        buttonNext.setOnClickListener(v -> {
            Log.d(TAG, textUsername.getText().toString().trim());
            saveUserData(textUsername.getText().toString().trim());
            startActivityBasedOnCondition(NewsPreferencesActivity.class,
                    R.id.action_insertUsernameFragment_to_newsPreferencesActivity);
        });
    }

    /**
     * Encrypts login data using DataEncryptionUtil class.
     *
     * @param textUsername The username to be encrypted and saved
     */
    private void saveUserData(String textUsername) {
        try {
            dataEncryptionUtil.writeSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, USERNAME, textUsername);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Starts another Activity using Intent or NavigationComponent.
     *
     * @param destinationActivity The class of Activity to start.
     * @param destination         The ID associated with the action defined in welcome_nav_graph.xml.
     */
    private void startActivityBasedOnCondition(Class<?> destinationActivity, int destination) {
        if (USE_NAVIGATION_COMPONENT) {
            Navigation.findNavController(requireView()).navigate(destination);
        } else {
            Intent intent = new Intent(requireContext(), destinationActivity);
            startActivity(intent);
        }
        requireActivity().finish();
    }
}