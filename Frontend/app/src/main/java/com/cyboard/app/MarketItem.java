package com.cyboard.app;

public class MarketItem {
    private long id;
    private String meetingAddress;
    private String itemCondition;
    private boolean sold;
    private double price;
    private String imageUrl;
    private String sellerUsername;
    private Long postId;

    public MarketItem(){}

    public MarketItem(long id, String meetingAddress, String itemCondition,
    boolean sold, double price){

        this.id = id;
        this.meetingAddress = meetingAddress;
        this.itemCondition = itemCondition;
        this.sold = sold;
        this.price = price;

    }
    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }
    public String getAddress() {
        return meetingAddress;
    }
    public void setAddress(String address) {
        this.meetingAddress = address;
    }
    public String getItemCondition() {
        return itemCondition;
    }
    public void setItemCondition(String itemCondition) {
        this.itemCondition = itemCondition;
    }
    public boolean isSold() {
        return sold;
    }
    public void setSold(boolean sold) {
        this.sold = sold;
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double price) {
        this.price = price;
    }
    public String getImageUrl() {
        return imageUrl;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    public String getSellerUsername() {
        return sellerUsername;
    }
    public void setSellerUsername(String sellerUsername) {
        this.sellerUsername = sellerUsername;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }
}
