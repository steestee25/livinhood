package it.unimib.livinhood.data.source.weather;

import java.util.List;

import it.unimib.livinhood.model.weather.Weather;
import it.unimib.livinhood.model.weather.WeatherApiResponse;

/**
 * Interface to send data from DataSource to Repositories
 * that implement INewsRepositoryWithLiveData interface.
 */
public interface WeatherCallback {
    void onSuccessFromRemote(WeatherApiResponse weatherApiResponse);
    void onSuccessFromRemote(List<Weather> weatherList);
    void onFailureFromRemote(Exception exception);
    void onSuccessFromLocal(WeatherApiResponse weatherApiResponse);
    void onFailureFromLocal(Exception exception);
    void onSuccessSynchronization();
    void onSuccessDeletion();
}
