package it.unimib.livinhood.data.source.report_user;

import java.util.List;

import it.unimib.livinhood.data.source.report.ReportCallback;
import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.model.report.ReportApiResponse;
import it.unimib.livinhood.model.report_user.ReportUser;
import it.unimib.livinhood.model.report_user.ReportUserApiResponse;

/**
 * Base class to get news from a local source.
 */
public abstract class BaseReportUserLocalDataSource {

    protected ReportUserCallback reportUserCallback;

    public void setReportUserCallback(ReportUserCallback reportUserCallback) {
        this.reportUserCallback = reportUserCallback;
    }

    // operazioni da effettuare in locale
    public abstract void getReportUser();
    public abstract void insertReportUser(ReportUserApiResponse reportUserApiResponse);
    public abstract void insertReportUser(List<ReportUser> reportUserList);
    public abstract void deleteAll();
}
