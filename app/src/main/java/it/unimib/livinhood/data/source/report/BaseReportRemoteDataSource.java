package it.unimib.livinhood.data.source.report;


/**
 * Base class to get news from a remote source.
 */
public abstract class BaseReportRemoteDataSource {
    protected ReportCallback reportCallback;

    public void setReportCallback(ReportCallback reportCallback) {
        this.reportCallback = reportCallback;
    }

    public abstract void getReport(String country, int page, String lat, String lon);

    public abstract void getAllReport();

    public abstract void getDiscoverReport(String latitude, String longitude);

    public abstract void getReportUseLocation(Double lat, Double lon);
}
