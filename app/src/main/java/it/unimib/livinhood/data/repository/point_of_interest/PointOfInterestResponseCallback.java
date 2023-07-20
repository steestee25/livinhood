package it.unimib.livinhood.data.repository.point_of_interest;

import java.util.List;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;

/**
 * Interface to send data from Repositories (that implement
 * IPostRepository interface) to Activity/Fragment.
 */
public interface PointOfInterestResponseCallback {
    void onSuccess(List<PointOfInterest> pointOfInterestsList, long lastUpdate);
    void onFailure(String errorMessage);
}
