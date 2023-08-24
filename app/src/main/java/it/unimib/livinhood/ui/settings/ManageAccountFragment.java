package it.unimib.livinhood.ui.settings;

import static it.unimib.livinhood.util.Constants.EMAIL_ADDRESS;
import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.PASSWORD;
import static it.unimib.livinhood.util.Constants.USERNAME;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.IOException;
import java.security.GeneralSecurityException;

import it.unimib.livinhood.R;
import it.unimib.livinhood.databinding.FragmentManageAccountBinding;
import it.unimib.livinhood.databinding.FragmentSettingsBinding;
import it.unimib.livinhood.util.DataEncryptionUtil;

public class ManageAccountFragment extends Fragment {

    private static final String TAG = ManageAccountFragment.class.getSimpleName();

    private FragmentManageAccountBinding fragmentManageAccountBinding;
    DataEncryptionUtil dataEncryptionUtil;

    public ManageAccountFragment() {
        // Required empty public constructor
    }

    public static ManageAccountFragment newInstance() {
        return new ManageAccountFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dataEncryptionUtil = new DataEncryptionUtil(requireActivity().getApplication());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        fragmentManageAccountBinding = FragmentManageAccountBinding.inflate(inflater, container, false);
        return fragmentManageAccountBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String email = null;
        String username = null;
        String password = null;
        // recupero idToken
        try {
            email = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, EMAIL_ADDRESS);
            username = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, USERNAME);
            password = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, PASSWORD);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }

        fragmentManageAccountBinding.textViewUsername.setText(username);
        fragmentManageAccountBinding.textViewYourEmail.setText(email);
        fragmentManageAccountBinding.textViewYourUsername.setText(username);

        if (password != null) {
            StringBuilder hiddenPassword = new StringBuilder();
            for (int i = 0; i < password.length(); i++) {
                hiddenPassword.append("•"); // Aggiunge un pallino per ogni carattere nella password
            }

            fragmentManageAccountBinding.textViewYourPassword.setText(hiddenPassword.toString());
        }

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menu.clear();
                // It adds the menu item in the toolbar
                menuInflater.inflate(R.menu.top_app_bar_edit_account, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int itemId = menuItem.getItemId();

                switch (itemId) {
                    case R.id.explore:
                        Navigation.findNavController(view).navigate(
                                R.id.action_fragment_home_to_postPreferencesFragment);
                        break;
                    case android.R.id.home:
                        Navigation.findNavController(requireView()).navigateUp();
                        break;
                    default:
                        break;
                }

                return false; // Restituisce true se l'evento del menu è stato gestito, altrimenti restituisci false
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);


        /*requireActivity().addMenuProvider(new MenuProvider() {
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
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);*/
    }
}