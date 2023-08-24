package it.unimib.livinhood.data.repository.report_user;

import static it.unimib.livinhood.util.Constants.FRESH_TIMEOUT;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.data.source.report_user.BaseReportUserLocalDataSource;
import it.unimib.livinhood.data.source.report_user.BaseReportUserRemoteDataSource;
import it.unimib.livinhood.data.source.report_user.ReportUserCallback;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.report_user.ReportUser;
import it.unimib.livinhood.model.report_user.ReportUserApiResponse;
import it.unimib.livinhood.model.report_user.ReportUserResponse;

/*
siccome ReportUserRepository...Data implementa ReportUserCallback è registrato per ricevere le notifiche quando
i metodi vengono usati
 */

/**
 * Repository class to get the post from local or from a remote source.
 */
// non contiene più la logica concreta per andare a fare il recupero delle informazioni ma questa
// cosa viene delegata alle classi DataSource che riceverà in ingresso come argomento nel costruttore
public class ReportUserRepositoryWithLiveData implements IReportUserRepositoryWithLiveData, ReportUserCallback {

    private static final String TAG = ReportUserRepositoryWithLiveData.class.getSimpleName();

    private final MutableLiveData<Result> allReportUserMutableLiveData;
    private final MutableLiveData<Result> reportUserMutableLiveData;
    private final BaseReportUserRemoteDataSource reportUserRemoteDataSource;
    private final BaseReportUserLocalDataSource reportUserLocalDataSource;

    /*
     BaseReportUserRemoteDataSource si occupa della chiamata all'API
     BaseReportUserLocalDataSource si occupa di andare a scrivere sul db in locale
     BaseFavoriteReportUserDataSource si occupa dell'interazione con Firebase Realtime Database
    */

    public ReportUserRepositoryWithLiveData(BaseReportUserRemoteDataSource reportUserRemoteDataSource,
                                            BaseReportUserLocalDataSource reportUserLocalDataSource
    ) {

        allReportUserMutableLiveData = new MutableLiveData<>();
        reportUserMutableLiveData = new MutableLiveData<>();

        this.reportUserRemoteDataSource = reportUserRemoteDataSource;
        this.reportUserLocalDataSource = reportUserLocalDataSource;

        // le DataSource settano la callback con il repository che mi ritrovo
        this.reportUserRemoteDataSource.setReportUserCallback(this);
        this.reportUserLocalDataSource.setReportUserCallback(this);

    }

    @Override
    public MutableLiveData<Result> fetchReportUser(String user, int page, long lastUpdate) {
        long currentTime = System.currentTimeMillis();
        // It gets the post from the Web Service if the last download
        // of the post has been performed more than FRESH_TIMEOUT value ago
        if (currentTime - lastUpdate > FRESH_TIMEOUT) {
            reportUserRemoteDataSource.getReportUser(user);
        } else {
            reportUserLocalDataSource.getReportUser();
        }
        return allReportUserMutableLiveData;
    }

    @Override
    public void onSuccessFromRemote(ReportUserApiResponse reportUserApiResponse, long lastUpdate) {
        reportUserLocalDataSource.insertReportUser(reportUserApiResponse);
    }

    @Override
    public void onSuccessFromRemote(List<ReportUser> reportList) {
//        postLocalDataSource.insertReportUser(reportUserApiResponse);
        reportUserLocalDataSource.insertReportUser(reportList);
    }

    @Override
    public void onFailureFromRemote(Exception exception) {
        Result.Error result = new Result.Error(exception.getMessage());
        allReportUserMutableLiveData.postValue(result);
    }

    @Override
    public void onSuccessFromLocal(ReportUserApiResponse reportUserApiResponse) {
        if (allReportUserMutableLiveData.getValue() != null && allReportUserMutableLiveData.getValue().isSuccess()) {
//            List<PostUser> reportList = ((Result.ReportUserResponseSuccess) allReportUserMutableLiveData.getValue()).getData().getPostList();
//            Log.d(TAG, "REPOS: " + reportList);
            List<ReportUser> reportList = new ArrayList<>();
            reportList.addAll(reportUserApiResponse.getReportUserList());
            Log.d(TAG, "REPOS: " + reportList);

            reportUserApiResponse.setReportUserList(reportList);
            Result.ReportUserResponseSuccess result = new Result.ReportUserResponseSuccess(reportUserApiResponse);
            // posto risultato ed observer viene notificato
            // uso postvalue() per notificare i LiveData
            allReportUserMutableLiveData.postValue(result);
        } else {
            Result.ReportUserResponseSuccess result = new Result.ReportUserResponseSuccess(reportUserApiResponse);
            allReportUserMutableLiveData.postValue(result);
        }
    }

    @Override
    public void onFailureFromLocal(Exception exception) {
        Result.Error resultError = new Result.Error(exception.getMessage());
        allReportUserMutableLiveData.postValue(resultError);
        reportUserMutableLiveData.postValue(resultError);
    }

    @Override
    public void onSuccessFromCloudReading(List<ReportUser> reportList) {
        // Favorite post got from Realtime Database the first time
        if (reportList != null) {
            for (ReportUser report : reportList) {
                report.setSynchronized(true);
            }
            reportUserLocalDataSource.insertReportUser(reportList);
            reportUserMutableLiveData.postValue(new Result.ReportUserResponseSuccess(new ReportUserResponse(reportList)));
        }
    }

    @Override
    public void onSuccessFromCloudWriting(ReportUser report) {
        if (report != null && !report.isFavorite()) {
            report.setSynchronized(false);
        }
    }

    @Override
    public void onSuccessSynchronization() {
        Log.d(TAG, "ReportUser synchronized from remote");
    }

    @Override
    public void onFailureFromCloud(Exception exception) {
    }

    @Override
    public void onSuccessDeletion() {

    }

}
