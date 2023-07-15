package it.unimib.livinhood.model.post;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.google.gson.annotations.SerializedName;

import java.util.List;

import it.unimib.livinhood.model.Post;

// classe con lista di post
public class PostResponse implements Parcelable {
    private static final String TAG = PostResponse.class.getSimpleName();

    private boolean isLoading;

    @SerializedName("documents")
    private List<Post> postList;

    public PostResponse() {}

    public PostResponse(List<Post> postList) {
        this.postList = postList;

        Log.d(TAG, "!!!!!!!!!!!! " + postList);
    }

    public List<Post> getPostList() {
        return postList;
    }

    public void setPostList(List<Post> postList) {
        this.postList = postList;
    }

    public boolean isLoading() {
        return isLoading;
    }

    public void setLoading(boolean loading) {
        isLoading = loading;
    }

    @Override
    public String toString() {
        return "PostResponse{" +
                "postList=" + postList +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte(this.isLoading ? (byte) 1 : (byte) 0);
        dest.writeTypedList(this.postList);
    }

    public void readFromParcel(Parcel source) {
        this.isLoading = source.readByte() != 0;
        this.postList = source.createTypedArrayList(Post.CREATOR);
    }

    protected PostResponse(Parcel in) {
        this.isLoading = in.readByte() != 0;
        this.postList = in.createTypedArrayList(Post.CREATOR);
    }

    public static final Creator<PostResponse> CREATOR = new Creator<PostResponse>() {
        @Override
        public PostResponse createFromParcel(Parcel source) {
            return new PostResponse(source);
        }

        @Override
        public PostResponse[] newArray(int size) {
            return new PostResponse[size];
        }
    };
}
