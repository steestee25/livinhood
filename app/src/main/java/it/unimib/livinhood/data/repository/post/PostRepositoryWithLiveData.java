package it.unimib.livinhood.data.repository.post;

import static it.unimib.livinhood.util.Constants.FRESH_TIMEOUT;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.data.source.post_user.BasePostUserRemoteDataSource;
import it.unimib.livinhood.data.source.post.BasePostLocalDataSource;
import it.unimib.livinhood.data.source.post.BasePostRemoteDataSource;
import it.unimib.livinhood.data.source.post.PostCallback;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.model.Result;

/*
siccome PostRepository...Data implementa PostCallback è registrato per ricevere le notifiche quando
i metodi vengono usati
 */

/**
 * Repository class to get the post from local or from a remote source.
 */
// non contiene più la logica concreta per andare a fare il recupero delle informazioni ma questa
// cosa viene delegata alle classi DataSource che riceverà in ingresso come argomento nel costruttore
public class PostRepositoryWithLiveData implements IPostRepositoryWithLiveData, PostCallback {

    private static final String TAG = PostRepositoryWithLiveData.class.getSimpleName();

    private final MutableLiveData<Result> allPostMutableLiveData;
    private final MutableLiveData<Result> userPostMutableLiveData;
    private final BasePostRemoteDataSource postRemoteDataSource;
    private final BasePostLocalDataSource postLocalDataSource;
    private final BasePostUserRemoteDataSource userPostDataSource;

    /*
     BasePostRemoteDataSource si occupa della chiamata all'API
     BasePostLocalDataSource si occupa di andare a scrivere sul db in locale
     BaseFavoritePostDataSource si occupa dell'interazione con Firebase Realtime Database
    */

    public PostRepositoryWithLiveData(BasePostRemoteDataSource postRemoteDataSource,
                                      BasePostLocalDataSource postLocalDataSource,
                                      BasePostUserRemoteDataSource userPostDataSource) {

        allPostMutableLiveData = new MutableLiveData<>();
        userPostMutableLiveData = new MutableLiveData<>();
        this.postRemoteDataSource = postRemoteDataSource;
        this.postLocalDataSource = postLocalDataSource;
        this.userPostDataSource = userPostDataSource;

        // le DataSource settano la callback con il repository che mi ritrovo
        this.postRemoteDataSource.setPostCallback(this);
        this.postLocalDataSource.setPostCallback(this);
    }

    @Override
    public MutableLiveData<Result> fetchPost(String country, int page, long lastUpdate) {
        long currentTime = System.currentTimeMillis();

        // It gets the post from the Web Service if the last download
        // of the post has been performed more than FRESH_TIMEOUT value ago
        if (currentTime - lastUpdate > FRESH_TIMEOUT) {
            postRemoteDataSource.getPost(country, page);
//            postRemoteDataSource.getPostAccount("1XJ3GaJKMyaKTmQacVqMQ9YgkLv2");
        } else {
            postLocalDataSource.getPost();
        }
        return allPostMutableLiveData;
    }

    public void fetchPost(String country, int page) {
        postRemoteDataSource.getPost(country, page);
    }

    @Override
    public MutableLiveData<Result> getUserPost(boolean isFirstLoading, String user) {
        // The first time the user launches the app, check if she
        // has previously saved favorite post on the cloud
        if (isFirstLoading) {
//            backupDataSource.getFavoritePost();
            userPostDataSource.getPostUser(user);
        } else {
            postLocalDataSource.getFavoritePost();
        }
        return userPostMutableLiveData;
    }

    @Override
    public void updatePost(Post post) {
        postLocalDataSource.updatePost(post);
        if (post.isFavorite()) {
//            backupDataSource.addFavoritePost(post);
        } else {
//            backupDataSource.deleteFavoritePost(post);
        }
    }

    @Override
    public void deleteFavoritePost() {
        postLocalDataSource.deleteFavoritePost();
    }

    @Override
    public void onSuccessFromRemote(PostApiResponse postApiResponse, long lastUpdate) {
        postLocalDataSource.insertPost(postApiResponse);
    }

    @Override
    public void onSuccessFromRemote(List<Post> postList) {
//        postLocalDataSource.insertPost(postApiResponse);
        postLocalDataSource.insertPost(postList);
    }

    @Override
    public void onSuccessFromRemoteUserPost(List<Post> postList) {
//        userPostDataSource.insertPost(postList);
    }

    @Override
    public void onFailureFromRemote(Exception exception) {
        Result.Error result = new Result.Error(exception.getMessage());
        allPostMutableLiveData.postValue(result);
    }

    @Override
    public void onSuccessFromLocal(PostApiResponse postApiResponse) {
        if (allPostMutableLiveData.getValue() != null && allPostMutableLiveData.getValue().isSuccess()) {
            List<Post> postList = ((Result.PostResponseSuccess) allPostMutableLiveData.getValue()).getData().getPostList();
            postList.addAll(postApiResponse.getPostList());
            postApiResponse.setPostList(postList);
            Result.PostResponseSuccess result = new Result.PostResponseSuccess(postApiResponse);
            // posto risultato ed observer viene notificato
            // uso postvalue() per notificare i LiveData
            allPostMutableLiveData.postValue(result);
        } else {
            Result.PostResponseSuccess result = new Result.PostResponseSuccess(postApiResponse);
            allPostMutableLiveData.postValue(result);
        }
    }

    @Override
    public void onFailureFromLocal(Exception exception) {
        Result.Error resultError = new Result.Error(exception.getMessage());
        allPostMutableLiveData.postValue(resultError);
        userPostMutableLiveData.postValue(resultError);
    }

    @Override
    public void onPostFavoriteStatusChanged(Post post, List<Post> favoritePost) {
        Result allPostResult = allPostMutableLiveData.getValue();

        if (allPostResult != null && allPostResult.isSuccess()) {
            List<Post> oldAllPost = ((Result.PostResponseSuccess) allPostResult).getData().getPostList();
            if (oldAllPost.contains(post)) {
                oldAllPost.set(oldAllPost.indexOf(post), post);
                allPostMutableLiveData.postValue(allPostResult);
            }
        }
        userPostMutableLiveData.postValue(new Result.PostResponseSuccess(new PostResponse(favoritePost)));
    }

    @Override
    public void onPostFavoriteStatusChanged(List<Post> postList) {

        List<Post> notSynchronizedPostList = new ArrayList<>();

        for (Post post : postList) {
            if (!post.isSynchronized()) {
                notSynchronizedPostList.add(post);
            }
        }

        if (!notSynchronizedPostList.isEmpty()) {
//            backupDataSource.synchronizeFavoritePost(notSynchronizedPostList);
        }

        userPostMutableLiveData.postValue(new Result.PostResponseSuccess(new PostResponse(postList)));
    }

    @Override
    public void onDeleteFavoritePostSuccess(List<Post> favoritePost) {
        Result allPostResult = allPostMutableLiveData.getValue();

        if (allPostResult != null && allPostResult.isSuccess()) {
            List<Post> oldAllPost = ((Result.PostResponseSuccess) allPostResult).getData().getPostList();
            for (Post post : favoritePost) {
                if (oldAllPost.contains(post)) {
                    oldAllPost.set(oldAllPost.indexOf(post), post);
                }
            }
            allPostMutableLiveData.postValue(allPostResult);
        }

        if (userPostMutableLiveData.getValue() != null &&
                userPostMutableLiveData.getValue().isSuccess()) {
            favoritePost.clear();
            Result.PostResponseSuccess result = new Result.PostResponseSuccess(new PostResponse(favoritePost));
            userPostMutableLiveData.postValue(result);
        }

//        backupDataSource.deleteAllFavoritePost();
    }

    @Override
    public void onSuccessFromCloudReading(List<Post> postList) {
        // Favorite post got from Realtime Database the first time
        if (postList != null) {
            for (Post post : postList) {
                post.setSynchronized(true);
            }
            postLocalDataSource.insertPost(postList);
            userPostMutableLiveData.postValue(new Result.PostResponseSuccess(new PostResponse(postList)));
        }
    }

    @Override
    public void onSuccessFromCloudWriting(Post post) {
        if (post != null && !post.isFavorite()) {
            post.setSynchronized(false);
        }
        postLocalDataSource.updatePost(post);
//        backupDataSource.getFavoritePost();
    }

    @Override
    public void onSuccessSynchronization() {
        Log.d(TAG, "Post synchronized from remote");
    }

    @Override
    public void onFailureFromCloud(Exception exception) {
    }

    @Override
    public void onSuccessDeletion() {

    }
}
