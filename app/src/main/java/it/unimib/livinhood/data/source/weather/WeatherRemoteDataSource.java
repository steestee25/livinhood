package it.unimib.livinhood.data.source.weather;

import static it.unimib.livinhood.util.Constants.API_KEY_ERROR;
import static it.unimib.livinhood.util.Constants.RETROFIT_ERROR;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_PAGE_SIZE_VALUE;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import it.unimib.livinhood.data.service.WeatherApiService;
import it.unimib.livinhood.model.news.NewsApiResponse;
import it.unimib.livinhood.model.weather.Weather;
import it.unimib.livinhood.model.weather.WeatherApiResponse;
import it.unimib.livinhood.ui.main.PostUserViewModel;
import it.unimib.livinhood.util.ServiceLocator;
import it.unimib.livinhood.util.WeatherParser;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Class to get weather from a remote source using Retrofit.
 */
public class WeatherRemoteDataSource extends BaseWeatherRemoteDataSource {
    private final WeatherApiService weatherApiService;
    private static final String TAG = WeatherRemoteDataSource.class.getSimpleName();

    public WeatherRemoteDataSource() {
        // istanzio logica che mi serve per fare la chiamata con retrofit
        this.weatherApiService = ServiceLocator.getInstance().getWeatherApiService();
    }

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String currentDate = sdf.format(new Date());
        return currentDate;
    }

    private String getDateSevenDaysAhead() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 6);
        Date date = calendar.getTime();
        return sdf.format(date);
    }


    @Override
    public void getWeather(String latitude, String longitude) {
        Double latitudeDouble = Double.parseDouble(latitude);
        Double longitudeDouble = Double.parseDouble(longitude);
        String startDate = getCurrentDate();
        String endDate = getDateSevenDaysAhead();
        Call<ResponseBody> weatherResponseCall = weatherApiService.getWeather(latitudeDouble,
                longitudeDouble, new String[]{"weathercode", "temperature_2m_max", "temperature_2m_min"},
                "Europe/Berlin", startDate, endDate,
                false);

        Log.d(TAG, "DATE: " + endDate);

        // Retrofit, usando enqueue, fa chiamata a nuovo thread in background
        weatherResponseCall.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call,
                                   @NonNull Response<ResponseBody> response) {

                if (response.body() != null && response.isSuccessful()) {
                    String responseBody = null;
                    JSONObject json = null;
                    try {
                        responseBody = response.body().string();
                        json = new JSONObject(responseBody);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    List<Weather> weatherList = WeatherParser.parseWeather(String.valueOf(json));

                    Log.d(TAG, "WRDS LIST: " + weatherList);

//                    WeatherApiResponse weatherApiResponse = new WeatherApiResponse();
//                    weatherApiResponse.setWeatherList(weatherList);
                    weatherCallback.onSuccessFromRemote(weatherList);

                } else {
                    // errore segnalato se mi viene tornato qualcosa di strano dal repository
                    weatherCallback.onFailureFromRemote(new Exception(API_KEY_ERROR));
                }
            }

            // se fallisce proprio la chiamata
            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                weatherCallback.onFailureFromRemote(new Exception(RETROFIT_ERROR));
            }
        });
    }
}
