package com.cyboard.app;

public class Report {
    private long id;
    private long postId;
    private final String postAuthor;
    private final String postContent;
    private final String imageUrl;
    private final String reason;
    private final String timeStamp;
    private final int reportCount;
    private String reportingUser;
    private String reportedUser;

    public Report(long id, long postId, String postAuthor, String postContent, String reason, int reportCount,
                  String timestamp, String imageUrl, String reportingUser, String reportedUser) {
        this.id = id;
        this.postId = postId;
        this.postContent = postContent;
        this.reason = reason;
        this.reportCount = reportCount;
        this.timeStamp = timestamp;
        this.imageUrl = imageUrl;
        this.reportingUser = reportingUser;
        this.reportedUser = reportedUser;

        if (postAuthor != null && !postAuthor.isEmpty()) {
            this.postAuthor = postAuthor;
        }
        else {
            this.postAuthor = reportedUser;
        }
    }

    public long getId() {
        return id;
    }

    public long getPostId(){
        return postId;
    }

    public String getPostAuthor() {
        return postAuthor;
    }

    public String getPostContent(){
        return postContent;
    }

    public String getReason() {
        return reason;
    }

    public int getReportCount() {
        return reportCount;
    }

    public String getTimeStamp(){
        return timeStamp;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getReportingUser() {
        return reportingUser;
    }

    public String getReportedUser() {
        return reportedUser;
    }

}
