package it.unimib.livinhood.model.weather;

import android.os.Parcel;

import java.util.List;

/**
 * Class to represent the API response of open-meteo.com (https://open-meteo.com)
 */
// classe che estende NewsResponse aggiungendo i parametri ricevuti nel caso di chiamata ad API
public class WeatherApiResponse extends WeatherResponse {
    private String status;
    private int totalResults;

    public WeatherApiResponse() {
        super();
    }

    public WeatherApiResponse(String status, int totalResults, List<Weather> weather) {
        super(weather);
        this.status = status;
        this.totalResults = totalResults;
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
        return "WeatherApiResponse{" +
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

    protected WeatherApiResponse(Parcel in) {
        super(in);
        this.status = in.readString();
        this.totalResults = in.readInt();
    }

    public static final Creator<WeatherApiResponse> CREATOR = new Creator<WeatherApiResponse>() {
        @Override
        public WeatherApiResponse createFromParcel(Parcel source) {
            return new WeatherApiResponse(source);
        }

        @Override
        public WeatherApiResponse[] newArray(int size) {
            return new WeatherApiResponse[size];
        }
    };
}
