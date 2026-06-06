package lk.ecocamping.ecocamp.models;

import java.io.Serializable;

public class Campsite implements Serializable {

    private String campsiteName;
    private String campsiteDescription;
    private String campsiteImageUrl;
    private String campsiteReview;
    private String campsiteWebUrl;
    private String campsiteContact;

    public Campsite() {
    }

    public Campsite(String campsiteName, String campsiteDescription, String campsiteImageUrl, String campsiteReview, String campsiteWebUrl, String campsiteContact) {
        this.campsiteName = campsiteName;
        this.campsiteDescription = campsiteDescription;
        this.campsiteImageUrl = campsiteImageUrl;
        this.campsiteReview = campsiteReview;
        this.campsiteWebUrl = campsiteWebUrl;
        this.campsiteContact = campsiteContact;
    }

    public String getCampsiteName() {
        return campsiteName;
    }

    public void setCampsiteName(String campsiteName) {
        this.campsiteName = campsiteName;
    }

    public String getCampsiteDescription() {
        return campsiteDescription;
    }

    public void setCampsiteDescription(String campsiteDescription) {
        this.campsiteDescription = campsiteDescription;
    }

    public String getCampsiteImageUrl() {
        return campsiteImageUrl;
    }

    public void setCampsiteImageUrl(String campsiteImageUrl) {
        this.campsiteImageUrl = campsiteImageUrl;
    }

    public String getCampsiteReview() {
        return campsiteReview;
    }

    public void setCampsiteReview(String campsiteReview) {
        this.campsiteReview = campsiteReview;
    }

    public String getCampsiteWebUrl() {
        return campsiteWebUrl;
    }

    public void setCampsiteWebUrl(String campsiteWebUrl) {
        this.campsiteWebUrl = campsiteWebUrl;
    }

    public String getCampsiteContact() {
        return campsiteContact;
    }

    public void setCampsiteContact(String campsiteContact) {
        this.campsiteContact = campsiteContact;
    }
}
