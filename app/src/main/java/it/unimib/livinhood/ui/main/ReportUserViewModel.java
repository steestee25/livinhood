package it.unimib.livinhood.ui.main;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import it.unimib.livinhood.data.repository.post_user.IPostUserRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.report_user.IReportUserRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.report_user.ReportUserRepositoryWithLiveData;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post_user.PostUser;

/**
 * ViewModel to manage the list of Post and the list of favorite Post.
 */
public class ReportUserViewModel extends ViewModel {

    private static final String TAG = ReportUserViewModel.class.getSimpleName();

    private final IReportUserRepositoryWithLiveData reportUserRepositoryWithLiveData;
    private int page;
    private int currentResults;
    private int totalResults;
    private boolean isLoading;
    private boolean firstLoading;

    // Result perchè: operazione potrebbe andare a buon fine oppure dovrei mostrare errore
    private MutableLiveData<Result> reportUserListLiveData;

    public ReportUserViewModel(IReportUserRepositoryWithLiveData iReportUserRepositoryWithLiveData) {
        this.reportUserRepositoryWithLiveData = iReportUserRepositoryWithLiveData;
        this.page = 1;
        this.totalResults = 0;
        this.firstLoading = true;
    }

    /**
     * Returns the LiveData object associated with the
     * post list to the Fragment/Activity.
     *
     * @return The LiveData object associated with the post list.
     */
    public MutableLiveData<Result> getReportUser(String user, long lastUpdate) {
        if (reportUserListLiveData == null) {
            fetchReportUser(user, lastUpdate);
        }

        /* dato che chiamata è in background, non è detto che siano subito pronti i dati,
        quindi in HomeFragment devo fare getReport(...).observe(...)*/
        return reportUserListLiveData;
    }

    /**
     * It uses the Repository to download the post list
     * and to associate it with the LiveData object.
     */
    private void fetchReportUser(String user, long lastUpdate) {
        reportUserListLiveData = reportUserRepositoryWithLiveData.fetchReportUser(user, page, lastUpdate);
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getTotalResults() {
        return totalResults;
    }

    public void setTotalResults(int totalResults) {
        this.totalResults = totalResults;
    }

    public int getCurrentResults() {
        return currentResults;
    }

    public void setCurrentResults(int currentResults) {
        this.currentResults = currentResults;
    }

    public boolean isLoading() {
        return isLoading;
    }

    public void setLoading(boolean loading) {
        isLoading = loading;
    }

    public boolean isFirstLoading() {
        return firstLoading;
    }

    public void setFirstLoading(boolean firstLoading) {
        this.firstLoading = firstLoading;
    }

    public MutableLiveData<Result> getReportUserResponseLiveData() {
        return reportUserListLiveData;
    }
}
