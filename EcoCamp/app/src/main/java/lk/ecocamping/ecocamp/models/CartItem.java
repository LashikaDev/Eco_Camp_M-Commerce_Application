package lk.ecocamping.ecocamp.models;

import java.io.Serializable;

public class CartItem implements Serializable {

    private String cartDocumentId;
    private String productId;
    private Product product;
    private int quantity;
    private int securityDeposit;
    private String startDate;
    private String endDate;

    public CartItem() {
    }

    public CartItem(String cartDocumentId, String productId, Product product, int quantity, int securityDeposit, String startDate, String endDate) {
        this.cartDocumentId = cartDocumentId;
        this.productId = productId;
        this.product = product;
        this.quantity = quantity;
        this.securityDeposit = securityDeposit;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getCartDocumentId() {
        return cartDocumentId;
    }

    public void setCartDocumentId(String cartDocumentId) {
        this.cartDocumentId = cartDocumentId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(int securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}
