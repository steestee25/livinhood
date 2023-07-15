package it.unimib.livinhood.model.post;

import android.os.Parcel;

import java.util.List;

import it.unimib.livinhood.model.Post;

/**
 * Class to represent the API response of NewsAPI.org (https://newsapi.org)
 * associated with the endpoint "Top headlines" - /v2/top-headlines.
 */
// classe che estende PostResponse aggiungendo i parametri ricevuti nel caso di chiamata ad API
public class PostApiResponse extends PostResponse {
    private String status;
    private int totalResults;

    public PostApiResponse() {
        super();
    }

    public PostApiResponse(String status, int totalResults, List<Post> documents) {
        super(documents);
        /*this.status = status;
        this.totalResults = totalResults;*/
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTotalResults() {
        return totalResults;
    }

    public void setTotalResults(int totalResults) {
        this.totalResults = totalResults;
    }

    @Override
    public String toString() {
        return "PostApiResponse{" +
                "status='" + status + '\'' +
                ", totalResults=" + totalResults +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(this.status);
        dest.writeInt(this.totalResults);
    }

    public void readFromParcel(Parcel source) {
        super.readFromParcel(source);
        this.status = source.readString();
        this.totalResults = source.readInt();
    }

    protected PostApiResponse(Parcel in) {
        super(in);
        this.status = in.readString();
        this.totalResults = in.readInt();
    }

    public static final Creator<PostApiResponse> CREATOR = new Creator<PostApiResponse>() {
        @Override
        public PostApiResponse createFromParcel(Parcel source) {
            return new PostApiResponse(source);
        }

        @Override
        public PostApiResponse[] newArray(int size) {
            return new PostApiResponse[size];
        }
    };
}
