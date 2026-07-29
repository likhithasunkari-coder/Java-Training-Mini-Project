package model;

/**
 * Represents a row in the Order_Items table.
 * "price" stores the unit price at the time of sale (not the live product price).
 */
public class OrderItem {
    private int itemId;
    private int orderId;
    private int productId;
    private int quantity;
    private double price;

    // Transient fields used only for display (e.g. invoices, reports) - not stored directly.
    private String productName;

    public OrderItem() {
    }

    public OrderItem(int orderId, int productId, int quantity, double price) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getSubtotal() {
        return price * quantity;
    }
}
