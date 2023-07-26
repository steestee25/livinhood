package it.unimib.livinhood.data.repository.point_of_interest;

import androidx.lifecycle.MutableLiveData;

import it.unimib.livinhood.model.Result;

public interface IPointOfInterestRepositoryWithLiveData {
    MutableLiveData<Result> fetchPointOfInterest(long lastUpdate);
}
