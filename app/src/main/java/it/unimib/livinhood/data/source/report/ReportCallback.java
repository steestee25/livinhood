package it.unimib.livinhood.data.source.report;

import java.util.List;

import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.model.report.ReportApiResponse;

/**
 * Interface to send data from DataSource to Repositories
 * that implement INewsRepositoryWithLiveData interface.
 */
public interface ReportCallback {
    void onSuccessFromRemote(ReportApiResponse reportApiResponse, long lastUpdate);

    void onSuccessFromRemote(List<Report> reportList);

    void onSuccessFromRemoteAllReport(List<Report> reportList);

    void onFailureFromRemoteAllReport(Exception exception);

    void onFailureFromRemote(Exception exception);

    void onSuccessFromLocal(ReportApiResponse reportApiResponse);

    void onFailureFromLocal(Exception exception);

    void onSuccessFromCloudReading(List<Report> reportList);

    void onSuccessFromCloudWriting(Report report);

    void onFailureFromCloud(Exception exception);

    void onSuccessSynchronization();

    void onSuccessDeletion();

    void onSuccessFromRemoteDiscoverReport(List<Report> reportList);

    void onSuccessFromRemoteUseLocation(List<Report> reportList);

}
