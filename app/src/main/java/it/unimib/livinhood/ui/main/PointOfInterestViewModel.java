package it.unimib.livinhood.ui.main;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import it.unimib.livinhood.data.repository.point_of_interest.IPointOfInterestRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.post_user.IPostUserRepositoryWithLiveData;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post_user.PostUser;

/**
 * ViewModel to manage the list of Post and the list of favorite Post.
 */
public class PointOfInterestViewModel extends ViewModel {

    private static final String TAG = PointOfInterestViewModel.class.getSimpleName();

    private final IPointOfInterestRepositoryWithLiveData pointOfInterestRepositoryWithLiveData;

    // Result perchè: operazione potrebbe andare a buon fine oppure dovrei mostrare errore
    private MutableLiveData<Result> pointOfInterestListLiveData;

    public PointOfInterestViewModel(IPointOfInterestRepositoryWithLiveData iPointOfInterestRepositoryWithLiveData) {
        this.pointOfInterestRepositoryWithLiveData = iPointOfInterestRepositoryWithLiveData;
    }

    /**
     * Returns the LiveData object associated with the
     * post list to the Fragment/Activity.
     *
     * @return The LiveData object associated with the post list.
     */
    public MutableLiveData<Result> getPointOfInterest(String query, long lastUpdate) {
        if (pointOfInterestListLiveData == null) {
            fetchPointOfInterest(query, lastUpdate);
        }

        /* dato che chiamata è in background, non è detto che siano subito pronti i dati,
        quindi in HomeFragment devo fare getPost(...).observe(...)*/
        return pointOfInterestListLiveData;
    }

    /**
     * It uses the Repository to download the post list
     * and to associate it with the LiveData object.
     */
    private void fetchPointOfInterest(String query, long lastUpdate) {
        pointOfInterestListLiveData = pointOfInterestRepositoryWithLiveData.fetchPointOfInterest(query, lastUpdate);
    }

    public MutableLiveData<Result> getPointOfInterestResponseLiveData() {
        return pointOfInterestListLiveData;
    }
}
