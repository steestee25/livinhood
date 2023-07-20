package it.unimib.livinhood.data.source.point_of_interest;

import java.util.List;

import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.point_of_interest.PointOfInterestApiResponse;

/**
 * Base class to get news from a local source.
 */
public abstract class BasePointOfInterestLocalDataSource {
    protected PointOfInterestCallback pointOfInterestCallback;

    public void setPointOfInterestCallback(PointOfInterestCallback pointOfInterestCallback) {
        this.pointOfInterestCallback = pointOfInterestCallback;
    }

    // operazioni da effettuare in locale
    public abstract void getPointOfInterest();
    public abstract void insertPost(PointOfInterestApiResponse pointOfInterestApiResponse);
    public abstract void insertPost(List<PointOfInterest> pointOfInterestList);
}
