package com.foodwastemanagement;

public class EnterDataIntoDatabase {
    public String title, phone, location, pickUp, food, description;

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
