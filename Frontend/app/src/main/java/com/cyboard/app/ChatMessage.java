package com.cyboard.app;

/**
 * Model class for chat messages
 */
public class ChatMessage {
    private String message;
    private boolean isSentByMe;
    private String timestamp;
    
    public ChatMessage(String message, boolean isSentByMe) {
        this.message = message;
        this.isSentByMe = isSentByMe;
        this.timestamp = "";
    }
    
    public String getMessage() {
        return message;
    }
    
    public boolean isSentByMe() {
        return isSentByMe;
    }
    
    public String getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp != null ? timestamp : "";
    }
}

