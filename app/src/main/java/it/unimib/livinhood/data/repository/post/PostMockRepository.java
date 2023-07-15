package it.unimib.livinhood.data.repository.post;

import static it.unimib.livinhood.util.Constants.POST_API_TEST_JSON_FILE;

import android.app.Application;

import org.json.JSONException;

import java.io.IOException;
import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.data.database.PostDao;
import it.unimib.livinhood.data.database.PostRoomDatabase;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.util.JSONPostParserUtil;
import it.unimib.livinhood.util.ServiceLocator;

/**
 * Mock Repository that gets the post from the local JSON file postapi-test.json,
 * that is saved in "assets" folder.
 */
public class PostMockRepository implements IPostRepository {

    private final Application application;
    private final PostResponseCallback postResponseCallback;
    private final PostDao postDao;
    private final JSONPostParserUtil.JsonParserType jsonParserType;

    public PostMockRepository(Application application, PostResponseCallback postResponseCallback,
                              JSONPostParserUtil.JsonParserType jsonParserType) {
        this.application = application;
        this.postResponseCallback = postResponseCallback;
        PostRoomDatabase postRoomDatabase = ServiceLocator.getInstance().getPostDao(application);
        this.postDao = postRoomDatabase.postDao();
        this.jsonParserType = jsonParserType;
    }

    @Override
    public void fetchPost(String country, int page, long lastUpdate) {

        PostApiResponse postApiResponse = null;
        JSONPostParserUtil jsonParserUtil = new JSONPostParserUtil(application);

        switch (jsonParserType) {
            case JSON_READER:
                try {
                    postApiResponse = jsonParserUtil.parseJSONFileWithJsonReader(POST_API_TEST_JSON_FILE);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case JSON_OBJECT_ARRAY:
                try {
                    postApiResponse = jsonParserUtil.parseJSONFileWithJSONObjectArray(POST_API_TEST_JSON_FILE);
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
                break;
            case GSON:
                try {
                    postApiResponse = jsonParserUtil.parseJSONFileWithGSon(POST_API_TEST_JSON_FILE);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case JSON_ERROR:
                postResponseCallback.onFailure(application.getString(R.string.error_retrieving_post));
                break;
        }

        if (postApiResponse != null) {
            saveDataInDatabase(postApiResponse.getPostList());
        } else {
            postResponseCallback.onFailure(application.getString(R.string.error_retrieving_post));
        }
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
            postResponseCallback.onPostFavoriteStatusChanged(post);
        });
    }

    /**
     * Gets the list of favorite post from the local database.
     */
    @Override
    public void getFavoritePost() {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            postResponseCallback.onSuccess(postDao.getFavoritePost(), System.currentTimeMillis());
        });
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
            postResponseCallback.onSuccess(postDao.getFavoritePost(), System.currentTimeMillis());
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

            postResponseCallback.onSuccess(postList, System.currentTimeMillis());
        });
    }

    /**
     * Gets the post from the local database.
     * The method is executed with an ExecutorService defined in PostRoomDatabase class
     * because the database access cannot been executed in the main thread.
     */
    private void readDataFromDatabase(long lastUpdate) {
        PostRoomDatabase.databaseWriteExecutor.execute(() -> {
            postResponseCallback.onSuccess(postDao.getAll(), lastUpdate);
        });
    }
}
