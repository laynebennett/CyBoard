package com.cyboard.app;

public class Follow {

    private Long id;

    private String follower;

    private String following;
    private Boolean accepted;

    public Follow() {

    }

    public Follow(String follower, String following) {
        this.follower = follower;
        this.following = following;
        this.accepted = null;
    }

    public Follow(Long id, String follower, String following, Boolean accepted) {
        this.id = id;
        this.follower = follower;
        this.following = following;
        this.accepted = accepted;
    }
//CICD
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getFollower() {
        return follower;
    }
    public void setFollower(String follower) {
        this.follower = follower;
    }

    public String getFollowing() {
        return following;
    }
    public void setFollowing(String following) {
        this.following = following;
    }

    public Boolean getAccepted() {
        return accepted;
    }
    public void setAccepted(Boolean accepted) {
        this.accepted = accepted;
    }

    public boolean isFollowing() {
        if (accepted == null) {
            return false;
        }
        return accepted;
    }

    public void setFollowing(boolean following) {
        this.accepted = following;
    }

    public boolean isAccepted() {
        if (accepted == null) {
            return false;
        }
        return accepted;
    }

    public boolean isPending() {
        if (accepted == null) {
            return true;
        }
        return !accepted;
    }

    public String getStatus() {
        if (isAccepted()) {
            return "ACCEPTED";
        }
        return "PENDING";
    }

    public void setStatus(String status) {
        if (status == null) {
            this.accepted = null;
            return;
        }
        String s = status.trim();
        if ("ACCEPTED".equalsIgnoreCase(s)) {
            this.accepted = true;
            return;
        }
        if ("PENDING".equalsIgnoreCase(s)) {
            this.accepted = false;
            return;
        }

    }
    public String getFollowerUsername() {

        return follower;
    }
    public void setFollowerUsername(String username) {

        this.follower = username;
    }
    public String getFollowingUsername() {

        return following;
    }
    public Long getFollowerId() {

        return null;
    }
    public Long getTargetUserId() {

        return null;
    }
}
