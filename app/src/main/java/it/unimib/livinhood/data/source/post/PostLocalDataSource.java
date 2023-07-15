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
import it.unimib.livinhood.data.database.PostUserRoomDatabase;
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

    @Override
    public void getFavoritePost() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            List<Post> favoritePost = postDao.getFavoritePost();
            postCallback.onPostFavoriteStatusChanged(favoritePost);
        });
    }

    @Override
    public void updatePost(Post post) {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            if (post != null) {
                int rowUpdatedCounter = postDao.updateSingleFavoritePost(post);
                // It means that the update succeeded because only one row had to be updated
                if (rowUpdatedCounter == 1) {
                    Post updatedPost = postDao.getPost(post.getId());
                    postCallback.onPostFavoriteStatusChanged(updatedPost, postDao.getFavoritePost());
                } else {
                    postCallback.onFailureFromLocal(new Exception(UNEXPECTED_ERROR));
                }
            } else {
                // When the user deleted all favorite news from remote
                //TODO Check if it works fine and there are not drawbacks
                List<Post> allPost = postDao.getAll();
                for (Post n : allPost) {
                    n.setSynchronized(false);
                    postDao.updateSingleFavoritePost(n);
                }
            }
        });
    }

    @Override
    public void deleteFavoritePost() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            List<Post> favoritePost = postDao.getFavoritePost();
            for (Post post : favoritePost) {
                post.setFavorite(false);
            }
            int updatedRowsNumber = postDao.updateListFavoritePost(favoritePost);

            // It means that the update succeeded because the number of updated rows is
            // equal to the number of the original favorite news
            if (updatedRowsNumber == favoritePost.size()) {
                postCallback.onDeleteFavoritePostSuccess(favoritePost);
            } else {
                postCallback.onFailureFromLocal(new Exception(UNEXPECTED_ERROR));
            }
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
            // Reads the news from the database
            List<Post> allPost = postDao.getAll();
            List<Post> postList = postApiResponse.getPostList();

            Log.d(TAG, "!!!POST!!!" + postApiResponse);

            if (postList != null) {

                // Checks if the news just downloaded has already been downloaded earlier
                // in order to preserve the news status (marked as favorite or not)
                for (Post post : allPost) {
                    // This check works because News and NewsSource classes have their own
                    // implementation of equals(Object) and hashCode() methods
                    if (postList.contains(post)) {
                        // The primary key and the favorite status is contained only in the News objects
                        // retrieved from the database, and not in the News objects downloaded from the
                        // Web Service. If the same news was already downloaded earlier, the following
                        // line of code replaces the the News object in newsList with the corresponding
                        // News object saved in the database, so that it has the primary key and the
                        // favorite status.
                        postList.set(postList.indexOf(post), post);
                    }
                }

                // Writes the news in the database and gets the associated primary keys
                List<Long> insertedPostIds = postDao.insertPostList(postList);
                for (int i = 0; i < postList.size(); i++) {
                    // Adds the primary key to the corresponding object News just downloaded so that
                    // if the user marks the news as favorite (and vice-versa), we can use its id
                    // to know which news in the database must be marked as favorite/not favorite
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
        PostUserRoomDatabase.databaseWriteExecutor.execute(() -> {
            if (postList != null) {

                // Reads the news from the database
                List<Post> allPost = postDao.getAll();

                // Checks if the news just downloaded has already been downloaded earlier
                // in order to preserve the news status (marked as favorite or not)
                for (Post post : allPost) {
                    // This check works because News and NewsSource classes have their own
                    // implementation of equals(Object) and hashCode() methods
                    if (postList.contains(post)) {
                        // The primary key and the favorite status is contained only in the News objects
                        // retrieved from the database, and not in the News objects downloaded from the
                        // Web Service. If the same news was already downloaded earlier, the following
                        // line of code replaces the the News object in newsList with the corresponding
                        // News object saved in the database, so that it has the primary key and the
                        // favorite status.
                        post.setSynchronized(true);
                        postList.set(postList.indexOf(post), post);
                    }
                }

                // Writes the news in the database and gets the associated primary keys
                List<Long> insertedPostIds = postDao.insertPostList(postList);
                for (int i = 0; i < postList.size(); i++) {
                    // Adds the primary key to the corresponding object News just downloaded so that
                    // if the user marks the news as favorite (and vice-versa), we can use its id
                    // to know which news in the database must be marked as favorite/not favorite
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
