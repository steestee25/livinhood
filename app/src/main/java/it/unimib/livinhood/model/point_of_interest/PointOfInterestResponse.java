package it.unimib.livinhood.model.point_of_interest;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.google.gson.annotations.SerializedName;

import java.util.List;


// classe con lista di post
public class PointOfInterestResponse implements Parcelable {
    private static final String TAG = PointOfInterestResponse.class.getSimpleName();

    private boolean isLoading;

    @SerializedName("documents")
    private List<PointOfInterest> pointOfInterestList;

    public PointOfInterestResponse() {}

    public PointOfInterestResponse(List<PointOfInterest> pointOfInterestList) {
        this.pointOfInterestList = PointOfInterestResponse.this.pointOfInterestList;

        Log.d(TAG, "!!!!!!!!!!!! " + PointOfInterestResponse.this.pointOfInterestList);
    }

    public List<PointOfInterest> getPointOfInterestList() {
        return pointOfInterestList;
    }

    public void setPointOfInterestList(List<PointOfInterest> pointOfInterestList) {
        this.pointOfInterestList = pointOfInterestList;
    }

    public boolean isLoading() {
        return isLoading;
    }

    public void setLoading(boolean loading) {
        isLoading = loading;
    }

    @Override
    public String toString() {
        return "PointOfInterestResponse{" +
                "pointOfInterestList=" + pointOfInterestList +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte(this.isLoading ? (byte) 1 : (byte) 0);
        dest.writeTypedList(this.pointOfInterestList);
    }

    public void readFromParcel(Parcel source) {
        this.isLoading = source.readByte() != 0;
        this.pointOfInterestList = source.createTypedArrayList(PointOfInterest.CREATOR);
    }

    protected PointOfInterestResponse(Parcel in) {
        this.isLoading = in.readByte() != 0;
        this.pointOfInterestList = in.createTypedArrayList(PointOfInterest.CREATOR);
    }

    public static final Creator<PointOfInterestResponse> CREATOR = new Creator<PointOfInterestResponse>() {
        @Override
        public PointOfInterestResponse createFromParcel(Parcel source) {
            return new PointOfInterestResponse(source);
        }

        @Override
        public PointOfInterestResponse[] newArray(int size) {
            return new PointOfInterestResponse[size];
        }
    };
}
