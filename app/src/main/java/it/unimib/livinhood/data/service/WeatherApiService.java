package it.unimib.livinhood.data.service;

import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_CURRENT_WEATHER_PARAMETER;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_DAILY_PARAMETER;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_ENDPOINT;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_END_DATE_PARAMETER;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_LATITUDE_PARAMETER;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_LONGITUDE_PARAMETER;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_START_DATE_PARAMETER;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_TIMEZONE_PARAMETER;
import static it.unimib.livinhood.util.Constants.TOP_HEADLINES_WEATHER_ENDPOINT;

import it.unimib.livinhood.model.weather.WeatherApiResponse;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Interface for Service to get weather from the Web Service.
 */
public interface WeatherApiService {
    @GET(TOP_HEADLINES_WEATHER_ENDPOINT)
    Call<ResponseBody> getWeather(
            @Query(TOP_HEADLINES_LATITUDE_PARAMETER) Double latitude,
            @Query(TOP_HEADLINES_LONGITUDE_PARAMETER) Double longitude,
            // String[] daily è la parte dx: daily = ...
            @Query(TOP_HEADLINES_DAILY_PARAMETER) String[] daily,
            @Query(TOP_HEADLINES_TIMEZONE_PARAMETER) String timezone,
            @Query(TOP_HEADLINES_START_DATE_PARAMETER) String startDate,
            @Query(TOP_HEADLINES_END_DATE_PARAMETER) String endDate,
            @Query(TOP_HEADLINES_CURRENT_WEATHER_PARAMETER) Boolean currentWeather);
}
