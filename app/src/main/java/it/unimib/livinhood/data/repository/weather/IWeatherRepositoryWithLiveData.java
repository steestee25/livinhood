package it.unimib.livinhood.data.repository.weather;

import androidx.lifecycle.MutableLiveData;

import it.unimib.livinhood.model.Result;

public interface IWeatherRepositoryWithLiveData {
    MutableLiveData<Result> fetchWeather(String latitude, String longitude);
}
