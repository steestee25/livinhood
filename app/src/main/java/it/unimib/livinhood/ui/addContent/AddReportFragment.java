package it.unimib.livinhood.ui.addContent;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.navigation.Navigation;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

import io.grpc.internal.JsonParser;
import it.unimib.livinhood.R;
import it.unimib.livinhood.data.service.SendNotificationApiService;
import it.unimib.livinhood.model.weather.Weather;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.WeatherParser;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AddReportFragment extends Fragment {

    private static final String TAG = AddReportFragment.class.getSimpleName();

    public AddReportFragment() {
        // Required empty public constructor
    }

    public static AddReportFragment newInstance() {
        return new AddReportFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_report, container, false);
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

        Button buttonAddReport = view.findViewById(R.id.button_add_report);
        buttonAddReport.setOnClickListener(v -> {
            boolean isConnected = isConnected();

            if (isConnected) {
            } else {
                Snackbar snackbar = Snackbar
                        .make(getView(), R.string.no_connection, Snackbar.LENGTH_LONG);
                snackbar.show();
            }

            SendNotificationApiService notificationApiService = ServiceLocator.getInstance().getNotificationApiService();

            // Creazione del corpo della richiesta con i dettagli della notifica
            JsonObject notificationBody = new JsonObject();
            notificationBody.addProperty("to", "f5F0hr3xSOqCg48nyhHxcF:APA91bHZLSJZcu7sPoFKjRFsz9LM6zXjbTZ89GmnNU2WwBbA7SfcHpLYXKgtSQlMNw5IC-TOGxqjSRpVRy0dNQ53R9AKAKt8VU2a5veo_wNYIP31Bl2-AsTm-0_9ZEY0uJwpgDSHqYoq");

            JsonObject notification = new JsonObject();
            notification.addProperty("title", "Prova");
            notification.addProperty("body", "Body della notifica");

            notificationBody.add("notification", notification);


            // Effettua la chiamata POST utilizzando Retrofit
            Call<RequestBody> notificationResponseCall = notificationApiService.postNotification(notificationBody,
                    "application/json",
                    "key=AAAALRWeOPc:APA91bFqaCe930T2RwKmWnryiUtYkoFICPlLbGqIqL6ITBhfVwRZ86QV-dN8puJdyd2nQX6Oieh_goimKuFP7qQgJho5fwGeB47lezlgtPX_cW14oHjkyJ2dWYtV4WKHNKBWTjBn_Mxf");

            // Esegue la chiamata in un thread di background
            notificationResponseCall.enqueue(new Callback<RequestBody>() {
                @Override
                public void onResponse(@NonNull Call<RequestBody> call, @NonNull Response<RequestBody> response) {
                    Log.d(TAG, "Response Code: " + response.code());

                    if (response.isSuccessful()) {
                        Log.d(TAG, "onResponse: " + response.isSuccessful());
//                        try {
//                            String responseBody = response.body().string();
//                            JSONObject json = new JSONObject(responseBody);
//
//                            Log.d(TAG, "onResponse: " + json.toString());
//
//                            // Esegui ulteriori azioni con i dati ricevuti
//
//                        } catch (IOException | JSONException e) {
//                            e.printStackTrace();
//                        }
                    } else {
                        try {
                            Log.d(TAG, "onResponse Error: " + response.errorBody().string());
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        // Gestisci errori se la risposta non è come previsto
                    }
                }

                @Override
                public void onFailure(Call<RequestBody> call, Throwable t) {

                }
            });
        });
    }

    /**
     * Checks if the device is connected to Internet.
     * See: https://developer.android.com/training/monitoring-device-state/connectivity-status-type#DetermineConnection
     *
     * @return true if the device is connected to Internet; false otherwise.
     */
    private boolean isConnected() {
        ConnectivityManager cm =
                (ConnectivityManager) requireActivity().getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }

}