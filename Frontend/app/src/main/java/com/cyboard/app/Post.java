package com.cyboard.app;

import java.util.ArrayList;
import java.util.List;

public class Post {
    private Long id;
    private String title;
    private String content;
    private String imageURL;
    private String classification;
    private String author; // fixed
    private int likes; // fixed
    private Long userId; // user ID for navigation
    private List<String> tags; // tags associated with the post
    private String timestamp; // timestamp when post was created

    public Post(Long id, String title, String content, String imageURL, String classification, String author) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.imageURL = imageURL;
        this.classification = classification;
        this.author = author;
        this.likes = 0;
        this.tags = new ArrayList<>();
    }

    public Post(Long id, String title, String content, String imageURL, String classification, String author, int likes) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.imageURL = imageURL;
        this.classification = classification;
        this.author = author;
        this.likes = likes;
        this.userId = null;
        this.tags = new ArrayList<>();
    }

    public Post(Long id, String title, String content, String imageURL, String classification, String author, int likes, Long userId) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.imageURL = imageURL;
        this.classification = classification;
        this.author = author;
        this.likes = likes;
        this.userId = userId;
        this.tags = new ArrayList<>();
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImageURL() {
        return imageURL;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }

    public String getClassification() {
        return classification;
    }

    public void setClassification(String classification) {
        this.classification = classification;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags != null ? tags : new ArrayList<>();
    }
    
    public String getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
