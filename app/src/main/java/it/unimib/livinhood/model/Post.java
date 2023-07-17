package it.unimib.livinhood.model;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.ColumnInfo;
import androidx.room.Embedded;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.firebase.database.Exclude;
import com.google.gson.annotations.SerializedName;

import java.util.HashMap;
import java.util.Objects;

/**
 * Class to represent the news of NewsAPI.org (https://newsapi.org)
 */
@Entity
public class Post implements Parcelable {

    // Used for Room
    @PrimaryKey(autoGenerate = true)
    private long id;

    private String latitude;
    private String longitude;
    @ColumnInfo(name = "geohash")
    private String geohash;

    private String author;
    private String authorUsername;
    private String title;
    @Embedded(prefix = "source_")
    private String description;
    @ColumnInfo(name = "url_to_image")
    private String urlToImage;
    @SerializedName("publishedAt")
    @ColumnInfo(name = "published_at")
    private String date;
    private String content;

    @ColumnInfo(name = "is_favorite")
    private boolean isFavorite;

    @ColumnInfo(name = "is_synchronized")
    private boolean isSynchronized;

    public Post() {
    }

    public Post(String author, String title, String description, String urlToImage, String date, String content, boolean isFavorite, boolean isSynchronized) {
        this.author = author;
        this.title = title;
        this.description = description;
        this.urlToImage = urlToImage;
        this.date = date;
        this.content = content;
        this.isFavorite = isFavorite;
        this.isSynchronized = isSynchronized;
    }

    public Post(String author, String title, String date) {
        this(author, title, null, null, date,
                null, false, false);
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
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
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
        return "Post{" +
                "id=" + id +
                ", author='" + author + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", urlToImage='" + urlToImage + '\'' +
                ", date='" + date + '\'' +
                ", content='" + content + '\'' +
                ", isFavorite=" + isFavorite +
                ", isSynchronized=" + isSynchronized +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Post post = (Post) o;
        return Objects.equals(author, post.author) && Objects.equals(title, post.title) && Objects.equals(description, post.description) && Objects.equals(urlToImage, post.urlToImage) && Objects.equals(date, post.date) && Objects.equals(content, post.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(author, title, description, urlToImage, date, content);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(this.id);
        dest.writeString(this.author);
        dest.writeString(this.title);
        dest.writeString(this.description);
        dest.writeString(this.urlToImage);
        dest.writeString(this.date);
        dest.writeString(this.content);
        dest.writeByte(this.isFavorite ? (byte) 1 : (byte) 0);
        dest.writeByte(this.isSynchronized ? (byte) 1 : (byte) 0);
    }

    public void readFromParcel(Parcel source) {
        this.id = source.readLong();
        this.author = source.readString();
        this.title = source.readString();
        this.description = source.readString();
        this.urlToImage = source.readString();
        this.date = source.readString();
        this.content = source.readString();
        this.isFavorite = source.readByte() != 0;
        this.isSynchronized = source.readByte() != 0;
    }

    protected Post(Parcel in) {
        this.id = in.readLong();
        this.author = in.readString();
        this.title = in.readString();
        this.description = in.readString();
        this.urlToImage = in.readString();
        this.date = in.readString();
        this.content = in.readString();
        this.isFavorite = in.readByte() != 0;
        this.isSynchronized = in.readByte() != 0;
    }

    public static final Creator<Post> CREATOR = new Creator<Post>() {
        @Override
        public Post createFromParcel(Parcel source) {
            return new Post(source);
        }

        @Override
        public Post[] newArray(int size) {
            return new Post[size];
        }
    };

}
