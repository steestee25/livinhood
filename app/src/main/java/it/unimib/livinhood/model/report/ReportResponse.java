package it.unimib.livinhood.model.report;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.google.gson.annotations.SerializedName;

import java.util.List;

// classe con lista di post
public class ReportResponse implements Parcelable {
    private static final String TAG = ReportResponse.class.getSimpleName();

    private boolean isLoading;

    @SerializedName("documents")
    private List<Report> postList;

    public ReportResponse() {}

    public ReportResponse(List<Report> postList) {
        this.postList = postList;

        Log.d(TAG, "!!!!!!!!!!!! " + postList);
    }

    public List<Report> getReportList() {
        return postList;
    }

    public void setReportList(List<Report> postList) {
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
        return "ReportResponse{" +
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
        this.postList = source.createTypedArrayList(Report.CREATOR);
    }

    protected ReportResponse(Parcel in) {
        this.isLoading = in.readByte() != 0;
        this.postList = in.createTypedArrayList(Report.CREATOR);
    }

    public static final Creator<ReportResponse> CREATOR = new Creator<ReportResponse>() {
        @Override
        public ReportResponse createFromParcel(Parcel source) {
            return new ReportResponse(source);
        }

        @Override
        public ReportResponse[] newArray(int size) {
            return new ReportResponse[size];
        }
    };
}
