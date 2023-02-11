package com.foodwastemanagement;

public class ProductDatabase {

    public String type, title, details, amount, pickUp, timeAvailable;

    // You need this empty constructor to be able to get data from the realtime database
    public ProductDatabase(){};

    public ProductDatabase(String category, String name, String desc, String portions, String collect, String duration)
    {
        this.type = category;
        this.title = name;
        this.details = desc;
        this.amount = portions;
        this.pickUp = collect;
        this.timeAvailable = duration;
    }
}
