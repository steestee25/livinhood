package it.unimib.livinhood.ui.main;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import it.unimib.livinhood.data.repository.news.INewsRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.weather.IWeatherRepositoryWithLiveData;
import it.unimib.livinhood.model.Result;

/**
 * ViewModel to manage the list of News and the list of favorite News.
 */
public class WeatherViewModel extends ViewModel {

    private static final String TAG = WeatherViewModel.class.getSimpleName();

    private final IWeatherRepositoryWithLiveData weatherRepositoryWithLiveData;
    private int page;
    private int currentResults;
    private int totalResults;
    private boolean isLoading;
    private boolean firstLoading;

    // Result perchè: operazione potrebbe andare a buon fine oppure dovrei mostrare errore
    private MutableLiveData<Result> weatherListLiveData;

    public WeatherViewModel(IWeatherRepositoryWithLiveData iWeatherRepositoryWithLiveData) {
        this.weatherRepositoryWithLiveData = iWeatherRepositoryWithLiveData;
        this.page = 1;
        this.totalResults = 0;
        this.firstLoading = true;
    }

    /**
     * Returns the LiveData object associated with the
     * news list to the Fragment/Activity.
     *
     * @return The LiveData object associated with the news list.
     */
    public MutableLiveData<Result> getWeather(String latitude, String longitude) {
        if (weatherListLiveData == null) {
            fetchWeather(latitude, longitude);
        }

        /* dato che chiamata è in background, non è detto che siano subito pronti i dati,
        quindi in HomeFragment devo fare getNews(...).observe(...)*/
        return weatherListLiveData;
    }

    /**
     * It uses the Repository to download the news list
     * and to associate it with the LiveData object.
     */
    private void fetchWeather(String latitude, String longitude) {
        weatherListLiveData = weatherRepositoryWithLiveData.fetchWeather(latitude, longitude);
        Log.d(TAG, "VIEWMODEL: " + weatherListLiveData);
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getTotalResults() {
        return totalResults;
    }

    public void setTotalResults(int totalResults) {
        this.totalResults = totalResults;
    }

    public int getCurrentResults() {
        return currentResults;
    }

    public void setCurrentResults(int currentResults) {
        this.currentResults = currentResults;
    }

    public boolean isLoading() {
        return isLoading;
    }

    public void setLoading(boolean loading) {
        isLoading = loading;
    }

    public boolean isFirstLoading() {
        return firstLoading;
    }

    public void setFirstLoading(boolean firstLoading) {
        this.firstLoading = firstLoading;
    }

    public MutableLiveData<Result> getWeatherResponseLiveData() {
        return weatherListLiveData;
    }
}
