package com.cyboard.app;

public class Like {
    private Long id;
    private Long userId;
    private String username;
    private Long postId;
    private boolean isLiked;
    
    public Like() {
        // Default constructor
    }
    
    public Like(Long id, Long userId, String username, Long postId) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.postId = postId;
        this.isLiked = true;
    }
    
    public Like(Long id, Long userId, String username, Long postId, boolean isLiked) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.postId = postId;
        this.isLiked = isLiked;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public Long getPostId() {
        return postId;
    }
    
    public void setPostId(Long postId) {
        this.postId = postId;
    }
    
    public boolean isLiked() {
        return isLiked;
    }
    
    public void setLiked(boolean liked) {
        isLiked = liked;
    }
}
