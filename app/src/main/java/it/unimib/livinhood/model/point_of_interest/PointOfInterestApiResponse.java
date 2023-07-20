package it.unimib.livinhood.model.point_of_interest;

import android.os.Parcel;

import java.util.List;

import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.model.post_user.PostUserResponse;


/**
 * Class to represent the API response of NewsAPI.org (https://newsapi.org)
 * associated with the endpoint "Top headlines" - /v2/top-headlines.
 */
// classe che estende PointOfInterestResponse aggiungendo i parametri ricevuti nel caso di chiamata ad API
public class PointOfInterestApiResponse extends PointOfInterestResponse {
    private String status;
    private int totalResults;

    public PointOfInterestApiResponse() {
        super();
    }

    public PointOfInterestApiResponse(String status, int totalResults, List<PointOfInterest> documents) {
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
        return "PointOfInterestApiResponse{" +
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

    protected PointOfInterestApiResponse(Parcel in) {
        super(in);
        this.status = in.readString();
        this.totalResults = in.readInt();
    }

    public static final Creator<PointOfInterestApiResponse> CREATOR = new Creator<PointOfInterestApiResponse>() {
        @Override
        public PointOfInterestApiResponse createFromParcel(Parcel source) {
            return new PointOfInterestApiResponse(source);
        }

        @Override
        public PointOfInterestApiResponse[] newArray(int size) {
            return new PointOfInterestApiResponse[size];
        }
    };
}
