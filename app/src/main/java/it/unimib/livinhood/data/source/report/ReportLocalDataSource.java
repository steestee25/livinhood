package it.unimib.livinhood.data.source.report;

import static it.unimib.livinhood.util.Constants.ENCRYPTED_DATA_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;

import android.util.Log;

import com.google.firebase.database.core.Repo;

import java.util.List;

import it.unimib.livinhood.data.database.PostDao;
import it.unimib.livinhood.data.database.PostRoomDatabase;
import it.unimib.livinhood.data.database.ReportDao;
import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.model.report.ReportApiResponse;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.SharedPreferencesUtil;

/**
 * Class to get report from local database using Room.
 */
public class ReportLocalDataSource extends BaseReportLocalDataSource {
    private static final String TAG = ReportLocalDataSource.class.getSimpleName();

    private final ReportDao reportDao;
    private final SharedPreferencesUtil sharedPreferencesUtil;
    private final DataEncryptionUtil dataEncryptionUtil;

    public ReportLocalDataSource(PostRoomDatabase postRoomDatabase,
                                 SharedPreferencesUtil sharedPreferencesUtil,
                                 DataEncryptionUtil dataEncryptionUtil
    ) {
        this.reportDao = postRoomDatabase.reportDao();
        this.sharedPreferencesUtil = sharedPreferencesUtil;
        this.dataEncryptionUtil = dataEncryptionUtil;
    }

    /**
     * Gets the report from the local database.
     * The method is executed with an ExecutorService defined in ReportRoomDatabase class
     * because the database access cannot been executed in the main thread.
     */
    @Override
    public void getReport() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            ReportApiResponse reportApiResponse = new ReportApiResponse();
            reportApiResponse.setReportList(reportDao.getAll());
            reportCallback.onSuccessFromLocal(reportApiResponse);
        });
    }

    /**
     * Saves the report in the local database.
     * The method is executed with an ExecutorService defined in ReportRoomDatabase class
     * because the database access cannot been executed in the main thread.
     *
     * @param reportApiResponse the list of report to be written in the local database.
     */
    @Override
    public void insertReport(ReportApiResponse reportApiResponse) {
        // tramite execute faccio chiamata in un thread separato
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            // Reads the report from the database
            List<Report> allReport = reportDao.getAll();
            List<Report> reportList = reportApiResponse.getReportList();

            Log.d(TAG, "!!!POST!!!" + reportApiResponse);

            if (reportList != null) {

                // Checks if the report just downloaded has already been downloaded earlier
                // in order to preserve the report status (marked as favorite or not)
                for (Report report : allReport) {
                    // This check works because News and NewsSource classes have their own
                    // implementation of equals(Object) and hashCode() methods
                    if (reportList.contains(report)) {
                        // The primary key and the favorite status is contained only in the News objects
                        // retrieved from the database, and not in the News objects downloaded from the
                        // Web Service. If the same report was already downloaded earlier, the following
                        // line of code replaces the the News object in newsList with the corresponding
                        // News object saved in the database, so that it has the primary key and the
                        // favorite status.
                        reportList.set(reportList.indexOf(report), report);
                    }
                }

                // Writes the report in the database and gets the associated primary keys
                List<Long> insertedReportIds = reportDao.insertReportList(reportList);
                for (int i = 0; i < reportList.size(); i++) {
                    // Adds the primary key to the corresponding object News just downloaded so that
                    // if the user marks the report as favorite (and vice-versa), we can use its id
                    // to know which report in the database must be marked as favorite/not favorite
                    reportList.get(i).setId(insertedReportIds.get(i));
                }

                // salvo che le notizie sono appena state scaricate andando a vedere che ore sono ed il giorno
                sharedPreferencesUtil.writeStringData(SHARED_PREFERENCES_FILE_NAME,
                        LAST_UPDATE, String.valueOf(System.currentTimeMillis()));

                // onSuccessFromLocal() fa si che si attivi il rispettivo metodo (onSuccessFromLocal)
                // nel NewsRepository...Data ed ora sono pronto per notificare, attraverso il livedata,
                // i fragment che stanno osservando le evoluzioni (i cambiamenti) sul dato
                reportCallback.onSuccessFromLocal(reportApiResponse);
            }
        });
    }

    /**
     * Saves the report in the local database.
     * The method is executed with an ExecutorService defined in ReportRoomDatabase class
     * because the database access cannot been executed in the main thread.
     *
     * @param reportList the list of report to be written in the local database.
     */
    @Override
    public void insertReport(List<Report> reportList) {
//        Log.d(TAG, "reportlist" + reportList);
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            if (reportList != null) {
//                Log.d(TAG, "DENTRO IF");
                // Reads the report from the database
                List<Report> allReport = reportDao.getAll();

//                Log.d(TAG, "DENTRO IF" + allReport);

                // Checks if the report just downloaded has already been downloaded earlier
                // in order to preserve the report status (marked as favorite or not)
                for (Report report : allReport) {
//                    Log.d(TAG, "DENTRO FOR" + report);

                    // This check works because News and NewsSource classes have their own
                    // implementation of equals(Object) and hashCode() methods
                    if (reportList.contains(report)) {
//                        Log.d(TAG, "REPORT: " + report);
//                        Log.d(TAG, "REPORTLIST: " + reportList.indexOf(report));

                        // The primary key and the favorite status is contained only in the News objects
                        // retrieved from the database, and not in the News objects downloaded from the
                        // Web Service. If the same report was already downloaded earlier, the following
                        // line of code replaces the the News object in newsList with the corresponding
                        // News object saved in the database, so that it has the primary key and the
                        // favorite status.
                        report.setSynchronized(true);
                        reportList.set(reportList.indexOf(report), report);
                    }
                }

                // Writes the report in the database and gets the associated primary keys
                List<Long> insertedReportIds = reportDao.insertReportList(reportList);
                for (int i = 0; i < reportList.size(); i++) {
                    // Adds the primary key to the corresponding object News just downloaded so that
                    // if the user marks the report as favorite (and vice-versa), we can use its id
                    // to know which report in the database must be marked as favorite/not favorite
                    reportList.get(i).setId(insertedReportIds.get(i));
                }

                ReportApiResponse reportApiResponse = new ReportApiResponse();
                reportApiResponse.setReportList(reportList);
                reportCallback.onSuccessFromLocal(reportApiResponse);
                reportCallback.onSuccessSynchronization();
            }
        });
    }

    @Override
    public void deleteAll() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            int reportCounter = reportDao.getAll().size();
            int reportDeletedReport = reportDao.deleteAll();

            // It means that everything has been deleted
            if (reportCounter == reportDeletedReport) {
                sharedPreferencesUtil.deleteAll(SHARED_PREFERENCES_FILE_NAME);
                dataEncryptionUtil.deleteAll(ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, ENCRYPTED_DATA_FILE_NAME);
                reportCallback.onSuccessDeletion();
            }
        });
    }
}
