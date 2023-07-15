package it.unimib.livinhood.data.source.post_user;

import java.util.List;

import it.unimib.livinhood.data.source.post.PostCallback;
import it.unimib.livinhood.model.Post;

/**
 * Base class to get the user favorite news from a remote source.
 */
public abstract class BasePostUserRemoteDataSource {

    protected PostUserCallback postUserCallback;

    public void setPostCallback(PostUserCallback postUserCallback) {
        this.postUserCallback = postUserCallback;
    }

    public abstract void getPostUser(String user);

    public abstract void synchronizeUserPost(List<Post> notSynchronizedPostList);
    /*public abstract void deleteFavoritePost(Post news);
    public abstract void deleteAllFavoritePost();*/
}
