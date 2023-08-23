package it.unimib.livinhood.util;

import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import it.unimib.livinhood.R;
import it.unimib.livinhood.model.weather.Weather;

public class WeatherParser {
    private static final String TAG = WeatherParser.class.getSimpleName();

    static Map<String, Integer> imageFromCode = new HashMap<>();

    public static List<Weather> parseWeather(String jsonString) {
        initializeHashMap();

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

            if (!tempMax[i].contains("."))
                tempMax[i] = tempMax[i] + ".0";
            weather.setTempMax(tempMax[i]);

            if (!tempMin[i].contains("."))
                tempMin[i] = tempMin[i] + ".0";
            weather.setTempMin(tempMin[i]);
            weather.setUrlToImage(imageFromCode.get(weather.getWeatherCode()));

            weatherList.add(weather);
        }

        Log.d(TAG, "LIST: " + weatherList);

        return weatherList;
    }

    private static void initializeHashMap() {
        imageFromCode.put("0", R.drawable.weather_sun);

        imageFromCode.put("1", R.drawable.weather_sun);
        imageFromCode.put("2", R.drawable.weather_partly_cloudy_day);
        imageFromCode.put("3", R.drawable.weather_clouds_gray);

        imageFromCode.put("45", R.drawable.weather_haze);
        imageFromCode.put("48", R.drawable.weather_haze);

        imageFromCode.put("51", R.drawable.weather_light_rain);
        imageFromCode.put("53", R.drawable.weather_light_rain);
        imageFromCode.put("55", R.drawable.weather_light_rain);

        imageFromCode.put("56", R.drawable.weather_light_rain);
        imageFromCode.put("57", R.drawable.weather_light_rain);

        imageFromCode.put("61", R.drawable.weather_light_rain);
        imageFromCode.put("63", R.drawable.weather_rain);
        imageFromCode.put("65", R.drawable.weather_heavy_rain);

        imageFromCode.put("66", R.drawable.weather_light_rain);
        imageFromCode.put("67", R.drawable.weather_heavy_rain);

        imageFromCode.put("71", R.drawable.weather_light_snow);
        imageFromCode.put("73", R.drawable.weather_snow);
        imageFromCode.put("75", R.drawable.weather_snow_storm);

        imageFromCode.put("77", R.drawable.weather_snow_storm);

        imageFromCode.put("80", R.drawable.weather_light_rain);
        imageFromCode.put("81", R.drawable.weather_rain);
        imageFromCode.put("82", R.drawable.weather_heavy_rain);

        imageFromCode.put("85", R.drawable.weather_snow_storm);
        imageFromCode.put("86", R.drawable.weather_snow_storm);

        imageFromCode.put("95", R.drawable.weather_storm);
        imageFromCode.put("96", R.drawable.weather_storm_with_heavy_rain);
        imageFromCode.put("99", R.drawable.weather_storm_with_heavy_rain);
    }
}