package it.unimib.livinhood.data.repository.report;

import static it.unimib.livinhood.util.Constants.FRESH_TIMEOUT;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.data.source.report.BaseReportLocalDataSource;
import it.unimib.livinhood.data.source.report.BaseReportRemoteDataSource;
import it.unimib.livinhood.data.source.report.ReportCallback;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.model.report.ReportApiResponse;
import it.unimib.livinhood.model.report.ReportResponse;

/*
siccome ReportRepository...Data implementa ReportCallback è registrato per ricevere le notifiche quando
i metodi vengono usati
 */

/**
 * Repository class to get the post from local or from a remote source.
 */
// non contiene più la logica concreta per andare a fare il recupero delle informazioni ma questa
// cosa viene delegata alle classi DataSource che riceverà in ingresso come argomento nel costruttore
public class ReportRepositoryWithLiveData implements IReportRepositoryWithLiveData, ReportCallback {

    private static final String TAG = ReportRepositoryWithLiveData.class.getSimpleName();

    private final MutableLiveData<Result> allReportMutableLiveData;
    private final MutableLiveData<Result> discoverReportMutableLiveData;
    private final MutableLiveData<Result> allReportMutableLiveDataForMap;
    private final MutableLiveData<Result> reportMutableLiveDataUseLocation;
    private final BaseReportRemoteDataSource reportRemoteDataSource;
    private final BaseReportLocalDataSource reportLocalDataSource;

    /*
     BaseReportRemoteDataSource si occupa della chiamata all'API
     BaseReportLocalDataSource si occupa di andare a scrivere sul db in locale
     BaseFavoriteReportDataSource si occupa dell'interazione con Firebase Realtime Database
    */

    public ReportRepositoryWithLiveData(BaseReportRemoteDataSource reportRemoteDataSource,
                                        BaseReportLocalDataSource reportLocalDataSource
    ) {

        allReportMutableLiveData = new MutableLiveData<>();
        discoverReportMutableLiveData = new MutableLiveData<>();
        allReportMutableLiveDataForMap = new MutableLiveData<>();
        reportMutableLiveDataUseLocation = new MutableLiveData<>();

        this.reportRemoteDataSource = reportRemoteDataSource;
        this.reportLocalDataSource = reportLocalDataSource;

        // le DataSource settano la callback con il repository che mi ritrovo
        this.reportRemoteDataSource.setReportCallback(this);
        this.reportLocalDataSource.setReportCallback(this);

    }

    @Override
    public MutableLiveData<Result> fetchReport(String topic, int page, long lastUpdate, String lat, String lon) {
        long currentTime = System.currentTimeMillis();

        // It gets the post from the Web Service if the last download
        // of the post has been performed more than FRESH_TIMEOUT value ago
        if (currentTime - lastUpdate > FRESH_TIMEOUT) {
            reportRemoteDataSource.getReport(topic, page, lat, lon);
//            postRemoteDataSource.getReportAccount("1XJ3GaJKMyaKTmQacVqMQ9YgkLv2");
        } else {
            reportLocalDataSource.getReport();
        }
        return allReportMutableLiveData;
    }

    public void fetchReport(String topic, int page, String lat, String lon) {
        reportRemoteDataSource.getReport(topic, page, lat, lon);
    }


    @Override
    public MutableLiveData<Result> getAllReport() {
        reportRemoteDataSource.getAllReport();
        return allReportMutableLiveDataForMap;
    }

    @Override
    public MutableLiveData<Result> getDiscoverReport(String latitude, String longitude) {
        reportRemoteDataSource.getDiscoverReport(latitude, longitude);
        return discoverReportMutableLiveData;
    }

    @Override
    public MutableLiveData<Result> fetchReportUseLocation(Double lat, Double lon) {
        reportRemoteDataSource.getReportUseLocation(lat, lon);
        return reportMutableLiveDataUseLocation;
    }


    @Override
    public void onSuccessFromRemote(ReportApiResponse reportApiResponse, long lastUpdate) {
        reportLocalDataSource.insertReport(reportApiResponse);
    }

    @Override
    public void onSuccessFromRemote(List<Report> postList) {
//        postLocalDataSource.insertReport(reportApiResponse);
        reportLocalDataSource.insertReport(postList);
    }


    @Override
    public void onSuccessFromRemoteAllReport(List<Report> postList) {
        if (postList != null) {
            allReportMutableLiveDataForMap.postValue(new Result.ReportResponseSuccess(new ReportResponse(postList)));
        }
    }

    @Override
    public void onFailureFromRemoteAllReport(Exception exception) {
        Result.Error result = new Result.Error(exception.getMessage());
        allReportMutableLiveDataForMap.postValue(result);
    }

    @Override
    public void onSuccessFromRemoteUseLocation(List<Report> reportList) {
        if (reportList != null) {
            reportMutableLiveDataUseLocation.postValue(new Result.ReportResponseSuccess(new ReportResponse(reportList)));
        }
    }

    @Override
    public void onFailureFromRemote(Exception exception) {
        Result.Error result = new Result.Error(exception.getMessage());
        allReportMutableLiveData.postValue(result);
    }

    @Override
    public void onSuccessFromLocal(ReportApiResponse reportApiResponse) {
        if (allReportMutableLiveData.getValue() != null && allReportMutableLiveData.getValue().isSuccess()) {
//            List<Report> postList = ((Result.ReportResponseSuccess) allReportMutableLiveData.getValue()).getData().getReportList();
            List<Report> postList = new ArrayList<>();
            postList.addAll(reportApiResponse.getReportList());
            reportApiResponse.setReportList(postList);
            Result.ReportResponseSuccess result = new Result.ReportResponseSuccess(reportApiResponse);
            // posto risultato ed observer viene notificato
            // uso postvalue() per notificare i LiveData
            allReportMutableLiveData.postValue(result);
        } else {
            Result.ReportResponseSuccess result = new Result.ReportResponseSuccess(reportApiResponse);
            allReportMutableLiveData.postValue(result);
        }
    }

    @Override
    public void onFailureFromLocal(Exception exception) {
        Result.Error resultError = new Result.Error(exception.getMessage());
        allReportMutableLiveData.postValue(resultError);
    }

    @Override
    public void onSuccessFromCloudReading(List<Report> postList) {
        // Favorite post got from Realtime Database the first time
        if (postList != null) {
            for (Report post : postList) {
                post.setSynchronized(true);
            }
            reportLocalDataSource.insertReport(postList);
        }
    }

    @Override
    public void onSuccessFromCloudWriting(Report post) {
        if (post != null && !post.isFavorite()) {
            post.setSynchronized(false);
        }
//        postLocalDataSource.updateReport(post);
//        backupDataSource.getFavoriteReport();
    }

    @Override
    public void onSuccessSynchronization() {
        Log.d(TAG, "Report synchronized from remote");
    }

    @Override
    public void onFailureFromCloud(Exception exception) {
    }

    @Override
    public void onSuccessDeletion() {

    }

    @Override
    public void onSuccessFromRemoteDiscoverReport(List<Report> reportList) {
        if (reportList != null)
            discoverReportMutableLiveData.postValue(new Result.ReportResponseSuccess(new ReportResponse(reportList)));
    }
}
