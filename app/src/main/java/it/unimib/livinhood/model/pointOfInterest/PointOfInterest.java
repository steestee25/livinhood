package it.unimib.livinhood.model.pointOfInterest;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.firebase.database.Exclude;
import com.google.gson.annotations.SerializedName;

import java.util.Objects;

/**
 * Class to represent the news of NewsAPI.org (https://newsapi.org)
 */
@Entity
public class PointOfInterest implements Parcelable {

    // Used for Room
    @PrimaryKey(autoGenerate = true)
    private long id;

    private String latitude;
    private String longitude;
    @ColumnInfo(name = "geohash")
    private String geohash;

    private String author;
    private String authorUsername;
    private String name;

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "url_to_image")
    private String urlToImage;

    @ColumnInfo(name = "creationDate")
    private String date;

    @ColumnInfo(name = "is_favorite")
    private boolean isFavorite;

    @ColumnInfo(name = "is_synchronized")
    private boolean isSynchronized;

    public PointOfInterest() {
    }

    public PointOfInterest(String author, String name, String description, String urlToImage, String date, boolean isFavorite, boolean isSynchronized) {
        this.author = author;
        this.name = name;
        this.description = description;
        this.urlToImage = urlToImage;
        this.date = date;
        this.isFavorite = isFavorite;
        this.isSynchronized = isSynchronized;
    }

    public PointOfInterest(String author, String name, String date) {
        this(author, name, null, null, date,
                false, false);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setGeohash(String geohash) {
        this.geohash = geohash;
    }

    public String getGeohash() {
        return geohash;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setAuthorUsername(String authorUsername) {
        this.authorUsername = authorUsername;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public String getTitle() {
        return name;
    }

    public void setTitle(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrlToImage() {
        return urlToImage;
    }

    public void setUrlToImage(String urlToImage) {
        this.urlToImage = urlToImage;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    @Exclude
    public boolean isSynchronized() {
        return isSynchronized;
    }

    public void setSynchronized(boolean aSynchronized) {
        isSynchronized = aSynchronized;
    }

    @Override
    public String toString() {
        return "PointOfInterest{" +
                "id=" + id +
                ", author='" + author + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", urlToImage='" + urlToImage + '\'' +
                ", date='" + date + '\'' +
                ", isFavorite=" + isFavorite +
                ", isSynchronized=" + isSynchronized +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PointOfInterest post = (PointOfInterest) o;
        return Objects.equals(author, post.author) && Objects.equals(name, post.name) && Objects.equals(urlToImage, post.urlToImage);
    }

    @Override
    public int hashCode() {
        return Objects.hash(author, name, urlToImage);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(this.id);
        dest.writeString(this.author);
        dest.writeString(this.name);
        dest.writeString(this.description);
        dest.writeString(this.urlToImage);
        dest.writeString(this.date);
        dest.writeByte(this.isFavorite ? (byte) 1 : (byte) 0);
        dest.writeByte(this.isSynchronized ? (byte) 1 : (byte) 0);
    }

    public void readFromParcel(Parcel source) {
        this.id = source.readLong();
        this.author = source.readString();
        this.name = source.readString();
        this.description = source.readString();
        this.urlToImage = source.readString();
        this.date = source.readString();
        this.isFavorite = source.readByte() != 0;
        this.isSynchronized = source.readByte() != 0;
    }

    protected PointOfInterest(Parcel in) {
        this.id = in.readLong();
        this.author = in.readString();
        this.name = in.readString();
        this.description = in.readString();
        this.urlToImage = in.readString();
        this.date = in.readString();
        this.isFavorite = in.readByte() != 0;
        this.isSynchronized = in.readByte() != 0;
    }

    public static final Creator<PointOfInterest> CREATOR = new Creator<PointOfInterest>() {
        @Override
        public PointOfInterest createFromParcel(Parcel source) {
            return new PointOfInterest(source);
        }

        @Override
        public PointOfInterest[] newArray(int size) {
            return new PointOfInterest[size];
        }
    };

}
