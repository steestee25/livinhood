package it.unimib.livinhood.data.repository.post;

import java.util.List;

import it.unimib.livinhood.model.Post;

/**
 * Interface to send data from Repositories (that implement
 * IPostRepository interface) to Activity/Fragment.
 */
public interface PostResponseCallback {
    void onSuccess(List<Post> newsList, long lastUpdate);
    void onFailure(String errorMessage);
    void onPostFavoriteStatusChanged(Post post);
}
