package com.foodwastemanagement;

// This is the database model for the orders with the this.(something) being the key values
// in the database and the strings passed into the function, being the values
// It also contains the getter and setters for each key to retrieve and set data

public class OrderDataIntoDatabase
{
    public String prodId, orgUserId, restUserId, prodName, orgName, orgPhone;

    public OrderDataIntoDatabase(){};

    public OrderDataIntoDatabase(String prodId, String userId, String idUser, String prodName, String orgName, String orgPhone) {
        this.prodId = prodId;
        this.prodName = prodName;
        this.orgName = orgName;
        this.orgPhone = orgPhone;
        this.orgUserId = userId;
        this.restUserId = idUser;
    }

    public String getOrgUserId() {
        return orgUserId;
    }

    public void setOrgUserId(String orgUserId) {
        this.orgUserId = orgUserId;
    }

    public String getProdId() {
        return prodId;
    }

    public void setProdId(String prodId) {
        this.prodId = prodId;
    }

    public String getProdName() {
        return prodName;
    }

    public void setProdName(String prodName) {
        this.prodName = prodName;
    }

    public String getOrgName() {
        return orgName;
    }

    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    public String getOrgPhone() {
        return orgPhone;
    }

    public void setOrgPhone(String orgPhone) {
        this.orgPhone = orgPhone;
    }
}
