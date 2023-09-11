package it.unimib.livinhood.ui.home;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import it.unimib.livinhood.data.repository.report.IReportRepositoryWithLiveData;
import it.unimib.livinhood.model.Result;

/**
 * ViewModel to manage the list of Report and the list of favorite Report.
 */
public class ReportViewModel extends ViewModel {

    private static final String TAG = ReportViewModel.class.getSimpleName();

    private final IReportRepositoryWithLiveData reportRepositoryWithLiveData;
    private int page;
    private int currentResults;
    private int totalResults;
    private boolean isLoading;
    private boolean firstLoading;

    // Result perchè: operazione potrebbe andare a buon fine oppure dovrei mostrare errore
    private MutableLiveData<Result> reportListLiveData;
    private MutableLiveData<Result> discoverReportListLiveData;
    private MutableLiveData<Result> reportListLiveDataForMap;
    private MutableLiveData<Result> reportListLiveDataUseLocation;

    public ReportViewModel(IReportRepositoryWithLiveData iReportRepositoryWithLiveData) {
        this.reportRepositoryWithLiveData = iReportRepositoryWithLiveData;
        this.page = 1;
        this.totalResults = 0;
        this.firstLoading = true;
    }

    /**
     * Returns the LiveData object associated with the
     * report list to the Fragment/Activity.
     *
     * @return The LiveData object associated with the report list.
     */
    public MutableLiveData<Result> getReport(String topic, long lastUpdate, String lat, String lon) {
       /* if (reportListLiveData == null) {
            fetchReport(topic, lastUpdate);
        }*/
        fetchReport(topic, lastUpdate, lat, lon);

        /* dato che chiamata è in background, non è detto che siano subito pronti i dati,
        quindi in HomeFragment devo fare getReport(...).observe(...)*/
        return reportListLiveData;
    }

    public MutableLiveData<Result> getReportUseLocation(Double lat, Double lon) {
       /* if (postListLiveData == null) {
            fetchPost(topic, lastUpdate);
        }*/
        fetchReportUseLocation(lat, lon);

        /* dato che chiamata è in background, non è detto che siano subito pronti i dati,
        quindi in HomeFragment devo fare getPost(...).observe(...)*/
        return reportListLiveDataUseLocation;
    }

    public void fetchReport(String topic, String lat, String lon) {
        reportRepositoryWithLiveData.fetchReport(topic, page, lat, lon);
    }

    public void fetchReportUseLocation(Double lat, Double lon) {
        reportListLiveDataUseLocation = reportRepositoryWithLiveData.fetchReportUseLocation(lat, lon);
    }

    /**
     * It uses the Repository to download the report list
     * and to associate it with the LiveData object.
     */
    private void fetchReport(String topic, long lastUpdate, String lat, String lon) {
        reportListLiveData = reportRepositoryWithLiveData.fetchReport(topic, page, lastUpdate, lat, lon);
    }

    /**
     * Returns the LiveData object associated with the
     * list of favorite news to the Fragment/Activity.
     *
     * @return The LiveData object associated with the list of favorite news.
     */
    public MutableLiveData<Result> getDiscoverReportLiveData(String latitude, String longitude) {
//        if (discoverPostListLiveData == null) {
//            getDiscoverPost(latitude, longitude);
//        }

        // esegue chiamata con nuove coordinate ogni volta che si sceglie un pointOfInterest
        getDiscoverReport(latitude, longitude);
        return discoverReportListLiveData;
    }

    /**
     * It uses the Repository to get the list of favorite news
     * and to associate it with the LiveData object.
     */
    private void getDiscoverReport(String latitude, String longitude) {
        discoverReportListLiveData = reportRepositoryWithLiveData.getDiscoverReport(latitude, longitude);
    }

    /**
     * Returns the LiveData object associated with the
     * report list to the Fragment/Activity.
     *
     * @return The LiveData object associated with the report list.
     */
    public MutableLiveData<Result> getAllReportLiveData() {
        getAllReport();
        return reportListLiveDataForMap;
    }

    private void getAllReport() {
        reportListLiveDataForMap = reportRepositoryWithLiveData.getAllReport();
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

    public MutableLiveData<Result> getReportResponseLiveData() {
        return reportListLiveData;
    }
}
