package it.unimib.livinhood.data.source.weather;

import it.unimib.livinhood.data.source.news.NewsCallback;

/**
 * Base class to get news from a remote source.
 */
public abstract class BaseWeatherRemoteDataSource {
    protected WeatherCallback weatherCallback;

    public void setWeatherCallback(WeatherCallback weatherCallback) {
        this.weatherCallback = weatherCallback;
    }

    public abstract void getWeather(String latitude, String longitude);
}
