package it.unimib.livinhood.data.repository.post;

import static it.unimib.livinhood.util.Constants.FRESH_TIMEOUT;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

import it.unimib.livinhood.data.source.post.BaseDiscoverPostRemoteDataSource;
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
    private final MutableLiveData<Result> discoverPostMutableLiveData;
    private final MutableLiveData<Result> allPostMutableLiveDataForMap;
    private final MutableLiveData<Result> postMutableLiveDataUseLocation;
    private final BasePostRemoteDataSource postRemoteDataSource;
    private final BasePostLocalDataSource postLocalDataSource;
    private final BaseDiscoverPostRemoteDataSource discoverPostRemoteDataSource;

    /*
     BasePostRemoteDataSource si occupa della chiamata all'API
     BasePostLocalDataSource si occupa di andare a scrivere sul db in locale
     BaseFavoritePostDataSource si occupa dell'interazione con Firebase Realtime Database
    */

    public PostRepositoryWithLiveData(BasePostRemoteDataSource postRemoteDataSource,
                                      BasePostLocalDataSource postLocalDataSource,
                                      BaseDiscoverPostRemoteDataSource discoverPostRemoteDataSource
    ) {

        allPostMutableLiveData = new MutableLiveData<>();
        discoverPostMutableLiveData = new MutableLiveData<>();
        allPostMutableLiveDataForMap = new MutableLiveData<>();
        postMutableLiveDataUseLocation = new MutableLiveData<>();

        this.postRemoteDataSource = postRemoteDataSource;
        this.postLocalDataSource = postLocalDataSource;
        this.discoverPostRemoteDataSource = discoverPostRemoteDataSource;

        // le DataSource settano la callback con il repository che mi ritrovo
        this.postRemoteDataSource.setPostCallback(this);
        this.postLocalDataSource.setPostCallback(this);
        this.discoverPostRemoteDataSource.setPostCallback(this);

    }

    @Override
    public MutableLiveData<Result> fetchPost(String topic, int page, long lastUpdate, String lat, String lon) {
        long currentTime = System.currentTimeMillis();

        // It gets the post from the Web Service if the last download
        // of the post has been performed more than FRESH_TIMEOUT value ago
        if (currentTime - lastUpdate > FRESH_TIMEOUT) {
            postRemoteDataSource.getPost(topic, page, lat, lon);
//            postRemoteDataSource.getPostAccount("1XJ3GaJKMyaKTmQacVqMQ9YgkLv2");
        } else {
            postLocalDataSource.getPost();
        }
        return allPostMutableLiveData;
    }

    public void fetchPost(String topic, int page, String lat, String lon) {
        postRemoteDataSource.getPost(topic, page, lat, lon);
    }


    @Override
    public MutableLiveData<Result> getDiscoverPost(String latitude, String longitude) {
        discoverPostRemoteDataSource.getDiscoverPost(latitude, longitude);
        return discoverPostMutableLiveData;
    }

    @Override
    public MutableLiveData<Result> getAllPost() {
        postRemoteDataSource.getAllPost();
        return allPostMutableLiveDataForMap;
    }

    @Override
    public MutableLiveData<Result> fetchPostUseLocation(Double lat, Double lon) {
        postRemoteDataSource.getPostUseLocation(lat, lon);
        return postMutableLiveDataUseLocation;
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
    public void onSuccessFromRemoteDiscoverPost(PostApiResponse postApiResponse, long lastUpdate) {

    }

    @Override
    public void onSuccessFromRemoteDiscoverPost(List<Post> postList) {
        if (postList != null) {
            discoverPostMutableLiveData.postValue(new Result.PostResponseSuccess(new PostResponse(postList)));
        }
    }

    @Override
    public void onFailureFromRemoteDiscoverPost(Exception exception) {
        Result.Error result = new Result.Error(exception.getMessage());
        discoverPostMutableLiveData.postValue(result);
    }

    @Override
    public void onSuccessFromRemoteAllPost(List<Post> postList) {
        if (postList != null) {
            allPostMutableLiveDataForMap.postValue(new Result.PostResponseSuccess(new PostResponse(postList)));
        }
    }

    @Override
    public void onFailureFromRemoteAllPost(Exception exception) {
        Result.Error result = new Result.Error(exception.getMessage());
        allPostMutableLiveDataForMap.postValue(result);
    }

    @Override
    public void onSuccessFromRemoteUseLocation(List<Post> postList) {
        if (postList != null) {
            postMutableLiveDataUseLocation.postValue(new Result.PostResponseSuccess(new PostResponse(postList)));
        }
    }

    @Override
    public void onFailureFromRemote(Exception exception) {
        Result.Error result = new Result.Error(exception.getMessage());
        allPostMutableLiveData.postValue(result);
    }

    @Override
    public void onSuccessFromLocal(PostApiResponse postApiResponse) {
        if (allPostMutableLiveData.getValue() != null && allPostMutableLiveData.getValue().isSuccess()) {
//            List<Post> postList = ((Result.PostResponseSuccess) allPostMutableLiveData.getValue()).getData().getPostList();
            List<Post> postList = new ArrayList<>();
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
    }

    @Override
    public void onSuccessFromCloudReading(List<Post> postList) {
        // Favorite post got from Realtime Database the first time
        if (postList != null) {
            for (Post post : postList) {
                post.setSynchronized(true);
            }
            postLocalDataSource.insertPost(postList);
        }
    }

    @Override
    public void onSuccessFromCloudWriting(Post post) {
        if (post != null && !post.isFavorite()) {
            post.setSynchronized(false);
        }
//        postLocalDataSource.updatePost(post);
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
