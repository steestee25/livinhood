package it.unimib.livinhood.ui.welcome;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputEditText;

import it.unimib.livinhood.R;
import it.unimib.livinhood.ui.preferences.NewsPreferencesActivity;

public class InsertUsernameFragment extends Fragment {

    private static final String TAG = InsertUsernameFragment.class.getSimpleName();
    private static final boolean USE_NAVIGATION_COMPONENT = true;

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

        final Button buttonNext = view.findViewById(R.id.button_next);

        final TextInputEditText textUsername = view.findViewById(R.id.text_input_edit_text_username);

        // TODO impostare i controlli sullo username

        buttonNext.setOnClickListener(v ->{
            startActivityBasedOnCondition(NewsPreferencesActivity.class,
                    R.id.action_insertUsernameFragment_to_newsPreferencesActivity);

        });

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