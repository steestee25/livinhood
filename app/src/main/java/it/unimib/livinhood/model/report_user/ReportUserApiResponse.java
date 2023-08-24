package it.unimib.livinhood.model.report_user;

import android.os.Parcel;

import java.util.List;


/**
 * Class to represent the API response.
 *
 */
// classe che estende ReportUserResponse aggiungendo i parametri ricevuti nel caso di chiamata ad API
public class ReportUserApiResponse extends ReportUserResponse {
    private String status;
    private int totalResults;

    public ReportUserApiResponse() {
        super();
    }

    public ReportUserApiResponse(String status, int totalResults, List<ReportUser> documents) {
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
        return "ReportUserApiResponse{" +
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

    protected ReportUserApiResponse(Parcel in) {
        super(in);
        this.status = in.readString();
        this.totalResults = in.readInt();
    }

    public static final Creator<ReportUserApiResponse> CREATOR = new Creator<ReportUserApiResponse>() {
        @Override
        public ReportUserApiResponse createFromParcel(Parcel source) {
            return new ReportUserApiResponse(source);
        }

        @Override
        public ReportUserApiResponse[] newArray(int size) {
            return new ReportUserApiResponse[size];
        }
    };
}
