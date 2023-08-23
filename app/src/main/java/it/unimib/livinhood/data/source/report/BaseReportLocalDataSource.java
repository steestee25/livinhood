package it.unimib.livinhood.data.source.report;

import java.util.List;

import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.model.report.ReportApiResponse;

/**
 * Base class to get news from a local source.
 */
public abstract class BaseReportLocalDataSource {

    protected ReportCallback reportCallback;

    public void setReportCallback(ReportCallback reportCallback) {
        this.reportCallback = reportCallback;
    }

    // operazioni da effettuare in locale
    public abstract void getReport();
    public abstract void insertReport(ReportApiResponse reportApiResponse);
    public abstract void insertReport(List<Report> reportList);
    public abstract void deleteAll();
}
