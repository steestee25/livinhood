package it.unimib.livinhood.ui.main;

import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ID_TOKEN;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import java.io.IOException;
import java.security.GeneralSecurityException;

import it.unimib.livinhood.R;
import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.ui.welcome.UserViewModelFactory;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.ServiceLocator;


public class AccountFragment extends Fragment{

    private static final String TAG = AccountFragment.class.getSimpleName();
    private static final boolean USE_NAVIGATION_COMPONENT = true;

    private UserViewModel userViewModel;
    DataEncryptionUtil dataEncryptionUtil;
    private TextView textViewUsername;

    private ImageView imageViewProfile;

    public AccountFragment() {
        // Required empty public constructor
    }


    public static AccountFragment newInstance() {
        return new AccountFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        IUserRepository userRepository = ServiceLocator.getInstance().
                getUserRepository(requireActivity().getApplication());
        userViewModel = new ViewModelProvider(
                requireActivity(),
                new UserViewModelFactory(userRepository)).get(UserViewModel.class);
        dataEncryptionUtil = new DataEncryptionUtil(requireActivity().getApplication());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_account, container, false);
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        //setupMenu(view);


        // TODO recuperare username
        /*String idToken = null;
        // recupero idToken
        try {
            idToken = dataEncryptionUtil.readSecretDataWithEncryptedSharedPreferences(
                    ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, ID_TOKEN);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }*/

        //textViewUsername = view.findViewById(R.id.text_username);
        //textViewUsername.setText();

        // fa comparire il simbolo delle impostazioni nella toolbar
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menu.clear();
                // It adds the menu item in the toolbar
                menuInflater.inflate(R.menu.top_app_bar, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                if (menuItem.getItemId() == R.id.settings) {
                    Log.d(TAG, "Settings menu item pressed");
                    Navigation.findNavController(view).navigate(
                            R.id.action_fragment_account_to_settingsFragment2);
                }
                if (menuItem.getItemId() == R.id.add) {
                    Log.d(TAG, "Add menu item pressed");
                    /*Navigation.findNavController(view).navigate(
                            R.id.action_fragment_account_to_addPostFragment);*/

                    BottomSheetFragment bottomSheetFragment = new BottomSheetFragment();
                    Bundle args = new Bundle();
                    args.putInt("imgAddPoi", R.drawable.ic_baseline_add_24);
                    args.putString("textAddPoi", getString(R.string.add_poi));
                    args.putInt("imgAddPost", R.drawable.ic_baseline_add_24);
                    args.putString("textAddPost", getString(R.string.add_post));
                    args.putInt("imgAddReport", R.drawable.ic_baseline_add_24);
                    args.putString("textAddReport", getString(R.string.add_report));
                    bottomSheetFragment.setArguments(args);
                    bottomSheetFragment.show(getActivity().getSupportFragmentManager(), "bottomSheet");
                }
                return false;
            }
            // Use getViewLifecycleOwner() to avoid that the listener
            // associated with a menu icon is called twice
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

    }
}