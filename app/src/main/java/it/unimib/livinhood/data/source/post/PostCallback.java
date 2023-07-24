package it.unimib.livinhood.data.source.post;

import java.util.List;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.Result;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.model.post.PostResponse;

/**
 * Interface to send data from DataSource to Repositories
 * that implement INewsRepositoryWithLiveData interface.
 */
public interface PostCallback {
    void onSuccessFromRemote(PostApiResponse postApiResponse, long lastUpdate);

    void onSuccessFromRemote(List<Post> postList);

    void onSuccessFromRemoteDiscoverPost(PostApiResponse postApiResponse, long lastUpdate);

    void onSuccessFromRemoteDiscoverPost(List<Post> postList);

    void onFailureFromRemoteDiscoverPost(Exception exception);

    void onSuccessFromRemoteAllPost(List<Post> postList);

    void onFailureFromRemoteAllPost(Exception exception);

    void onFailureFromRemote(Exception exception);

    void onSuccessFromLocal(PostApiResponse postApiResponse);

    void onFailureFromLocal(Exception exception);

    void onSuccessFromCloudReading(List<Post> postList);

    void onSuccessFromCloudWriting(Post post);

    void onFailureFromCloud(Exception exception);

    void onSuccessSynchronization();

    void onSuccessDeletion();
}
