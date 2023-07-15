package it.unimib.livinhood.data.repository.post_user;

import android.app.Application;

import java.util.List;

import it.unimib.livinhood.data.database.PostDao;
import it.unimib.livinhood.data.database.PostRoomDatabase;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.util.ServiceLocator;

/**
 * Repository to get the post using the API
 * provided by PostApi.org (https://postapi.org).
 */
public class PostUserRepository implements IPostUserRepository {

    private static final String TAG = PostUserRepository.class.getSimpleName();

    private final Application application;
    //private final PostApiService postApiService;
    private final PostDao postDao;
    private final PostUserResponseCallback postUserResponseCallback;

    public PostUserRepository(Application application, PostUserResponseCallback postUserResponseCallback) {
        this.application = application;
        //this.postApiService = ServiceLocator.getInstance().getPostApiService();
        PostRoomDatabase postRoomDatabase = ServiceLocator.getInstance().getPostDao(application);
        this.postDao = postRoomDatabase.postDao();
        this.postUserResponseCallback = postUserResponseCallback;
    }

    @Override
    public void fetchPost(String country, int page, long lastUpdate) {

        long currentTime = System.currentTimeMillis();

        // It gets the post from the Web Service if the last download
        // of the post has been performed more than FRESH_TIMEOUT value ago
        /*if (currentTime - lastUpdate > FRESH_TIMEOUT) {
            Call<PostApiResponse> postResponseCall = postApiService.getPost(country,
                    TOP_HEADLINES_PAGE_SIZE_VALUE, page, application.getString(R.string.post_api_key));

            postResponseCall.enqueue(new Callback<PostApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<PostApiResponse> call,
                                       @NonNull Response<PostApiResponse> response) {

                    if (response.body() != null && response.isSuccessful() &&
                            !response.body().getStatus().equals("error")) {
                        List<Post> postList = response.body().getPostList();
                        saveDataInDatabase(postList);
                    } else {
                        postResponseCallback.onFailure(application.getString(R.string.error_retrieving_post));
                    }
                }

                @Override
                public void onFailure(@NonNull Call<PostApiResponse> call, @NonNull Throwable t) {
                    postResponseCallback.onFailure(t.getMessage());
                }
            });
        } else {
            Log.d(TAG, application.getString(R.string.data_read_from_local_database));
            readDataFromDatabase(lastUpdate);
        }*/
    }

    /**
     * Marks the favorite post as not favorite.
     */
    @Override
    public void deleteFavoritePost() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            List<Post> favoritePost = postDao.getFavoritePost();
            for (Post post : favoritePost) {
                post.setFavorite(false);
            }
            postDao.updateListFavoritePost(favoritePost);
            postUserResponseCallback.onSuccess(postDao.getFavoritePost(), System.currentTimeMillis());
        });
    }

    /**
     * Update the post changing the status of "favorite"
     * in the local database.
     * @param post The post to be updated.
     */
    @Override
    public void updatePost(Post post) {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            postDao.updateSingleFavoritePost(post);
            postUserResponseCallback.onPostFavoriteStatusChanged(post);
        });
    }

    /**
     * Gets the list of favorite post from the local database.
     */
    @Override
    public void getFavoritePost() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            postUserResponseCallback.onSuccess(postDao.getFavoritePost(), System.currentTimeMillis());
        });
    }

    /**
     * Saves the post in the local database.
     * The method is executed with an ExecutorService defined in PostRoomDatabase class
     * because the database access cannot been executed in the main thread.
     * @param postList the list of post to be written in the local database.
     */
    private void saveDataInDatabase(List<Post> postList) {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            // Reads the post from the database
            List<Post> allPost = postDao.getAll();

            // Checks if the post just downloaded has already been downloaded earlier
            // in order to preserve the post status (marked as favorite or not)
            for (Post post : allPost) {
                // This check works because Post and PostSource classes have their own
                // implementation of equals(Object) and hashCode() methods
                if (postList.contains(post)) {
                    // The primary key and the favorite status is contained only in the Post objects
                    // retrieved from the database, and not in the Post objects downloaded from the
                    // Web Service. If the same post was already downloaded earlier, the following
                    // line of code replaces the the Post object in postList with the corresponding
                    // Post object saved in the database, so that it has the primary key and the
                    // favorite status.
                    postList.set(postList.indexOf(post), post);
                }
            }

            // Writes the post in the database and gets the associated primary keys
            List<Long> insertedPostIds = postDao.insertPostList(postList);
            for (int i = 0; i < postList.size(); i++) {
                // Adds the primary key to the corresponding object Post just downloaded so that
                // if the user marks the post as favorite (and vice-versa), we can use its id
                // to know which post in the database must be marked as favorite/not favorite
                postList.get(i).setId(insertedPostIds.get(i));
            }

            postUserResponseCallback.onSuccess(postList, System.currentTimeMillis());
        });
    }

    /**
     * Gets the post from the local database.
     * The method is executed with an ExecutorService defined in PostRoomDatabase class
     * because the database access cannot been executed in the main thread.
     */
    private void readDataFromDatabase(long lastUpdate) {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            postUserResponseCallback.onSuccess(postDao.getAll(), lastUpdate);
        });
    }
}
