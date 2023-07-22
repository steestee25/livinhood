package it.unimib.livinhood.data.source.weather;

import java.util.List;

import it.unimib.livinhood.data.source.news.NewsCallback;
import it.unimib.livinhood.model.news.News;
import it.unimib.livinhood.model.news.NewsApiResponse;
import it.unimib.livinhood.model.weather.Weather;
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
