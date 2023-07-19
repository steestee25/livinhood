package it.unimib.livinhood.data.source.post;

import static it.unimib.livinhood.util.Constants.ENCRYPTED_DATA_FILE_NAME;
import static it.unimib.livinhood.util.Constants.ENCRYPTED_SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.LAST_UPDATE;
import static it.unimib.livinhood.util.Constants.SHARED_PREFERENCES_FILE_NAME;
import static it.unimib.livinhood.util.Constants.UNEXPECTED_ERROR;

import android.util.Log;

import java.util.List;

import it.unimib.livinhood.data.database.PostDao;
import it.unimib.livinhood.data.database.PostRoomDatabase;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.util.DataEncryptionUtil;
import it.unimib.livinhood.util.SharedPreferencesUtil;

/**
 * Class to get post from local database using Room.
 */
public class PostLocalDataSource extends BasePostLocalDataSource {
    private static final String TAG = PostLocalDataSource.class.getSimpleName();

    private final PostDao postDao;
    private final SharedPreferencesUtil sharedPreferencesUtil;
    private final DataEncryptionUtil dataEncryptionUtil;

    public PostLocalDataSource(PostRoomDatabase postRoomDatabase,
                               SharedPreferencesUtil sharedPreferencesUtil,
                               DataEncryptionUtil dataEncryptionUtil
                               ) {
        this.postDao = postRoomDatabase.postDao();
        this.sharedPreferencesUtil = sharedPreferencesUtil;
        this.dataEncryptionUtil = dataEncryptionUtil;
    }

    /**
     * Gets the post from the local database.
     * The method is executed with an ExecutorService defined in PostRoomDatabase class
     * because the database access cannot been executed in the main thread.
     */
    @Override
    public void getPost() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            //TODO Fix this instruction
            PostApiResponse postApiResponse = new PostApiResponse();
            postApiResponse.setPostList(postDao.getAll());
            postCallback.onSuccessFromLocal(postApiResponse);
        });
    }

    /**
     * Saves the post in the local database.
     * The method is executed with an ExecutorService defined in PostRoomDatabase class
     * because the database access cannot been executed in the main thread.
     * @param postApiResponse the list of post to be written in the local database.
     */
    @Override
    public void insertPost(PostApiResponse postApiResponse) {
        // tramite execute faccio chiamata in un thread separato
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            // Reads the post from the database
            List<Post> allPost = postDao.getAll();
            List<Post> postList = postApiResponse.getPostList();

            Log.d(TAG, "!!!POST!!!" + postApiResponse);

            if (postList != null) {

                // Checks if the post just downloaded has already been downloaded earlier
                // in order to preserve the post status (marked as favorite or not)
                for (Post post : allPost) {
                    // This check works because News and NewsSource classes have their own
                    // implementation of equals(Object) and hashCode() methods
                    if (postList.contains(post)) {
                        // The primary key and the favorite status is contained only in the News objects
                        // retrieved from the database, and not in the News objects downloaded from the
                        // Web Service. If the same post was already downloaded earlier, the following
                        // line of code replaces the the News object in newsList with the corresponding
                        // News object saved in the database, so that it has the primary key and the
                        // favorite status.
                        postList.set(postList.indexOf(post), post);
                    }
                }

                // Writes the post in the database and gets the associated primary keys
                List<Long> insertedPostIds = postDao.insertPostList(postList);
                for (int i = 0; i < postList.size(); i++) {
                    // Adds the primary key to the corresponding object News just downloaded so that
                    // if the user marks the post as favorite (and vice-versa), we can use its id
                    // to know which post in the database must be marked as favorite/not favorite
                    postList.get(i).setId(insertedPostIds.get(i));
                }

                // salvo che le notizie sono appena state scaricate andando a vedere che ore sono ed il giorno
                sharedPreferencesUtil.writeStringData(SHARED_PREFERENCES_FILE_NAME,
                        LAST_UPDATE, String.valueOf(System.currentTimeMillis()));

                // onSuccessFromLocal() fa si che si attivi il rispettivo metodo (onSuccessFromLocal)
                // nel NewsRepository...Data ed ora sono pronto per notificare, attraverso il livedata,
                // i fragment che stanno osservando le evoluzioni (i cambiamenti) sul dato
                postCallback.onSuccessFromLocal(postApiResponse);
            }
        });
    }

    /**
     * Saves the post in the local database.
     * The method is executed with an ExecutorService defined in PostRoomDatabase class
     * because the database access cannot been executed in the main thread.
     * @param postList the list of post to be written in the local database.
     */
    @Override
    public void insertPost(List<Post> postList) {
        Log.d(TAG, "AAAAAAAAAAAAAAAAAAAAA" + postList);
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            if (postList != null) {
//                Log.d(TAG, "DENTRO IF");
                // Reads the post from the database
                List<Post> allPost = postDao.getAll();

//                Log.d(TAG, "DENTRO IF" + allPost);

                // Checks if the post just downloaded has already been downloaded earlier
                // in order to preserve the post status (marked as favorite or not)
                for (Post post : allPost) {
//                    Log.d(TAG, "DENTRO FOR" + post);

                    // This check works because News and NewsSource classes have their own
                    // implementation of equals(Object) and hashCode() methods
                    if (postList.contains(post)) {
//                        Log.d(TAG, "POST: " + post);
//                        Log.d(TAG, "POSTLIST: " + postList.indexOf(post));

                        // The primary key and the favorite status is contained only in the News objects
                        // retrieved from the database, and not in the News objects downloaded from the
                        // Web Service. If the same post was already downloaded earlier, the following
                        // line of code replaces the the News object in newsList with the corresponding
                        // News object saved in the database, so that it has the primary key and the
                        // favorite status.
                        post.setSynchronized(true);
                        postList.set(postList.indexOf(post), post);
                    }
                }

                // Writes the post in the database and gets the associated primary keys
                List<Long> insertedPostIds = postDao.insertPostList(postList);
                for (int i = 0; i < postList.size(); i++) {
                    // Adds the primary key to the corresponding object News just downloaded so that
                    // if the user marks the post as favorite (and vice-versa), we can use its id
                    // to know which post in the database must be marked as favorite/not favorite
                    postList.get(i).setId(insertedPostIds.get(i));
                }

                PostApiResponse postApiResponse = new PostApiResponse();
                postApiResponse.setPostList(postList);
                postCallback.onSuccessFromLocal(postApiResponse);
                postCallback.onSuccessSynchronization();
            }
        });
    }

    @Override
    public void deleteAll() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            int postCounter = postDao.getAll().size();
            int postDeletedPost = postDao.deleteAll();

            // It means that everything has been deleted
            if (postCounter == postDeletedPost) {
                sharedPreferencesUtil.deleteAll(SHARED_PREFERENCES_FILE_NAME);
                dataEncryptionUtil.deleteAll(ENCRYPTED_SHARED_PREFERENCES_FILE_NAME, ENCRYPTED_DATA_FILE_NAME);
                postCallback.onSuccessDeletion();
            }
        });
    }
}
