package it.unimib.livinhood.util;

import android.app.Application;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.model.Hood;

public class HoodsParser {

    private static final String TAG = HoodsParser.class.getSimpleName();
    private static final String HOODS_JSON_FILE = "hoods.json";

    public static List<Hood> parseHoods(Application application, String chosenCity) {
        try {
            InputStream inputStream = application.getAssets().open(HOODS_JSON_FILE);
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));

            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(bufferedReader, JsonObject.class);

            if (jsonObject == null) {
                Log.e(TAG, "Failed to parse JSON object from file");
                return null;
            }

            JsonArray hoodsArray = jsonObject.getAsJsonArray("hoods");
            if (hoodsArray == null) {
                Log.e(TAG, "'hoods' array not found in JSON");
                return null;
            }

            ArrayList<Hood> hoodsList = new ArrayList<>();

            for (JsonElement jsonElement : hoodsArray) {
                JsonObject hoodObject = jsonElement.getAsJsonObject();

                String city = hoodObject.getAsJsonPrimitive("city").getAsString();
                if (city.equals(chosenCity)) {
                    String name = hoodObject.getAsJsonPrimitive("name").getAsString();
                    double latitude = hoodObject.getAsJsonPrimitive("lat").getAsDouble();
                    double longitude = hoodObject.getAsJsonPrimitive("lon").getAsDouble();
                    hoodsList.add(new Hood(city, name, latitude, longitude));
                }
            }

            return hoodsList;
        } catch (IOException e) {
            Log.e(TAG, "IOException during JSON parsing: " + e.getMessage());
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            Log.e(TAG, "Exception during JSON parsing: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
