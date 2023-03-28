package it.unimib.livinhood.ui.preferences;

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

import com.google.android.material.snackbar.Snackbar;

import it.unimib.livinhood.R;
import it.unimib.livinhood.ui.main.MainActivityWithBottomNavigationView;
import it.unimib.livinhood.ui.welcome.LoginFragment;
import it.unimib.livinhood.ui.welcome.RegisterFragment;


public class FavPlacesFragment extends Fragment {

    private static final String TAG = FavPlacesFragment.class.getSimpleName();
    private static final boolean USE_NAVIGATION_COMPONENT = true;

    public FavPlacesFragment() {
        // Required empty public constructor
    }

    public static FavPlacesFragment newInstance() {
        return new FavPlacesFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_fav_places, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // TODO non mostrare navigateUp

        final Button buttonNext = view.findViewById(R.id.button_next);

        buttonNext.setOnClickListener(v -> {
            startActivityBasedOnCondition(MainActivityWithBottomNavigationView.class,
                    R.id.action_favPlacesFragment_to_mainActivityWithBottomNavigationView);
        });
    }

    /**
     * It starts another Activity using Intent or NavigationComponent.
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