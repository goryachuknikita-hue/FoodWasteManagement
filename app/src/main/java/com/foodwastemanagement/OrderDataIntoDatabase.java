package com.foodwastemanagement;

public class OrderDataIntoDatabase
{
    public String prodId, prodName, orgName, orgPhone;

    public OrderDataIntoDatabase(){};

    public OrderDataIntoDatabase(String prodId, String prodName, String orgName, String orgPhone) {
        this.prodId = prodId;
        this.prodName = prodName;
        this.orgName = orgName;
        this.orgPhone = orgPhone;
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
