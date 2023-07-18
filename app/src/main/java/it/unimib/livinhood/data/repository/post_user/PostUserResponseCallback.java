package it.unimib.livinhood.data.repository.post_user;

import java.util.List;

import it.unimib.livinhood.model.Post;

/**
 * Interface to send data from Repositories (that implement
 * IPostRepository interface) to Activity/Fragment.
 */
public interface PostUserResponseCallback {
    void onSuccess(List<Post> newsList, long lastUpdate);
    void onFailure(String errorMessage);
    void onPostFavoriteStatusChanged(Post post);
}
