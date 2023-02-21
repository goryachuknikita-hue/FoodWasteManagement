package com.foodwastemanagement;

public class EnterOrganisationData
{
    public String title, phone, location, description;
    public String profileImage;

    // You need this empty constructor to be able to get data from the realtime database
    public EnterOrganisationData(){};

    public EnterOrganisationData(String n, String ponNum, String c, String desc)
    {
        this.title = n;
        this.phone = ponNum;
        this.location = c;
        this.description = desc;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

