package it.unimib.livinhood.data.repository.point_of_interest;

import androidx.lifecycle.MutableLiveData;

import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post_user.PostUser;

public interface IPointOfInterestRepositoryWithLiveData {
    MutableLiveData<Result> fetchPointOfInterest(String query, long lastUpdate);
}
