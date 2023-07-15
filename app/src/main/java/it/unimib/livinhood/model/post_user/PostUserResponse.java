package it.unimib.livinhood.model.post_user;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.google.gson.annotations.SerializedName;

import java.util.List;

import it.unimib.livinhood.model.Post;

// classe con lista di post
public class PostUserResponse implements Parcelable {
    private static final String TAG = PostUserResponse.class.getSimpleName();

    private boolean isLoading;

    @SerializedName("documents")
    private List<PostUser> postList;

    public PostUserResponse() {}

    public PostUserResponse(List<PostUser> postList) {
        this.postList = postList;

        Log.d(TAG, "!!!!!!!!!!!! " + postList);
    }

    public List<PostUser> getPostList() {
        return postList;
    }

    public void setPostList(List<PostUser> postList) {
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
        this.postList = source.createTypedArrayList(PostUser.CREATOR);
    }

    protected PostUserResponse(Parcel in) {
        this.isLoading = in.readByte() != 0;
        this.postList = in.createTypedArrayList(PostUser.CREATOR);
    }

    public static final Creator<PostUserResponse> CREATOR = new Creator<PostUserResponse>() {
        @Override
        public PostUserResponse createFromParcel(Parcel source) {
            return new PostUserResponse(source);
        }

        @Override
        public PostUserResponse[] newArray(int size) {
            return new PostUserResponse[size];
        }
    };
}
