package it.unimib.livinhood.data.source.report_user;

import static it.unimib.livinhood.util.Constants.ENCRYPTED_DATA_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;

import android.util.Log;

import java.util.List;

import it.unimib.livinhood.data.database.PostRoomDatabase;
import it.unimib.livinhood.data.database.ReportUserDao;
import it.unimib.livinhood.model.report_user.ReportUser;
import it.unimib.livinhood.model.report_user.ReportUserApiResponse;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.SharedPreferencesUtil;

/**
 * Class to get report from local database using Room.
 */
public class ReportUserLocalDataSource extends BaseReportUserLocalDataSource {
    private static final String TAG = ReportUserLocalDataSource.class.getSimpleName();

    private final ReportUserDao reportUserDao;
    private final SharedPreferencesUtil sharedPreferencesUtil;
    private final DataEncryptionUtil dataEncryptionUtil;

    public ReportUserLocalDataSource(PostRoomDatabase postRoomDatabase,
                                     SharedPreferencesUtil sharedPreferencesUtil,
                                     DataEncryptionUtil dataEncryptionUtil
    ) {
        this.reportUserDao = postRoomDatabase.reportUserDao();
        this.sharedPreferencesUtil = sharedPreferencesUtil;
        this.dataEncryptionUtil = dataEncryptionUtil;
    }

    /**
     * Gets the report from the local database.
     * The method is executed with an ExecutorService defined in ReportUserRoomDatabase class
     * because the database access cannot been executed in the main thread.
     */
    @Override
    public void getReportUser() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            ReportUserApiResponse reportApiResponse = new ReportUserApiResponse();
            reportApiResponse.setReportUserList(reportUserDao.getAll());
            reportUserCallback.onSuccessFromLocal(reportApiResponse);
        });
    }

    /**
     * Saves the report in the local database.
     * The method is executed with an ExecutorService defined in ReportUserRoomDatabase class
     * because the database access cannot been executed in the main thread.
     *
     * @param reportApiResponse the list of report to be written in the local database.
     */
    @Override
    public void insertReportUser(ReportUserApiResponse reportApiResponse) {
        // tramite execute faccio chiamata in un thread separato
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            // Reads the report from the database
            List<ReportUser> allReportUser = reportUserDao.getAll();
            List<ReportUser> reportUserList = reportApiResponse.getReportUserList();

            Log.d(TAG, "!!!POST!!!" + reportApiResponse);

            if (reportUserList != null) {

                // Checks if the report just downloaded has already been downloaded earlier
                // in order to preserve the report status (marked as favorite or not)
                for (ReportUser report : allReportUser) {
                    // This check works because News and NewsSource classes have their own
                    // implementation of equals(Object) and hashCode() methods
                    if (reportUserList.contains(report)) {
                        // The primary key and the favorite status is contained only in the News objects
                        // retrieved from the database, and not in the News objects downloaded from the
                        // Web Service. If the same report was already downloaded earlier, the following
                        // line of code replaces the the News object in newsList with the corresponding
                        // News object saved in the database, so that it has the primary key and the
                        // favorite status.
                        reportUserList.set(reportUserList.indexOf(report), report);
                    }
                }

                // Writes the report in the database and gets the associated primary keys
                List<Long> insertedReportUserIds = reportUserDao.insertReportUserList(reportUserList);
                for (int i = 0; i < reportUserList.size(); i++) {
                    // Adds the primary key to the corresponding object News just downloaded so that
                    // if the user marks the report as favorite (and vice-versa), we can use its id
                    // to know which report in the database must be marked as favorite/not favorite
                    reportUserList.get(i).setId(insertedReportUserIds.get(i));
                }

                // salvo che le notizie sono appena state scaricate andando a vedere che ore sono ed il giorno
                sharedPreferencesUtil.writeStringData(SHARED_PREFERENCES_FILE_NAME,
                        LAST_UPDATE, String.valueOf(System.currentTimeMillis()));

                // onSuccessFromLocal() fa si che si attivi il rispettivo metodo (onSuccessFromLocal)
                // nel NewsRepository...Data ed ora sono pronto per notificare, attraverso il livedata,
                // i fragment che stanno osservando le evoluzioni (i cambiamenti) sul dato
                reportUserCallback.onSuccessFromLocal(reportApiResponse);
            }
        });
    }

    /**
     * Saves the report in the local database.
     * The method is executed with an ExecutorService defined in ReportUserRoomDatabase class
     * because the database access cannot been executed in the main thread.
     *
     * @param reportUserList the list of report to be written in the local database.
     */
    @Override
    public void insertReportUser(List<ReportUser> reportUserList) {
//        Log.d(TAG, "reportlist" + reportUserList);
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            if (reportUserList != null) {
//                Log.d(TAG, "DENTRO IF");
                // Reads the report from the database
                List<ReportUser> allReportUser = reportUserDao.getAll();

//                Log.d(TAG, "DENTRO IF" + allReportUser);

                // Checks if the report just downloaded has already been downloaded earlier
                // in order to preserve the report status (marked as favorite or not)
                for (ReportUser report : allReportUser) {
//                    Log.d(TAG, "DENTRO FOR" + report);

                    // This check works because News and NewsSource classes have their own
                    // implementation of equals(Object) and hashCode() methods
                    if (reportUserList.contains(report)) {
//                        Log.d(TAG, "REPORT: " + report);
//                        Log.d(TAG, "REPORTLIST: " + reportUserList.indexOf(report));

                        // The primary key and the favorite status is contained only in the News objects
                        // retrieved from the database, and not in the News objects downloaded from the
                        // Web Service. If the same report was already downloaded earlier, the following
                        // line of code replaces the the News object in newsList with the corresponding
                        // News object saved in the database, so that it has the primary key and the
                        // favorite status.
                        report.setSynchronized(true);
                        reportUserList.set(reportUserList.indexOf(report), report);
                    }
                }

                // Writes the report in the database and gets the associated primary keys
                List<Long> insertedReportUserIds = reportUserDao.insertReportUserList(reportUserList);
                for (int i = 0; i < reportUserList.size(); i++) {
                    // Adds the primary key to the corresponding object News just downloaded so that
                    // if the user marks the report as favorite (and vice-versa), we can use its id
                    // to know which report in the database must be marked as favorite/not favorite
                    reportUserList.get(i).setId(insertedReportUserIds.get(i));
                }

                ReportUserApiResponse reportApiResponse = new ReportUserApiResponse();
                reportApiResponse.setReportUserList(reportUserList);
                reportUserCallback.onSuccessFromLocal(reportApiResponse);
                reportUserCallback.onSuccessSynchronization();
            }
        });
    }

    @Override
    public void deleteAll() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            int reportCounter = reportUserDao.getAll().size();
            int reportDeletedReportUser = reportUserDao.deleteAll();

            // It means that everything has been deleted
            if (reportCounter == reportDeletedReportUser) {
                sharedPreferencesUtil.deleteAll(SHARED_PREFERENCES_FILE_NAME);
                dataEncryptionUtil.deleteAll(ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, ENCRYPTED_DATA_FILE_NAME);
                reportUserCallback.onSuccessDeletion();
            }
        });
    }
}
