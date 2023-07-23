package it.unimib.livinhood.data.repository.point_of_interest;

import static it.unimib.livinhood.util.Constants.FRESH_TIMEOUT;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.data.source.point_of_interest.BasePointOfInterestLocalDataSource;
import it.unimib.livinhood.data.source.point_of_interest.BasePointOfInterestRemoteDataSource;
import it.unimib.livinhood.data.source.point_of_interest.PointOfInterestCallback;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.point_of_interest.PointOfInterestApiResponse;
import it.unimib.livinhood.model.post_user.PostUser;

/*
siccome PostRepository...Data implementa PostCallback è registrato per ricevere le notifiche quando
i metodi vengono usati
 */

/**
 * Repository class to get the post from local or from a remote source.
 */
// non contiene più la logica concreta per andare a fare il recupero delle informazioni ma questa
// cosa viene delegata alle classi DataSource che riceverà in ingresso come argomento nel costruttore
public class PointOfInterestRepositoryWithLiveData implements IPointOfInterestRepositoryWithLiveData, PointOfInterestCallback {

    private static final String TAG = PointOfInterestRepositoryWithLiveData.class.getSimpleName();

    private final MutableLiveData<Result> allPointOfInterestMutableLiveData;
    private final MutableLiveData<Result> pointOfInterestMutableLiveData;
    private final BasePointOfInterestRemoteDataSource pointOfInterestRemoteDataSource;
    private final BasePointOfInterestLocalDataSource pointOfInterestLocalDataSource;

    /*
     BasePostRemoteDataSource si occupa della chiamata all'API
     BasePostLocalDataSource si occupa di andare a scrivere sul db in locale
     BaseFavoritePostDataSource si occupa dell'interazione con Firebase Realtime Database
    */

    public PointOfInterestRepositoryWithLiveData(BasePointOfInterestRemoteDataSource pointOfInterestRemoteDataSource,
                                                 BasePointOfInterestLocalDataSource pointOfInterestLocalDataSource) {

        allPointOfInterestMutableLiveData = new MutableLiveData<>();
        pointOfInterestMutableLiveData = new MutableLiveData<>();
        this.pointOfInterestRemoteDataSource = pointOfInterestRemoteDataSource;
        this.pointOfInterestLocalDataSource = pointOfInterestLocalDataSource;
        // le DataSource settano la callback con il repository che mi ritrovo

        // TODO sistemare
        this.pointOfInterestRemoteDataSource.setPointOfInterestCallback(this);
        this.pointOfInterestLocalDataSource.setPointOfInterestCallback(this);
    }

    @Override
    public MutableLiveData<Result> fetchPointOfInterest(String query, long lastUpdate) {
        long currentTime = System.currentTimeMillis();
        // It gets the post from the Web Service if the last download
        // of the post has been performed more than FRESH_TIMEOUT value ago
        if (currentTime - lastUpdate > FRESH_TIMEOUT) {
            pointOfInterestRemoteDataSource.getPointOfInterest(query);
        } else {
            pointOfInterestLocalDataSource.getPointOfInterest();
        }
        return allPointOfInterestMutableLiveData;
    }

    @Override
    public void onSuccessFromRemote(PointOfInterestApiResponse pointOfInterestApiResponse, long lastUpdate) {
        pointOfInterestLocalDataSource.insertPost(pointOfInterestApiResponse);
    }

    @Override
    public void onSuccessFromRemote(List<PointOfInterest> pointOfInterestList) {
//        postLocalDataSource.insertPost(postApiResponse);
        pointOfInterestLocalDataSource.insertPost(pointOfInterestList);
    }

    @Override
    public void onFailureFromRemote(Exception exception) {
        Result.Error result = new Result.Error(exception.getMessage());
        allPointOfInterestMutableLiveData.postValue(result);
    }

    @Override
    public void onSuccessFromLocal(PointOfInterestApiResponse pointOfInterestApiResponse) {
//        Log.d(TAG, "POI REP LIVE DATA: " + pointOfInterestApiResponse.getPointOfInterestList());
        if (allPointOfInterestMutableLiveData.getValue() != null && allPointOfInterestMutableLiveData.getValue().isSuccess()) {
//            List<PointOfInterest> pointOfInterestList = ((Result.PointOfInterestResponseSuccess) allPointOfInterestMutableLiveData.getValue()).getData().getPointOfInterestList();
            List<PointOfInterest> pointOfInterestList = new ArrayList<>();
            pointOfInterestList.addAll(pointOfInterestApiResponse.getPointOfInterestList());
            pointOfInterestApiResponse.setPointOfInterestList(pointOfInterestList);
            Result.PointOfInterestResponseSuccess result = new Result.PointOfInterestResponseSuccess(pointOfInterestApiResponse);
            // posto risultato ed observer viene notificato
            // uso postvalue() per notificare i LiveData
            allPointOfInterestMutableLiveData.postValue(result);
        } else {
            Result.PointOfInterestResponseSuccess result = new Result.PointOfInterestResponseSuccess(pointOfInterestApiResponse);
            allPointOfInterestMutableLiveData.postValue(result);
        }
    }

    @Override
    public void onFailureFromLocal(Exception exception) {
        Result.Error resultError = new Result.Error(exception.getMessage());
        allPointOfInterestMutableLiveData.postValue(resultError);
        pointOfInterestMutableLiveData.postValue(resultError);
    }

    @Override
    public void onSuccessSynchronization() {
        Log.d(TAG, "Post synchronized from remote");
    }

    @Override
    public void onFailureFromCloud(Exception exception) {
    }
}
