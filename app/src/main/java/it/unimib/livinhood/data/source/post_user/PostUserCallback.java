package it.unimib.livinhood.data.source.post_user;

import java.util.List;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.model.post_user.PostUserApiResponse;

/**
 * Interface to send data from DataSource to Repositories
 * that implement INewsRepositoryWithLiveData interface.
 */
public interface PostUserCallback {
    void onSuccessFromRemote(PostUserApiResponse postUserApiResponse, long lastUpdate);
    void onSuccessFromRemote(List<PostUser> postList);
    void onSuccessFromRemoteUserPost(List<PostUser> postList);

    void onFailureFromRemote(Exception exception);
    void onSuccessFromLocal(PostUserApiResponse postUserApiResponse);
    void onFailureFromLocal(Exception exception);
    void onPostFavoriteStatusChanged(PostUser post, List<PostUser> favoritePost);
    void onPostFavoriteStatusChanged(List<PostUser> post);
    void onDeleteFavoritePostSuccess(List<PostUser> favoritePost);
    void onSuccessFromCloudReading(List<PostUser> postList);
    void onSuccessFromCloudWriting(PostUser post);
    void onFailureFromCloud(Exception exception);
    void onSuccessSynchronization();
    void onSuccessDeletion();
}
