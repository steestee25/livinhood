package it.unimib.livinhood.data.source.post;

import java.util.List;

import it.unimib.livinhood.model.Post;

/**
 * Base class to get the user favorite news from a remote source.
 */
public abstract class BaseFavoritePostDataSource {

    protected PostCallback postCallback;

    public void setPostCallback(PostCallback postCallback) {
        this.postCallback = postCallback;
    }

    public abstract void getFavoritePost();
    public abstract void addFavoritePost(Post news);
    public abstract void synchronizeFavoritePost(List<Post> notSynchronizedPostList);
    public abstract void deleteFavoritePost(Post news);
    public abstract void deleteAllFavoritePost();
}
