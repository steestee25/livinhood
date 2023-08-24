package it.unimib.livinhood.data.source.report_user;


import it.unimib.livinhood.data.source.report.ReportCallback;

/**
 * Base class to get news from a remote source.
 */
public abstract class BaseReportUserRemoteDataSource {
    protected ReportUserCallback reportUserCallback;

    public void setReportUserCallback(ReportUserCallback reportUserCallback) {
        this.reportUserCallback = reportUserCallback;
    }

    public abstract void getReportUser(String user);


}
