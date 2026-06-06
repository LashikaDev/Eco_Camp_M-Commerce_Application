package lk.ecocamping.ecocamp.models;

import java.io.Serializable;

public class Product implements Serializable {

    private String productId;
    private String productName;
    private String productDescription;
    private String productPrice;
    private String productImage;
    private String productCategory;
    private String productRating;
    private String productQuantity;

    public Product(String productId, String productName, String productDescription, String productPrice, String productImage, String productCategory, String productRating, String productQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.productDescription = productDescription;
        this.productPrice = productPrice;
        this.productImage = productImage;
        this.productCategory = productCategory;
        this.productRating = productRating;
        this.productQuantity = productQuantity;
    }

    public Product(String productId, String productName, String productDescription, String productPrice, String productImage, String productRating, String productQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.productDescription = productDescription;
        this.productPrice = productPrice;
        this.productImage = productImage;
        this.productCategory = productCategory;
        this.productRating = productRating;
        this.productQuantity = productQuantity;
    }

    public Product(String productName, String productPrice, String productImage, String productRating) {
        this.productName = productName;
        this.productPrice = productPrice;
        this.productImage = productImage;
        this.productRating = productRating;
    }

    public Product() {
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(String productPrice) {
        this.productPrice = productPrice;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public String getProductRating() {
        return productRating;
    }

    public void setProductRating(String productRating) {
        this.productRating = productRating;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public String getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }

    public String getProductQuantity() {
        return productQuantity;
    }

    public void setProductQuantity(String productQuantity) {
        this.productQuantity = productQuantity;
    }

}
