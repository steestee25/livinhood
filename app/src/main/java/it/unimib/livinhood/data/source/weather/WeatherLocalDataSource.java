package it.unimib.livinhood.data.source.weather;

import static it.unimib.livinhood.util.Constants.ENCRYPTED_DATA_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;

import java.util.List;

import it.unimib.livinhood.data.database.NewsDao;
import it.unimib.livinhood.data.database.NewsRoomDatabase;
import it.unimib.livinhood.data.source.news.BaseNewsLocalDataSource;
import it.unimib.livinhood.model.news.News;
import it.unimib.livinhood.model.news.NewsApiResponse;
import it.unimib.livinhood.model.weather.WeatherApiResponse;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.SharedPreferencesUtil;

/**
 * Class to get weather from local database using Room.
 */
public class WeatherLocalDataSource extends BaseWeatherLocalDataSource {

    @Override
    public void getWeather() {

    }

    @Override
    public void insertWeather(WeatherApiResponse weatherApiResponse) {

    }
}
