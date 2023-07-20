package it.unimib.livinhood.data.source.point_of_interest;

import java.util.List;

import it.unimib.livinhood.data.source.post_user.PostUserCallback;
import it.unimib.livinhood.model.Post;

/**
 * Base class to get the user favorite news from a remote source.
 */
public abstract class BasePointOfInterestRemoteDataSource {

    protected PointOfInterestCallback pointOfInterestCallback;

    public void setPointOfInterestCallback(PointOfInterestCallback pointOfInterestCallback) {
        this.pointOfInterestCallback = pointOfInterestCallback;
    }
    public abstract void getPointOfInterest(String query);
}
