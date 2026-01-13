package com.cyboard.app;

public class Album {
//CI test
    private Long id;
    private String name;
    private String ownerUsername;
    private int postCount;
    public Album() {

    }

    public Album(Long id, String name, String ownerUsername) {
        this.id = id;
        this.name = name;
        this.ownerUsername = ownerUsername;
        this.postCount = 0;
    }

    public Long getId() {

        return id;
    }

    public void setId(Long id) {

        this.id = id;
    }

    public String getName() {
        if (name == null) {
            return "";
        }
        return name;
    }

    public void setName(String name) {

        this.name = name;
    }

    public String getOwnerUsername() {
        if (ownerUsername == null) {
            return "";
        }
        return ownerUsername;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public int getPostCount(){
        return postCount;
    }
    public void setPostCount(int postCount){
        this.postCount = postCount;
    }
}
