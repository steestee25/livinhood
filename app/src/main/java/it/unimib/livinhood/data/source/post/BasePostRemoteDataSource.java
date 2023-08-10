package it.unimib.livinhood.data.source.post;

/**
 * Base class to get news from a remote source.
 */
public abstract class BasePostRemoteDataSource {
    protected PostCallback postCallback;

    public void setPostCallback(PostCallback postCallback) {
        this.postCallback = postCallback;
    }

    public abstract void getPost(String country, int page, String lat, String lon);

    public void getAllPost() {
    }
}
