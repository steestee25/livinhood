package it.unimib.livinhood.data.source.point_of_interest;

import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;

import android.util.Log;

import java.util.List;

import it.unimib.livinhood.data.database.PointOfInterestDao;
import it.unimib.livinhood.data.database.PostRoomDatabase;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.point_of_interest.PointOfInterestApiResponse;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.SharedPreferencesUtil;

/**
 * Class to get post from local database using Room.
 */
public class PointOfInterestLocalDataSource extends BasePointOfInterestLocalDataSource {
    private static final String TAG = PointOfInterestLocalDataSource.class.getSimpleName();

    private final PointOfInterestDao pointOfInterestDao;
    private final SharedPreferencesUtil sharedPreferencesUtil;
    private final DataEncryptionUtil dataEncryptionUtil;

    public PointOfInterestLocalDataSource(PostRoomDatabase postRoomDatabase,
                                          SharedPreferencesUtil sharedPreferencesUtil,
                                          DataEncryptionUtil dataEncryptionUtil
                               ) {
        this.pointOfInterestDao = postRoomDatabase.pointOfInterestDao();
        this.sharedPreferencesUtil = sharedPreferencesUtil;
        this.dataEncryptionUtil = dataEncryptionUtil;
    }

    /**
     * Gets the post from the local database.
     * The method is executed with an ExecutorService defined in PostRoomDatabase class
     * because the database access cannot been executed in the main thread.
     */
    @Override
    public void getPointOfInterest() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            //TODO Fix this instruction
            PointOfInterestApiResponse pointOfInterestApiResponse = new PointOfInterestApiResponse();
            pointOfInterestApiResponse.setPointOfInterestList(pointOfInterestDao.getAll());
            pointOfInterestCallback.onSuccessFromLocal(pointOfInterestApiResponse);
        });
    }

    /**
     * Saves the post in the local database.
     * The method is executed with an ExecutorService defined in PostRoomDatabase class
     * because the database access cannot been executed in the main thread.
     * @param pointOfInterestApiResponse the list of post to be written in the local database.
     */
    @Override
    public void insertPost(PointOfInterestApiResponse pointOfInterestApiResponse) {
        // tramite execute faccio chiamata in un thread separato
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            // Reads the news from the database
            List<PointOfInterest> allPointOfInterest = pointOfInterestDao.getAll();
            List<PointOfInterest> pointOfInterestList = pointOfInterestApiResponse.getPointOfInterestList();

            Log.d(TAG, "!!!POST!!!" + pointOfInterestApiResponse);

            if (pointOfInterestList != null) {

                // Checks if the news just downloaded has already been downloaded earlier
                // in order to preserve the news status (marked as favorite or not)
                for (PointOfInterest pointOfInterest : allPointOfInterest) {
                    // This check works because News and NewsSource classes have their own
                    // implementation of equals(Object) and hashCode() methods
                    if (pointOfInterestList.contains(pointOfInterest)) {
                        // The primary key and the favorite status is contained only in the News objects
                        // retrieved from the database, and not in the News objects downloaded from the
                        // Web Service. If the same news was already downloaded earlier, the following
                        // line of code replaces the the News object in newsList with the corresponding
                        // News object saved in the database, so that it has the primary key and the
                        // favorite status.
                        pointOfInterestList.set(pointOfInterestList.indexOf(pointOfInterest), pointOfInterest);
                    }
                }

                // Writes the news in the database and gets the associated primary keys
                List<Long> insertedPostIds = pointOfInterestDao.insertPointOfInterestList(pointOfInterestList);
                for (int i = 0; i < pointOfInterestList.size(); i++) {
                    // Adds the primary key to the corresponding object News just downloaded so that
                    // if the user marks the news as favorite (and vice-versa), we can use its id
                    // to know which news in the database must be marked as favorite/not favorite
                    pointOfInterestList.get(i).setId(insertedPostIds.get(i));
                }

                // salvo che le notizie sono appena state scaricate andando a vedere che ore sono ed il giorno
                sharedPreferencesUtil.writeStringData(SHARED_PREFERENCES_FILE_NAME,
                        LAST_UPDATE, String.valueOf(System.currentTimeMillis()));

                // onSuccessFromLocal() fa si che si attivi il rispettivo metodo (onSuccessFromLocal)
                // nel NewsRepository...Data ed ora sono pronto per notificare, attraverso il livedata,
                // i fragment che stanno osservando le evoluzioni (i cambiamenti) sul dato
                pointOfInterestCallback.onSuccessFromLocal(pointOfInterestApiResponse);
            }
        });
    }

    /**
     * Saves the post in the local database.
     * The method is executed with an ExecutorService defined in PostRoomDatabase class
     * because the database access cannot been executed in the main thread.
     * @param pointOfInterestList the list of post to be written in the local database.
     */
    @Override
    public void insertPost(List<PointOfInterest> pointOfInterestList) {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            if (pointOfInterestList != null) {

//                Log.d(TAG, "POI LOCAL: " + pointOfInterestList);

                // Reads the news from the database
                List<PointOfInterest> allPointOfInterest = pointOfInterestDao.getAll();
//                Log.d(TAG, "POI LOCAL ALL: " + allPointOfInterest);

                // Checks if the post just downloaded has already been downloaded earlier
                // in order to preserve the post status (marked as favorite or not)
                for (PointOfInterest pointOfInterest : allPointOfInterest) {
                    // This check works because News and NewsSource classes have their own
                    // implementation of equals(Object) and hashCode() methods
                    if (pointOfInterestList.contains(pointOfInterest)) {
                        // The primary key and the favorite status is contained only in the Post objects
                        // retrieved from the database, and not in the Post objects downloaded from the
                        // Web Service. If the same post was already downloaded earlier, the following
                        // line of code replaces the the post object in pointOfInterestList with the corresponding
                        // Post object saved in the database, so that it has the primary key and the
                        // favorite status.
                        pointOfInterest.setSynchronized(true);
                        pointOfInterestList.set(pointOfInterestList.indexOf(pointOfInterest), pointOfInterest);
                    }
                }

                // Writes the posts in the database and gets the associated primary keys
                List<Long> insertedPostIds = pointOfInterestDao.insertPointOfInterestList(pointOfInterestList);
                for (int i = 0; i < pointOfInterestList.size(); i++) {
                    // Adds the primary key to the corresponding object Post just downloaded so that
                    // if the user marks the post as favorite (and vice-versa), we can use its id
                    // to know which post in the database must be marked as favorite/not favorite
                    pointOfInterestList.get(i).setId(insertedPostIds.get(i));
                }

                PointOfInterestApiResponse pointOfInterestApiResponse = new PointOfInterestApiResponse();
                pointOfInterestApiResponse.setPointOfInterestList(pointOfInterestList);
                pointOfInterestCallback.onSuccessFromLocal(pointOfInterestApiResponse);
                pointOfInterestCallback.onSuccessSynchronization();
            }
        });
    }
}
