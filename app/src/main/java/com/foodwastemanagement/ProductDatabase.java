package com.foodwastemanagement;

public class ProductDatabase {

    public String uID, restaurantName, category, image, prodId, title, details, amount, pickUp, timeAvailable, status;

    // You need this empty constructor to be able to get data from the realtime database
    public ProductDatabase(){};

    public ProductDatabase(String userId, String restName, String category, String imageUrl, String productID, String name, String desc, String portions, String collect, String duration)
    {
        this.uID = userId;
        this.restaurantName = restName;
        this.category = category;
        this.image = imageUrl;
        this.prodId = productID;
        this.title = name;
        this.details = desc;
        this.amount = portions;
        this.pickUp = collect;
        this.timeAvailable = duration;
        this.status = "not ordered";
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public String getProdId() {
        return prodId;
    }

    public void setProdId(String prodId) {
        this.prodId = prodId;
    }

    public String getuID() {
        return uID;
    }

    public void setuID(String uID) {
        this.uID = uID;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getPickUp() {
        return pickUp;
    }

    public void setPickUp(String pickUp) {
        this.pickUp = pickUp;
    }

    public String getTimeAvailable() {
        return timeAvailable;
    }

    public void setTimeAvailable(String timeAvailable) {
        this.timeAvailable = timeAvailable;
    }
}
