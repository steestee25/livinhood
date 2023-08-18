package it.unimib.livinhood.data.service;

import static it.unimib.livinhood.util.Constants.NOTIFICATION_API_BASE_URL;

import com.google.gson.JsonObject;

import org.json.JSONObject;

import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

/**
 * Interface for Service to get weather from the Web Service.
 */
public interface SendNotificationApiService {
    // https://webhook.site/fa27324e-ec15-40e9-82f8-4519dd70d911/
    @POST(NOTIFICATION_API_BASE_URL + "send")
    Call<RequestBody> postNotification(@Body JsonObject body,
                                       @Header("Content-Type") String content,
                                       @Header("Authorization") String authorization);
}
