package it.unimib.livinhood.util;

import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.model.weather.Weather;
import it.unimib.livinhood.model.weather.WeatherApiResponse;

public class WeatherParser {
    private static final String TAG = WeatherParser.class.getSimpleName();

    public static List<Weather> parseWeather(String jsonString) {
        String inputTmp = jsonString.replaceAll("\"", "");

        Log.d(TAG, inputTmp);

        List<Weather> weatherList = new ArrayList<>();

        int weatherLength = 7;

        inputTmp = inputTmp.substring(inputTmp.indexOf("daily:{time") + 13);
        Log.d(TAG, inputTmp);

        /* ottiene array di date */
        String timeTmp = inputTmp;
        String[] time = new String[7];
        for (int i = 0; i < weatherLength; i++) {
            Log.d(TAG, timeTmp.substring(0, timeTmp.indexOf(",")));
            time[i] = timeTmp.substring(0, timeTmp.indexOf(","));
            timeTmp = timeTmp.substring(timeTmp.indexOf(",") + 1);
        }
        time[6] = time[6].substring(0, time[6].length() - 1);


        /* ottiene array di weathercode */
        inputTmp = inputTmp.substring(inputTmp.indexOf("weathercode") + 13);

        String weathercodeTmp = inputTmp;
        String[] weathercode = new String[7];
        for (int i = 0; i < weatherLength; i++) {
            Log.d(TAG, weathercodeTmp.substring(0, weathercodeTmp.indexOf(",")));
            weathercode[i] = weathercodeTmp.substring(0, weathercodeTmp.indexOf(","));
            weathercodeTmp = weathercodeTmp.substring(weathercodeTmp.indexOf(",") + 1);
        }
        weathercode[6] = weathercode[6].substring(0, weathercode[6].length() - 1);

        for (int i = 0; i < weatherLength; i++) {
            Log.d(TAG, weathercode[i]);
        }

        /* ottiene array di tempMax */
        inputTmp = inputTmp.substring(inputTmp.indexOf("temperature_2m_max") + 20);

        String tempMaxTmp = inputTmp;
        String[] tempMax = new String[7];
        for (int i = 0; i < weatherLength; i++) {
            Log.d(TAG, tempMaxTmp.substring(0, tempMaxTmp.indexOf(",")));
            tempMax[i] = tempMaxTmp.substring(0, tempMaxTmp.indexOf(","));
            tempMaxTmp = tempMaxTmp.substring(tempMaxTmp.indexOf(",") + 1);
        }
        tempMax[6] = tempMax[6].substring(0, tempMax[6].length() - 1);

        for (int i = 0; i < weatherLength; i++) {
            Log.d(TAG, tempMax[i]);
        }


        /* ottiene array di tempMin */
        inputTmp = inputTmp.substring(inputTmp.indexOf("temperature_2m_min") + 20);

        String tempMinTmp = inputTmp;
        String[] tempMin = new String[7];
        for (int i = 0; i < weatherLength - 1; i++) {
            Log.d(TAG, tempMinTmp.substring(0, tempMinTmp.indexOf(",")));
            tempMin[i] = tempMinTmp.substring(0, tempMinTmp.indexOf(","));
            tempMinTmp = tempMinTmp.substring(tempMinTmp.indexOf(",") + 1);
        }
        tempMin[6] = tempMinTmp.substring(0, tempMinTmp.indexOf("]"));

        for (int i = 0; i < weatherLength; i++) {
            Log.d(TAG, tempMin[i]);
        }

        for (int i = 0; i < weatherLength; i++) {
            Weather weather = new Weather();

            weather.setDate(time[i]);
            weather.setWeatherCode(weathercode[i]);
            weather.setTempMax(tempMax[i]);
            weather.setTempMin(tempMin[i]);

            weatherList.add(weather);
        }

        Log.d(TAG, "LIST: " + weatherList);

        return weatherList;
    }
}