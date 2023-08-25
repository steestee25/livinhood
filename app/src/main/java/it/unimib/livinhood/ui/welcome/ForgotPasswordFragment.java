package it.unimib.livinhood.ui.welcome;

import android.os.Bundle;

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

import com.google.android.material.snackbar.Snackbar;

import org.apache.commons.validator.routines.EmailValidator;


import it.unimib.livinhood.R;
import it.unimib.livinhood.databinding.FragmentForgotPasswordBinding;
import it.unimib.livinhood.util.DataEncryptionUtil;

public class ForgotPasswordFragment extends Fragment {

    private static final String TAG = ForgotPasswordFragment.class.getSimpleName();

    private DataEncryptionUtil dataEncryptionUtil;

    private FragmentForgotPasswordBinding fragmentForgotPasswordBinding;
    private UserViewModel userViewModel;

    public ForgotPasswordFragment() {
        // Required empty public constructor
    }

    public static ForgotPasswordFragment newInstance() {
        return new ForgotPasswordFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        userViewModel.setAuthenticationError(false);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Inflate the layout for this fragment
        fragmentForgotPasswordBinding = FragmentForgotPasswordBinding.inflate(inflater, container, false);

        return fragmentForgotPasswordBinding.getRoot();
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
                int itemId = menuItem.getItemId();

                switch (itemId) {
                    case android.R.id.home:
                        Log.d(TAG, "onMenuItemSelected: CLICK");
                        Navigation.findNavController(requireView()).navigateUp();
                        break;
                    default:
                        break;
                }

                return false; // Restituisce true se l'evento del menu è stato gestito, altrimenti restituisci false
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        dataEncryptionUtil = new DataEncryptionUtil(requireActivity().getApplication());

        fragmentForgotPasswordBinding.buttonNext.setOnClickListener(v -> {
            String email = fragmentForgotPasswordBinding.textInputEditTextEmail.getText().toString().trim();
            if (isEmailOk(email)) {
                if (!userViewModel.isAuthenticationError()) {
                    userViewModel.sendEmailToRestorePassowrd(email).observe(getViewLifecycleOwner(), result -> {
                        if (result) {
                            fragmentForgotPasswordBinding.buttonNext.setVisibility(View.GONE);
//                            Snackbar snackbar = Snackbar.make(requireActivity().findViewById(android.R.id.content),
//                                    R.string.email_reset,
//                                    Snackbar.LENGTH_INDEFINITE).show();
                            Snackbar snackbar = Snackbar.make(v, R.string.email_reset, Snackbar.LENGTH_INDEFINITE);
                            snackbar.setAction(R.string.close, v1 -> {
                                snackbar.dismiss(); // Chiudi lo Snackbar quando l'azione "Chiudi" viene premuta
                            });
                            snackbar.show();
                        } else {
                            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                                    R.string.error_email,
                                    Snackbar.LENGTH_LONG).show();
                        }
                    });
                } else {
                    userViewModel.setAuthenticationError(true);
                    Snackbar.make(requireActivity().findViewById(android.R.id.content),
                            R.string.check_login_data_message, Snackbar.LENGTH_SHORT).show();
                }
            }
        });

    }

    /**
     * Checks if the email address has a correct format.
     *
     * @param email The email address to be validated
     * @return true if the email address is valid, false otherwise
     */
    private boolean isEmailOk(String email) {
        // Check if the email is valid through the use of this library:
        // https://commons.apache.org/proper/commons-validator/
        if (!EmailValidator.getInstance().isValid((email))) {
            fragmentForgotPasswordBinding.textInputLayoutEmail.setError(getString(R.string.error_email));
            return false;
        } else {
            fragmentForgotPasswordBinding.textInputLayoutEmail.setError(null);
            return true;
        }
    }

}