package it.unimib.livinhood.model.report_user;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.google.gson.annotations.SerializedName;

import java.util.List;


// classe con lista di post
public class ReportUserResponse implements Parcelable {
    private static final String TAG = ReportUserResponse.class.getSimpleName();

    private boolean isLoading;

    @SerializedName("documents")
    private List<ReportUser> reportUserList;

    public ReportUserResponse() {}

    public ReportUserResponse(List<ReportUser> reportUserList) {
        this.reportUserList = reportUserList;

        Log.d(TAG, "!!!!!!!!!!!! " + reportUserList);
    }

    public List<ReportUser> getReportUserList() {
        return reportUserList;
    }

    public void setReportUserList(List<ReportUser> reportUserList) {
        this.reportUserList = reportUserList;
    }

    public boolean isLoading() {
        return isLoading;
    }

    public void setLoading(boolean loading) {
        isLoading = loading;
    }

    @Override
    public String toString() {
        return "ReportUserResponse{" +
                "reportUserList=" + reportUserList +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte(this.isLoading ? (byte) 1 : (byte) 0);
        dest.writeTypedList(this.reportUserList);
    }

    public void readFromParcel(Parcel source) {
        this.isLoading = source.readByte() != 0;
        this.reportUserList = source.createTypedArrayList(ReportUser.CREATOR);
    }

    protected ReportUserResponse(Parcel in) {
        this.isLoading = in.readByte() != 0;
        this.reportUserList = in.createTypedArrayList(ReportUser.CREATOR);
    }

    public static final Creator<ReportUserResponse> CREATOR = new Creator<ReportUserResponse>() {
        @Override
        public ReportUserResponse createFromParcel(Parcel source) {
            return new ReportUserResponse(source);
        }

        @Override
        public ReportUserResponse[] newArray(int size) {
            return new ReportUserResponse[size];
        }
    };
}
