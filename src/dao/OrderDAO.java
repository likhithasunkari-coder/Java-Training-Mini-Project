package dao;

import db.DBConnection;
import model.Order;
import model.OrderItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for the Orders and Order_Items tables.
 * Also holds the report queries (joins and aggregates) required by the assignment.
 */
public class OrderDAO {

    /**
     * Creates a new order and returns the generated order_id, or -1 on failure.
     */
    public int createOrder(int customerId) {
        String sql = "INSERT INTO Orders (customer_id, order_date) VALUES (?, NOW())";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customerId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error creating order: " + e.getMessage());
        }
        return -1;
    }

    public boolean addOrderItem(OrderItem item) {
        String sql = "INSERT INTO Order_Items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, item.getOrderId());
            ps.setInt(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setDouble(4, item.getPrice());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error adding order item: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns the order items for an order, joined with the product name, for
     * invoice printing.
     */
    public List<OrderItem> getOrderItems(int orderId) {
        String sql = "SELECT oi.item_id, oi.order_id, oi.product_id, oi.quantity, oi.price, p.product_name " +
                "FROM Order_Items oi INNER JOIN Products p ON oi.product_id = p.product_id " +
                "WHERE oi.order_id = ?";
        List<OrderItem> items = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setItemId(rs.getInt("item_id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setPrice(rs.getDouble("price"));
                    item.setProductName(rs.getString("product_name"));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching order items: " + e.getMessage());
        }
        return items;
    }

    public Order getOrderById(int orderId) {
        String sql = "SELECT * FROM Orders WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Order(rs.getInt("order_id"), rs.getInt("customer_id"), rs.getTimestamp("order_date"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching order: " + e.getMessage());
        }
        return null;
    }

    // ---------------------------------------------------------------
    // Reports
    // ---------------------------------------------------------------

    /** Total sales revenue across all orders. */
    public double getTotalSales() {
        String sql = "SELECT SUM(quantity * price) AS total FROM Order_Items";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.out.println("Error calculating total sales: " + e.getMessage());
        }
        return 0.0;
    }

    /** Best selling product by total quantity sold. */
    public List<String[]> getBestSellingProducts(int limit) {
        String sql = "SELECT p.product_name, SUM(oi.quantity) AS total_qty, SUM(oi.quantity * oi.price) AS revenue " +
                "FROM Order_Items oi INNER JOIN Products p ON oi.product_id = p.product_id " +
                "GROUP BY p.product_id, p.product_name " +
                "ORDER BY total_qty DESC LIMIT ?";
        List<String[]> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new String[]{
                            rs.getString("product_name"),
                            String.valueOf(rs.getInt("total_qty")),
                            String.format("%.2f", rs.getDouble("revenue"))
                    });
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching best selling products: " + e.getMessage());
        }
        return results;
    }

    /** Customer purchase report using an INNER JOIN across Customers, Orders and Order_Items. */
    public List<String[]> getCustomerPurchaseReport() {
        String sql = "SELECT c.customer_name, o.order_id, p.product_name, oi.quantity, oi.price, " +
                "(oi.quantity * oi.price) AS line_total " +
                "FROM Customers c " +
                "INNER JOIN Orders o ON c.customer_id = o.customer_id " +
                "INNER JOIN Order_Items oi ON o.order_id = oi.order_id " +
                "INNER JOIN Products p ON oi.product_id = p.product_id " +
                "ORDER BY c.customer_name, o.order_id";
        List<String[]> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(new String[]{
                        rs.getString("customer_name"),
                        String.valueOf(rs.getInt("order_id")),
                        rs.getString("product_name"),
                        String.valueOf(rs.getInt("quantity")),
                        String.format("%.2f", rs.getDouble("price")),
                        String.format("%.2f", rs.getDouble("line_total"))
                });
            }
        } catch (SQLException e) {
            System.out.println("Error generating customer purchase report: " + e.getMessage());
        }
        return results;
    }

    /** Customers who have never placed an order, using a LEFT JOIN. */
    public List<String[]> getCustomersWithoutOrders() {
        String sql = "SELECT c.customer_id, c.customer_name, c.email " +
                "FROM Customers c " +
                "LEFT JOIN Orders o ON c.customer_id = o.customer_id " +
                "WHERE o.order_id IS NULL";
        List<String[]> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(new String[]{
                        String.valueOf(rs.getInt("customer_id")),
                        rs.getString("customer_name"),
                        rs.getString("email")
                });
            }
        } catch (SQLException e) {
            System.out.println("Error fetching customers without orders: " + e.getMessage());
        }
        return results;
    }

    /** Top customers ranked by total amount spent (GROUP BY + SUM). */
    public List<String[]> getTopCustomers(int limit) {
        String sql = "SELECT c.customer_name, SUM(oi.quantity * oi.price) AS total_spent, " +
                "COUNT(DISTINCT o.order_id) AS order_count " +
                "FROM Customers c " +
                "INNER JOIN Orders o ON c.customer_id = o.customer_id " +
                "INNER JOIN Order_Items oi ON o.order_id = oi.order_id " +
                "GROUP BY c.customer_id, c.customer_name " +
                "ORDER BY total_spent DESC LIMIT ?";
        List<String[]> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new String[]{
                            rs.getString("customer_name"),
                            String.format("%.2f", rs.getDouble("total_spent")),
                            String.valueOf(rs.getInt("order_count"))
                    });
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching top customers: " + e.getMessage());
        }
        return results;
    }

    /** Low stock alert (bonus feature): products at or below the given threshold. */
    public List<String[]> getLowStockProducts(int threshold) {
        String sql = "SELECT product_id, product_name, stock FROM Products WHERE stock <= ? ORDER BY stock ASC";
        List<String[]> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new String[]{
                            String.valueOf(rs.getInt("product_id")),
                            rs.getString("product_name"),
                            String.valueOf(rs.getInt("stock"))
                    });
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching low stock products: " + e.getMessage());
        }
        return results;
    }

    /** Monthly sales report (bonus feature): revenue grouped by month. */
    public List<String[]> getMonthlySales() {
        String sql = "SELECT DATE_FORMAT(o.order_date, '%Y-%m') AS month, SUM(oi.quantity * oi.price) AS total " +
                "FROM Orders o INNER JOIN Order_Items oi ON o.order_id = oi.order_id " +
                "GROUP BY month ORDER BY month";
        List<String[]> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(new String[]{
                        rs.getString("month"),
                        String.format("%.2f", rs.getDouble("total"))
                });
            }
        } catch (SQLException e) {
            System.out.println("Error generating monthly sales report: " + e.getMessage());
        }
        return results;
    }
}
