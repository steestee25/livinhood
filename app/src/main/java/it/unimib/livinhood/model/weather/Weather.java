package it.unimib.livinhood.model.weather;

import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;

import java.util.Objects;

public class Weather implements Parcelable{
    String date;
    String weatherCode;
    String tempMax;
    String tempMin;
    int urlToImage;

    public Weather() {
    }

    public Weather(String date, String weatherCode, String tempMax, String tempMin, int urlToImage) {
        this.date = date;
        this.weatherCode = weatherCode;
        this.tempMax = tempMax;
        this.tempMin = tempMin;
        this.urlToImage = urlToImage;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(String weatherCode) {
        this.weatherCode = weatherCode;
    }

    public String getTempMax() {
        return tempMax;
    }

    public void setTempMax(String tempMax) {
        this.tempMax = tempMax;
    }

    public String getTempMin() {
        return tempMin;
    }

    public void setTempMin(String tempMin) {
        this.tempMin = tempMin;
    }

    public int getUrlToImage() {
        return urlToImage;
    }

    public void setUrlToImage(int urlToImage) {
        this.urlToImage = urlToImage;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Weather weather = (Weather) o;
        return Objects.equals(date, weather.date) && Objects.equals(weatherCode, weather.weatherCode) && Objects.equals(tempMax, weather.tempMax) && Objects.equals(tempMin, weather.tempMin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, weatherCode, tempMax, tempMin);
    }

    @Override
    public String toString() {
        return "Weather{" +
                "date='" + date + '\'' +
                ", weatherCode='" + weatherCode + '\'' +
                ", tempMax='" + tempMax + '\'' +
                ", tempMin='" + tempMin + '\'' +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.date);
        dest.writeString(this.weatherCode);
        dest.writeString(this.tempMax);
        dest.writeString(this.tempMin);
    }

    public void readFromParcel(Parcel source) {
        this.date = source.readString();
        this.weatherCode = source.readString();
        this.tempMax = source.readString();
        this.tempMin = source.readString();
    }

    protected Weather(Parcel in) {
        this.date = in.readString();
        this.weatherCode = in.readString();
        this.tempMax = in.readString();
        this.tempMin = in.readString();
    }

    public static final Parcelable.Creator<Weather> CREATOR = new Parcelable.Creator<Weather>() {
        @Override
        public Weather createFromParcel(Parcel source) {
            return new Weather(source);
        }

        @Override
        public Weather[] newArray(int size) {
            return new Weather[size];
        }
    };
}
