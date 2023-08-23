package it.unimib.livinhood.model.report;

import android.os.Parcel;

import java.util.List;

/**
 * Class to represent the API response.
 *
 */
// classe che estende ReportResponse aggiungendo i parametri ricevuti nel caso di chiamata ad API
public class ReportApiResponse extends ReportResponse {
    private String status;
    private int totalResults;

    public ReportApiResponse() {
        super();
    }

    public ReportApiResponse(String status, int totalResults, List<Report> documents) {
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
        return "ReportApiResponse{" +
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

    protected ReportApiResponse(Parcel in) {
        super(in);
        this.status = in.readString();
        this.totalResults = in.readInt();
    }

    public static final Creator<ReportApiResponse> CREATOR = new Creator<ReportApiResponse>() {
        @Override
        public ReportApiResponse createFromParcel(Parcel source) {
            return new ReportApiResponse(source);
        }

        @Override
        public ReportApiResponse[] newArray(int size) {
            return new ReportApiResponse[size];
        }
    };
}
