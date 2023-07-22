package it.unimib.livinhood.data.repository.weather;

import java.util.List;

import it.unimib.livinhood.model.news.News;
import it.unimib.livinhood.model.weather.Weather;

/**
 * Interface to send data from Repositories that implement
 * INewsRepository interface to Activity/Fragment.
 */
public interface WeatherResponseCallback {
    void onSuccess(List<Weather> weatherList, long lastUpdate);
    void onFailure(String errorMessage);
}
