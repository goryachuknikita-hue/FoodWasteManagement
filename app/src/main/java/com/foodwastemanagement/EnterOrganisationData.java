package com.foodwastemanagement;

// This is the database model for registered organisations with the this.(something) being the key values
// in the database and the strings passed into the function, being the values
// It also contains the getter and setters for each key to retrieve and set data

public class EnterOrganisationData
{
    public String title, email, phone, location, description;
    public String profileImage;

    // You need this empty constructor to be able to get data from the realtime database
    public EnterOrganisationData(){};

    public EnterOrganisationData(String n, String email, String ponNum, String c, String desc)
    {
        this.title = n;
        this.email = email;
        this.phone = ponNum;
        this.location = c;
        this.description = desc;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

