package it.unimib.livinhood.data.source.weather;

import it.unimib.livinhood.model.weather.WeatherApiResponse;

/**
 * Base class to get news from a local source.
 */
public abstract class BaseWeatherLocalDataSource {

    protected WeatherCallback weatherCallback;

    public void setWeatherCallback(WeatherCallback weatherCallback) {
        this.weatherCallback = weatherCallback;
    }

    // operazioni da effettuare in locale
    public abstract void getWeather();
    public abstract void insertWeather(WeatherApiResponse weatherApiResponse);
}
