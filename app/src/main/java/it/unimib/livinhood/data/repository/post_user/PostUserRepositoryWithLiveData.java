package it.unimib.livinhood.data.repository.post_user;

import static it.unimib.livinhood.util.Constants.FRESH_TIMEOUT;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import java.util.List;

import it.unimib.livinhood.data.source.post_user.BasePostUserLocalDataSource;
import it.unimib.livinhood.data.source.post_user.BasePostUserRemoteDataSource;
import it.unimib.livinhood.data.source.post_user.PostUserCallback;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.model.post.PostResponse;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.model.post_user.PostUserApiResponse;
import it.unimib.livinhood.model.post_user.PostUserResponse;

/*
siccome PostRepository...Data implementa PostCallback è registrato per ricevere le notifiche quando
i metodi vengono usati
 */

/**
 * Repository class to get the post from local or from a remote source.
 */
// non contiene più la logica concreta per andare a fare il recupero delle informazioni ma questa
// cosa viene delegata alle classi DataSource che riceverà in ingresso come argomento nel costruttore
public class PostUserRepositoryWithLiveData implements IPostUserRepositoryWithLiveData, PostUserCallback {

    private static final String TAG = PostUserRepositoryWithLiveData.class.getSimpleName();

    private final MutableLiveData<Result> allPostUserMutableLiveData;
    private final MutableLiveData<Result> postUserMutableLiveData;
    private final BasePostUserRemoteDataSource postUserRemoteDataSource;
    private final BasePostUserLocalDataSource postUserLocalDataSource;

    /*
     BasePostRemoteDataSource si occupa della chiamata all'API
     BasePostLocalDataSource si occupa di andare a scrivere sul db in locale
     BaseFavoritePostDataSource si occupa dell'interazione con Firebase Realtime Database
    */

    public PostUserRepositoryWithLiveData(BasePostUserRemoteDataSource postRemoteDataSource,
                                          BasePostUserLocalDataSource postLocalDataSource) {

        allPostUserMutableLiveData = new MutableLiveData<>();
        postUserMutableLiveData = new MutableLiveData<>();
        this.postUserRemoteDataSource = postRemoteDataSource;
        this.postUserLocalDataSource = postLocalDataSource;
        // le DataSource settano la callback con il repository che mi ritrovo

        // TODO sistemare
        this.postUserRemoteDataSource.setPostCallback(this);
        this.postUserLocalDataSource.setPostCallback(this);
    }

    @Override
    public MutableLiveData<Result> fetchPostUser(String user, int page, long lastUpdate) {
        long currentTime = System.currentTimeMillis();

        // It gets the post from the Web Service if the last download
        // of the post has been performed more than FRESH_TIMEOUT value ago
        if (currentTime - lastUpdate > FRESH_TIMEOUT) {
            // TODO passare userid
            postUserRemoteDataSource.getPostUser("1XJ3GaJKMyaKTmQacVqMQ9YgkLv2");
        } else {
            postUserLocalDataSource.getPost();
        }
        return allPostUserMutableLiveData;
    }

    public void fetchPostUser(String user, int page) {
        // TODO passare userid
//        postRemoteDataSource.getPostUser(country, page);
    }

    @Override
    public MutableLiveData<Result> getUserPost(boolean firstLoading, String user) {
        return null;
    }

    @Override
    public void updatePostUser(PostUser post) {
        postUserLocalDataSource.updatePost(post);
        if (post.isFavorite()) {
//            backupDataSource.addFavoritePost(post);
        } else {
//            backupDataSource.deleteFavoritePost(post);
        }
    }

    @Override
    public void deleteFavoritePostUser() {
        postUserLocalDataSource.deleteFavoritePost();
    }

    @Override
    public void onSuccessFromRemote(PostUserApiResponse postUserApiResponse, long lastUpdate) {
        postUserLocalDataSource.insertPost(postUserApiResponse);
    }

    @Override
    public void onSuccessFromRemote(List<PostUser> postList) {
//        postLocalDataSource.insertPost(postApiResponse);
        postUserLocalDataSource.insertPost(postList);
    }

    @Override
    public void onSuccessFromRemoteUserPost(List<PostUser> postList) {
//        userPostDataSource.insertPost(postList);
    }

    @Override
    public void onFailureFromRemote(Exception exception) {
        Result.Error result = new Result.Error(exception.getMessage());
        allPostUserMutableLiveData.postValue(result);
    }

    @Override
    public void onSuccessFromLocal(PostUserApiResponse postUserApiResponse) {
        if (allPostUserMutableLiveData.getValue() != null && allPostUserMutableLiveData.getValue().isSuccess()) {
            List<PostUser> postList = ((Result.PostUserResponseSuccess) allPostUserMutableLiveData.getValue()).getData().getPostList();
            postList.addAll(postUserApiResponse.getPostList());
            postUserApiResponse.setPostList(postList);
            Result.PostUserResponseSuccess result = new Result.PostUserResponseSuccess(postUserApiResponse);
            // posto risultato ed observer viene notificato
            // uso postvalue() per notificare i LiveData
            allPostUserMutableLiveData.postValue(result);
        } else {
            Result.PostUserResponseSuccess result = new Result.PostUserResponseSuccess(postUserApiResponse);
            allPostUserMutableLiveData.postValue(result);
        }
    }

    @Override
    public void onFailureFromLocal(Exception exception) {
        Result.Error resultError = new Result.Error(exception.getMessage());
        allPostUserMutableLiveData.postValue(resultError);
        postUserMutableLiveData.postValue(resultError);
    }

    @Override
    public void onPostFavoriteStatusChanged(PostUser post, List<PostUser> favoritePost) {

    }

    @Override
    public void onPostFavoriteStatusChanged(List<PostUser> post) {

    }

    @Override
    public void onDeleteFavoritePostSuccess(List<PostUser> favoritePost) {

    }


    @Override
    public void onSuccessFromCloudReading(List<PostUser> postList) {
        // Favorite post got from Realtime Database the first time
        if (postList != null) {
            for (PostUser post : postList) {
                post.setSynchronized(true);
            }
            postUserLocalDataSource.insertPost(postList);
            postUserMutableLiveData.postValue(new Result.PostUserResponseSuccess(new PostUserResponse(postList)));
        }
    }

    @Override
    public void onSuccessFromCloudWriting(PostUser post) {
        if (post != null && !post.isFavorite()) {
            post.setSynchronized(false);
        }
        postUserLocalDataSource.updatePost(post);
//        backupDataSource.getFavoritePost();
    }

    @Override
    public void onSuccessSynchronization() {
        Log.d(TAG, "Post synchronized from remote");
    }

    @Override
    public void onSuccessDeletion() {

    }

    @Override
    public void onFailureFromCloud(Exception exception) {
    }
}
