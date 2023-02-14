package com.foodwastemanagement;

public class EnterOrganisationData
{
    public String title, phone, location, description;

    // You need this empty constructor to be able to get data from the realtime database
    public EnterOrganisationData(){};

    public EnterOrganisationData(String n, String ponNum, String c, String desc)
    {
        this.title = n;
        this.phone = ponNum;
        this.location = c;
        this.description = desc;
    }
}

