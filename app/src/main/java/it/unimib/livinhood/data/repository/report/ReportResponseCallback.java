package it.unimib.livinhood.data.repository.report;

import java.util.List;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.report.Report;

/**
 * Interface to send data from Repositories (that implement
 * IPostRepository interface) to Activity/Fragment.
 */
public interface ReportResponseCallback {
    void onSuccess(List<Report> reportList, long lastUpdate);
    void onFailure(String errorMessage);
    void onPostFavoriteStatusChanged(Report report);
}
