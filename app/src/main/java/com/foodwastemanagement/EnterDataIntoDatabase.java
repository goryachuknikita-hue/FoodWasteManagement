package com.foodwastemanagement;

public class EnterDataIntoDatabase {
    public String title, phone, location, pickUp, food, description;

    // You need this empty constructor to be able to get data from the realtime database
    public EnterDataIntoDatabase(){};

    public EnterDataIntoDatabase(String n, String ponNum, String c, String addr, String cuis, String desc)
    {
        this.title = n;
        this.phone = ponNum;
        this.location = c;
        this.pickUp = addr;
        this.food = cuis;
        this.description = desc;
    }
}
