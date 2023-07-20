package it.unimib.livinhood.data.source.point_of_interest;

import android.graphics.Point;

import java.util.List;

import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.point_of_interest.PointOfInterestApiResponse;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.model.post_user.PostUserApiResponse;

/**
 * Interface to send data from DataSource to Repositories
 * that implement INewsRepositoryWithLiveData interface.
 */
public interface PointOfInterestCallback {
    void onSuccessFromRemote(PointOfInterestApiResponse pointOfInterestApiResponse, long lastUpdate);
    void onSuccessFromRemote(List<PointOfInterest> pointOfInterestList);
    void onFailureFromRemote(Exception exception);
    void onSuccessFromLocal(PointOfInterestApiResponse pointOfInterestApiResponse);
    void onFailureFromLocal(Exception exception);
    void onFailureFromCloud(Exception exception);
    void onSuccessSynchronization();
}
