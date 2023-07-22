package it.unimib.livinhood.data.repository.weather;

import static it.unimib.livinhood.util.Constants.FRESH_TIMEOUT;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import java.util.List;

import it.unimib.livinhood.data.repository.news.INewsRepositoryWithLiveData;
import it.unimib.livinhood.data.source.news.BaseNewsLocalDataSource;
import it.unimib.livinhood.data.source.news.BaseNewsRemoteDataSource;
import it.unimib.livinhood.data.source.news.NewsCallback;
import it.unimib.livinhood.data.source.weather.BaseWeatherLocalDataSource;
import it.unimib.livinhood.data.source.weather.BaseWeatherRemoteDataSource;
import it.unimib.livinhood.data.source.weather.WeatherCallback;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.news.News;
import it.unimib.livinhood.model.news.NewsApiResponse;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.model.weather.Weather;
import it.unimib.livinhood.model.weather.WeatherApiResponse;
import it.unimib.livinhood.model.weather.WeatherResponse;

/*
siccome NewsRepository...Data implementa NewsCallback è registrato per ricevere le notifiche quando
i metodi vengono usati
 */

/**
 * Repository class to get the news from local or from a remote source.
 */
// non contiene più la logica concreta per andare a fare il recupero delle informazioni ma questa
// cosa viene delegata alle classi DataSource che riceverà in ingresso come argomento nel costruttore
public class WeatherRepositoryWithLiveData implements IWeatherRepositoryWithLiveData, WeatherCallback {

    private static final String TAG = WeatherRepositoryWithLiveData.class.getSimpleName();

    private final MutableLiveData<Result> weatherMutableLiveData;
    private final BaseWeatherRemoteDataSource weatherRemoteDataSource;
    private final BaseWeatherLocalDataSource weatherLocalDataSource;

    /*
     BaseNewsRemoteDataSource si occupa della chiamata all'API
     BaseNewsLocalDataSource si occupa di andare a scrivere sul db in locale
     BaseFavoriteNewsDataSource si occupa dell'interazione con Firebase Realtime Database
    */

    public WeatherRepositoryWithLiveData(BaseWeatherRemoteDataSource weatherRemoteDataSource,
                                         BaseWeatherLocalDataSource weatherLocalDataSource
    ) {

        weatherMutableLiveData = new MutableLiveData<>();
        this.weatherRemoteDataSource = weatherRemoteDataSource;
        this.weatherLocalDataSource = weatherLocalDataSource;
        // le DataSource settano la callback con il repository che mi ritrovo
        this.weatherRemoteDataSource.setWeatherCallback(this);
        this.weatherLocalDataSource.setWeatherCallback(this);
    }

    @Override
    public MutableLiveData<Result> fetchWeather(String latitude, String longitude) {
        weatherRemoteDataSource.getWeather(latitude, longitude);
        return weatherMutableLiveData;
    }

    @Override
    public void onSuccessFromRemote(WeatherApiResponse weatherApiResponse) {
//        Log.d(TAG, "SUCCESS: " + weatherApiResponse.getWeatherList());
//        weatherMutableLiveData.postValue(new Result.PostResponseSuccess(new PostResponse(postList)));
    }

    @Override
    public void onSuccessFromRemote(List<Weather> weatherList) {
        if (weatherList != null) {
            weatherMutableLiveData.postValue(new Result.WeatherResponseSuccess(new WeatherResponse(weatherList)));
        }
    }

    @Override
    public void onFailureFromRemote(Exception exception) {

    }

    @Override
    public void onSuccessFromLocal(WeatherApiResponse weatherApiResponse) {

    }

    @Override
    public void onFailureFromLocal(Exception exception) {

    }

    @Override
    public void onSuccessSynchronization() {

    }

    @Override
    public void onSuccessDeletion() {

    }
}
