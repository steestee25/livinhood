package it.unimib.livinhood.data.source.post_user;

import java.util.List;

import it.unimib.livinhood.data.source.post.PostCallback;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post.PostApiResponse;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.model.post_user.PostUserApiResponse;

/**
 * Base class to get news from a local source.
 */
public abstract class BasePostUserLocalDataSource {
    protected PostUserCallback postUserCallback;

    public void setPostCallback(PostUserCallback postUserCallback) {
        this.postUserCallback = postUserCallback;
    }

    // operazioni da effettuare in locale
    public abstract void getPost();
    public abstract void getFavoritePost();
    public abstract void updatePost(PostUser post);
    public abstract void deleteFavoritePost();
    public abstract void insertPost(PostUserApiResponse postUserApiResponse);
    public abstract void insertPost(List<PostUser> postList);
    public abstract void deleteAll();
}
