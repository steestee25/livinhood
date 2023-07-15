package it.unimib.livinhood.data.source.post;

import java.util.List;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post.PostApiResponse;

/**
 * Interface to send data from DataSource to Repositories
 * that implement INewsRepositoryWithLiveData interface.
 */
public interface PostCallback {
    void onSuccessFromRemote(PostApiResponse postApiResponse, long lastUpdate);
    void onSuccessFromRemote(List<Post> postList);
    void onSuccessFromRemoteUserPost(List<Post> postList);

    void onFailureFromRemote(Exception exception);
    void onSuccessFromLocal(PostApiResponse postApiResponse);
    void onFailureFromLocal(Exception exception);
    void onPostFavoriteStatusChanged(Post post, List<Post> favoritePost);
    void onPostFavoriteStatusChanged(List<Post> post);
    void onDeleteFavoritePostSuccess(List<Post> favoritePost);
    void onSuccessFromCloudReading(List<Post> postList);
    void onSuccessFromCloudWriting(Post post);
    void onFailureFromCloud(Exception exception);
    void onSuccessSynchronization();
    void onSuccessDeletion();
}
