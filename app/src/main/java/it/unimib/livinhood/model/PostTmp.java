package it.unimib.livinhood.model;

import java.util.HashMap;
import java.util.Map;

public class PostTmp {
    private Map<String, String> area;
    private String image;
    private String postAuthor;
    private Map<String, String> address;
    private String publishedAtSeconds;
    private String publishedAtNanoSeconds;
    private String description;
    private String likeCount;
    private String postId;
    private String title;

    public PostTmp() {
        this.area = new HashMap<>();
        this.address = new HashMap<>();
    }

    public Map<String, String> getArea() {
        return area;
    }

    public void setArea(Map<String, String> area) {
        this.area = area;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getPostAuthor() {
        return postAuthor;
    }

    public void setPostAuthor(String postAuthor) {
        this.postAuthor = postAuthor;
    }

    public Map<String, String> getAddress() {
        return address;
    }

    public void setAddress(Map<String, String> address) {
        this.address = address;
    }

    public String getPublishedAtSeconds() {
        return publishedAtSeconds;
    }

    public String getPublishedAtNanoSeconds() {
        return publishedAtNanoSeconds;
    }

    public void setPublishedAtSeconds(String publishedAtSeconds) {
        this.publishedAtSeconds = publishedAtSeconds;
    }

    public void setPublishedAtNanoSeconds(String publishedAtNanoSeconds) {
        this.publishedAtNanoSeconds = publishedAtNanoSeconds;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(String likeCount) {
        this.likeCount = likeCount;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}