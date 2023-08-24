package it.unimib.livinhood.data.source.report_user;

import java.util.List;

import it.unimib.livinhood.model.report_user.ReportUser;
import it.unimib.livinhood.model.report_user.ReportUserApiResponse;

/**
 * Interface to send data from DataSource to Repositories
 * that implement INewsRepositoryWithLiveData interface.
 */
public interface ReportUserCallback {
    void onSuccessFromRemote(ReportUserApiResponse reportUserApiResponse, long lastUpdate);

    void onSuccessFromRemote(List<ReportUser> reportUserList);

    void onFailureFromRemote(Exception exception);

    void onSuccessFromLocal(ReportUserApiResponse reportUserApiResponse);

    void onFailureFromLocal(Exception exception);

    void onSuccessFromCloudReading(List<ReportUser> reportUserList);

    void onSuccessFromCloudWriting(ReportUser reportUser);

    void onFailureFromCloud(Exception exception);

    void onSuccessSynchronization();

    void onSuccessDeletion();

}
