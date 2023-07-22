package it.unimib.livinhood.ui.main;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import it.unimib.livinhood.data.repository.news.INewsRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.weather.IWeatherRepositoryWithLiveData;

/**
 * Custom ViewModelProvider to be able to have a custom constructor
 * for the NewsViewModel class.
 */
public class WeatherViewModelFactory implements ViewModelProvider.Factory {

    private final IWeatherRepositoryWithLiveData iWeatherRepositoryWithLiveData;

    public WeatherViewModelFactory(IWeatherRepositoryWithLiveData iWeatherRepositoryWithLiveData) {
        this.iWeatherRepositoryWithLiveData = iWeatherRepositoryWithLiveData;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new WeatherViewModel(iWeatherRepositoryWithLiveData);
    }
}
