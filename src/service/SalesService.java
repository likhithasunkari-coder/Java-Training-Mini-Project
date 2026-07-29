package service;

import dao.OrderDAO;
import dao.ProductDAO;
import model.OrderItem;
import model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * Business logic layer that ties Products and Orders together:
 * creating an order, adding line items, checking stock, calculating the
 * bill, and printing an invoice.
 */
public class SalesService {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public int startOrder(int customerId) {
        return orderDAO.createOrder(customerId);
    }

    /**
     * Adds a product line to an order. Validates stock availability and
     * decrements stock on success.
     *
     * @return true if the item was added, false if there wasn't enough stock
     *         or the product doesn't exist.
     */
    public boolean addProductToOrder(int orderId, int productId, int quantity) {
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            System.out.println("Product not found.");
            return false;
        }
        if (product.getStock() < quantity) {
            System.out.println("Insufficient stock. Available: " + product.getStock());
            return false;
        }

        OrderItem item = new OrderItem(orderId, productId, quantity, product.getPrice());
        boolean added = orderDAO.addOrderItem(item);
        if (added) {
            productDAO.reduceStock(productId, quantity);
        }
        return added;
    }

    public List<OrderItem> getOrderItems(int orderId) {
        return orderDAO.getOrderItems(orderId);
    }

    public double calculateBill(int orderId) {
        List<OrderItem> items = orderDAO.getOrderItems(orderId);
        double total = 0.0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * Builds a formatted invoice as a list of lines, ready to print or
     * write to a file (bonus: export invoice).
     */
    public List<String> buildInvoice(int orderId, String customerName) {
        List<OrderItem> items = orderDAO.getOrderItems(orderId);
        List<String> lines = new ArrayList<>();
        lines.add("=================================================");
        lines.add("               SMARTMART - INVOICE               ");
        lines.add("=================================================");
        lines.add("Order ID   : " + orderId);
        lines.add("Customer   : " + customerName);
        lines.add("-------------------------------------------------");
        lines.add(String.format("%-20s %-8s %-10s %-10s", "Product", "Qty", "Price", "Subtotal"));
        lines.add("-------------------------------------------------");

        double total = 0.0;
        for (OrderItem item : items) {
            lines.add(String.format("%-20s %-8d %-10.2f %-10.2f",
                    item.getProductName(), item.getQuantity(), item.getPrice(), item.getSubtotal()));
            total += item.getSubtotal();
        }

        lines.add("-------------------------------------------------");
        lines.add(String.format("%40s %.2f", "TOTAL:", total));
        lines.add("=================================================");
        lines.add("           Thank you for shopping with us!        ");
        lines.add("=================================================");
        return lines;
    }
}
