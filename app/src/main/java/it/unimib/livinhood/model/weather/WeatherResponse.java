package it.unimib.livinhood.model.weather;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.List;

// classe con lista di notizie
public class WeatherResponse implements Parcelable {

    private boolean isLoading;

    private List<Weather> weatherList;

    public WeatherResponse() {}

    public WeatherResponse(List<Weather> weatherList) {
        this.weatherList = weatherList;
    }

    public List<Weather> getWeatherList() {
        return weatherList;
    }

    public void setWeatherList(List<Weather> weatherList) {
        this.weatherList = weatherList;
    }

    public boolean isLoading() {
        return isLoading;
    }

    public void setLoading(boolean loading) {
        isLoading = loading;
    }

    @Override
    public String toString() {
        return "WeatherResponse{" +
                "weatherList=" + weatherList +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte(this.isLoading ? (byte) 1 : (byte) 0);
        dest.writeTypedList(this.weatherList);
    }

    public void readFromParcel(Parcel source) {
        this.isLoading = source.readByte() != 0;
        this.weatherList = source.createTypedArrayList(Weather.CREATOR);
    }

    protected WeatherResponse(Parcel in) {
        this.isLoading = in.readByte() != 0;
        this.weatherList = in.createTypedArrayList(Weather.CREATOR);
    }

    public static final Creator<WeatherResponse> CREATOR = new Creator<WeatherResponse>() {
        @Override
        public WeatherResponse createFromParcel(Parcel source) {
            return new WeatherResponse(source);
        }

        @Override
        public WeatherResponse[] newArray(int size) {
            return new WeatherResponse[size];
        }
    };
}
