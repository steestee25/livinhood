package it.unimib.livinhood.data.source.post;

/**
 * Base class to get news from a remote source.
 */
public abstract class BaseDiscoverPostRemoteDataSource {
    protected PostCallback postCallback;

    public void setPostCallback(PostCallback postCallback) {
        this.postCallback = postCallback;
    }

    public abstract void getDiscoverPost(String latitude, String longitude);
}
