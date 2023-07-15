package it.unimib.livinhood.data.source.post;

import java.util.List;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post.PostApiResponse;

/**
 * Base class to get news from a local source.
 */
public abstract class BasePostLocalDataSource {

    protected PostCallback postCallback;

    public void setPostCallback(PostCallback postCallback) {
        this.postCallback = postCallback;
    }

    // operazioni da effettuare in locale
    public abstract void getPost();
    public abstract void getFavoritePost();
    public abstract void updatePost(Post post);
    public abstract void deleteFavoritePost();
    public abstract void insertPost(PostApiResponse postApiResponse);
    public abstract void insertPost(List<Post> postList);
    public abstract void deleteAll();
}
