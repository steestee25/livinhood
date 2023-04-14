package it.unimib.livinhood.ui.main;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.navigation.Navigation;

import it.unimib.livinhood.R;


public class AccountFragment extends Fragment implements ItemListDialogFragment.Listener {

    private static final String TAG = AccountFragment.class.getSimpleName();
    private static final boolean USE_NAVIGATION_COMPONENT = true;
    ;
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

        // fa comparire il simbolo delle impostazioni nella toolbar
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                //menu.clear();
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

                    String positionsData[] = {getString(R.string.add_post), getString(R.string.add_report)};
                    ItemListDialogFragment.newInstance(positionsData).show(getChildFragmentManager(), ItemListDialogFragment.class.getName());
                }
                return false;
            }
            // Use getViewLifecycleOwner() to avoid that the listener
            // associated with a menu icon is called twice
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

    }

    @Override
    public void onItemClicked(int position) {
        switch (position) {
            // TODO capire perchè funziona sia con requireView che con getView
            case 0:
                Navigation.findNavController(getView()).navigate(
                        R.id.action_fragment_account_to_addPostFragment);
                //Log.d(TAG, "post");
                break;
            case 1:
                Navigation.findNavController(getView()).navigate(
                        R.id.action_fragment_account_to_addReportFragment);
                //Log.d(TAG, "report");
                break;
            default:
        }
    }
}