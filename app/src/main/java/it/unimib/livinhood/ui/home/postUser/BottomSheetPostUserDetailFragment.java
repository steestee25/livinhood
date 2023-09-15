package it.unimib.livinhood.ui.home.postUser;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import it.unimib.livinhood.R;
import it.unimib.livinhood.data.repository.user.IUserRepository;
import it.unimib.livinhood.dialogFragment.AskDialogFragment;
import it.unimib.livinhood.dialogFragment.OnDialogResultListener;
import it.unimib.livinhood.ui.welcome.UserViewModel;
import it.unimib.livinhood.ui.welcome.UserViewModelFactory;
import it.unimib.livinhood.util.ServiceLocator;

public class BottomSheetPostUserDetailFragment extends BottomSheetDialogFragment implements OnMapReadyCallback, OnDialogResultListener {
    private static final String TAG = BottomSheetPostUserDetailFragment.class.getSimpleName();

    private TextView textViewAuthor;
    private TextInputLayout textLayoutTitle;
    private TextInputEditText textEditTitle;
    private TextInputLayout textLayoutDescription;
    private TextInputEditText textEditDescription;
    private TextView textViewDate;
    private ExtendedFloatingActionButton efabDelete;
    private ExtendedFloatingActionButton efabEdit;

    private String textLatitude;
    private String textLongitude;
    private String textTitle;
    private String textDescription;
    private String textDate;

    private GoogleMap mMap;

    public BottomSheetPostUserDetailFragment() {
        // Required empty public constructor
    }

    public static BottomSheetPostUserDetailFragment newInstance() {
        return new BottomSheetPostUserDetailFragment();
    }

    private UserViewModel userViewModel;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        IUserRepository userRepository = ServiceLocator.getInstance().
                getUserRepository(requireActivity().getApplication());
        userViewModel = new ViewModelProvider(
                requireActivity(),
                new UserViewModelFactory(userRepository)).get(UserViewModel.class);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_bottom_sheet_post_user_detail, container, false);
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map_bottom_sheet_post_user);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        textViewAuthor = view.findViewById(R.id.text_view_username);
        textLayoutTitle = view.findViewById(R.id.text_input_title);
        textEditTitle = view.findViewById(R.id.text_input_edit_text_title);
        textLayoutDescription = view.findViewById(R.id.text_input_description);
        textEditDescription = view.findViewById(R.id.text_input_edit_text_description);
        textViewDate = view.findViewById(R.id.chip_date);
        efabDelete = view.findViewById(R.id.extended_fab_area_delete);
        efabEdit = view.findViewById(R.id.extended_fab_area_edit);

        Bundle bundle = getArguments();
        if (bundle != null) {

            String textAuthor = bundle.getString("textAuthorUsername");
            textViewAuthor.setText(textAuthor);

            textLatitude = bundle.getString("textLatitude");
            textLongitude = bundle.getString("textLongitude");

            textTitle = bundle.getString("textTitle");
            textEditTitle.setText(textTitle);

            textDescription = bundle.getString("textDescription");
            textEditDescription.setText(textDescription);

            textDate = bundle.getString("date");
            textViewDate.setText(textDate);

        }

        efabDelete.setOnClickListener(v -> {
            AskDialogFragment dialogFragment = new AskDialogFragment();
            dialogFragment.show(getChildFragmentManager(), "AskDialogFragment");

            // Crea un bundle per passare il messaggio come argomento
            Bundle args = new Bundle();
            args.putString("message", getString(R.string.ask_dialog_question_delete));
            dialogFragment.setArguments(args);

        });

        AtomicBoolean editOrSave = new AtomicBoolean(false);

        efabEdit.setOnClickListener(v -> {
            if (editOrSave.get() == false) {
                textLayoutTitle.setEnabled(true);
                textLayoutDescription.setEnabled(true);
                efabEdit.setIcon(getResources().getDrawable(R.drawable.ic_baseline_done_24));
                editOrSave.set(true);
            } else {
                textLayoutTitle.setEnabled(false);
                textLayoutDescription.setEnabled(false);
                efabEdit.setIcon(getResources().getDrawable(R.drawable.ic_baseline_edit_24));
                editOrSave.set(false);

                AtomicReference<String> oldTitle = new AtomicReference<>(bundle.getString("textTitle"));
                AtomicReference<String> oldDescription = new AtomicReference<>(bundle.getString("textDescription"));

                String newTitle = textEditTitle.getText().toString();
                String newDescription = textEditDescription.getText().toString();

                boolean isConnected = isConnected();

                if (isConnected) {
                    if (!oldTitle.equals(textEditTitle.getText().toString()) || !oldDescription.equals(textEditDescription.getText().toString())) {
                        String id = bundle.getString("textPostUserId");

                        Map<String, Object> postFirestore = new HashMap<>();
                        postFirestore.put("id", id);
                        postFirestore.put("title", newTitle);
                        postFirestore.put("description", newDescription);

                        Log.d(TAG, "userViewModel: " + userViewModel);
                        userViewModel.userUpdatePost(postFirestore).observe(getViewLifecycleOwner(), result -> {
                            if (result) {
                                // update oldTitle and oldDescription
                                oldTitle.set(newTitle);
                                oldDescription.set(newDescription);
                                Snackbar snackbar = Snackbar.make(v, R.string.post_updated, Snackbar.LENGTH_INDEFINITE);
                                snackbar.setAction(R.string.close, v1 -> {
                                    snackbar.dismiss(); // Chiudi lo Snackbar quando l'azione "Chiudi" viene premuta
                                });
                                snackbar.show();
                            } else {
                                Snackbar snackbar = Snackbar.make(v, R.string.error_updating_post, Snackbar.LENGTH_INDEFINITE);
                                snackbar.setAction(R.string.close, v1 -> {
                                    snackbar.dismiss(); // Chiudi lo Snackbar quando l'azione "Chiudi" viene premuta
                                });
                                snackbar.show();
                            }
                        });
                    }
                } else {
                    Snackbar snackbar = Snackbar
                            .make(getView(), R.string.no_connection, Snackbar.LENGTH_LONG);
                    snackbar.show();
                }
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker and move the camera.
        LatLng latLng = new LatLng(Double.parseDouble(textLatitude), Double.parseDouble(textLongitude));
        mMap.addMarker(new MarkerOptions().position(latLng).title(textTitle));

        float zoomLevel = 20.0f;
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, zoomLevel));
    }

    /**
     * Checks if the device is connected to Internet.
     * See: https://developer.android.com/training/monitoring-device-state/connectivity-status-type#DetermineConnection
     *
     * @return true if the device is connected to Internet; false otherwise.
     */
    boolean isConnected() {
        ConnectivityManager cm =
                (ConnectivityManager) requireActivity().getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }

    @Override
    public void onDialogPositiveClick() {
        Bundle args = getArguments();
        if (args != null) {
            String textPostUserId = args.getString("textPostUserId"); // Recupera il messaggio dal bundle

            // Esegui le istruzioni per cancellare il post e gestire il risultato
            userViewModel.userDeletePost(textPostUserId).observe(getViewLifecycleOwner(), result -> {
                if (result) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        Navigation.findNavController(getActivity().requireViewById(R.id.postUserDetailFragment)).navigate(R.id.fragment_account);
                    }

                    Snackbar snackbar = Snackbar.make(requireView(), R.string.post_deleted, Snackbar.LENGTH_INDEFINITE);
                    snackbar.setAction(R.string.close, v1 -> {
                        snackbar.dismiss(); // Chiudi lo Snackbar quando l'azione "Chiudi" viene premuta
                    });
                    snackbar.show();
                } else {
                    Snackbar snackbar = Snackbar.make(requireView(), R.string.error_deleting_post, Snackbar.LENGTH_INDEFINITE);
                    snackbar.setAction(R.string.close, v1 -> {
                        snackbar.dismiss(); // Chiudi lo Snackbar quando l'azione "Chiudi" viene premuta
                    });
                    snackbar.show();
                }
            });
        }
        Log.d(TAG, "onDialogPositiveClick: OK");
    }

    @Override
    public void onDialogNegativeClick() {
        Log.d(TAG, "onDialogNegativeClick: ANNULLA");
    }

}
