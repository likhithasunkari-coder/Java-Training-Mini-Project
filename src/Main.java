import dao.CustomerDAO;
import dao.OrderDAO;
import dao.ProductDAO;
import db.DBConnection;
import model.Customer;
import model.OrderItem;
import model.Product;
import service.SalesService;
import util.Menu;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * SmartMart Sales & Inventory Management System.
 * Console entry point - wires together the DAO, service and util layers.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Menu menu = new Menu(scanner);

    private static final CustomerDAO customerDAO = new CustomerDAO();
    private static final ProductDAO productDAO = new ProductDAO();
    private static final OrderDAO orderDAO = new OrderDAO();
    private static final SalesService salesService = new SalesService();

    public static void main(String[] args) {
        // Fail fast with a clear message if the DB isn't reachable.
        if (DBConnection.getConnection() == null) {
            System.out.println("Could not connect to the database. Check DBConnection settings and that MySQL is running.");
            return;
        }

        boolean running = true;
        while (running) {
            menu.printHeader("SMARTMART - MAIN MENU");
            System.out.println("1. Customer Management");
            System.out.println("2. Product Management");
            System.out.println("3. Order Management");
            System.out.println("4. Reports");
            System.out.println("5. Exit");

            int choice = menu.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> customerMenu();
                case 2 -> productMenu();
                case 3 -> orderMenu();
                case 4 -> reportsMenu();
                case 5 -> running = false;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }

        DBConnection.closeConnection();
        System.out.println("Thank you for using SmartMart. Goodbye!");
    }

    // ---------------------------------------------------------------
    // Customer Management
    // ---------------------------------------------------------------

    private static void customerMenu() {
        boolean back = false;
        while (!back) {
            menu.printHeader("CUSTOMER MANAGEMENT");
            System.out.println("1. Add Customer");
            System.out.println("2. Update Customer");
            System.out.println("3. Delete Customer");
            System.out.println("4. Search Customer");
            System.out.println("5. View All Customers");
            System.out.println("6. Back to Main Menu");

            int choice = menu.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> addCustomer();
                case 2 -> updateCustomer();
                case 3 -> deleteCustomer();
                case 4 -> searchCustomer();
                case 5 -> viewAllCustomers();
                case 6 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void addCustomer() {
        menu.printHeader("ADD CUSTOMER");
        String name = menu.readNonEmpty("Customer Name: ");
        String phone = menu.readNonEmpty("Phone: ");
        String email = menu.readNonEmpty("Email: ");
        String city = menu.readNonEmpty("City: ");

        Customer customer = new Customer(name, phone, email, city);
        boolean success = customerDAO.addCustomer(customer);
        System.out.println(success ? "Customer added successfully." : "Failed to add customer.");
        menu.pause();
    }

    private static void updateCustomer() {
        menu.printHeader("UPDATE CUSTOMER");
        int id = menu.readInt("Enter Customer ID to update: ");
        Customer existing = customerDAO.getCustomerById(id);
        if (existing == null) {
            System.out.println("Customer not found.");
            menu.pause();
            return;
        }

        System.out.println("Leave a field blank to keep its current value.");
        String name = menu.readLine("Customer Name [" + existing.getCustomerName() + "]: ");
        String phone = menu.readLine("Phone [" + existing.getPhone() + "]: ");
        String email = menu.readLine("Email [" + existing.getEmail() + "]: ");
        String city = menu.readLine("City [" + existing.getCity() + "]: ");

        if (!name.isEmpty()) existing.setCustomerName(name);
        if (!phone.isEmpty()) existing.setPhone(phone);
        if (!email.isEmpty()) existing.setEmail(email);
        if (!city.isEmpty()) existing.setCity(city);

        boolean success = customerDAO.updateCustomer(existing);
        System.out.println(success ? "Customer updated successfully." : "Failed to update customer.");
        menu.pause();
    }

    private static void deleteCustomer() {
        menu.printHeader("DELETE CUSTOMER");
        int id = menu.readInt("Enter Customer ID to delete: ");
        String confirm = menu.readLine("Are you sure? (y/n): ");
        if (confirm.equalsIgnoreCase("y")) {
            boolean success = customerDAO.deleteCustomer(id);
            System.out.println(success ? "Customer deleted successfully." : "Failed to delete customer (it may not exist).");
        } else {
            System.out.println("Delete cancelled.");
        }
        menu.pause();
    }

    private static void searchCustomer() {
        menu.printHeader("SEARCH CUSTOMER");
        String keyword = menu.readNonEmpty("Enter name, phone, email or city keyword: ");
        List<Customer> results = customerDAO.searchCustomers(keyword);
        printCustomerTable(results);
        menu.pause();
    }

    private static void viewAllCustomers() {
        menu.printHeader("ALL CUSTOMERS");
        printCustomerTable(customerDAO.getAllCustomers());
        menu.pause();
    }

    private static void printCustomerTable(List<Customer> customers) {
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        System.out.printf("%-5s %-20s %-15s %-25s %-15s%n", "ID", "Name", "Phone", "Email", "City");
        for (Customer c : customers) {
            System.out.println(c);
        }
    }

    // ---------------------------------------------------------------
    // Product Management
    // ---------------------------------------------------------------

    private static void productMenu() {
        boolean back = false;
        while (!back) {
            menu.printHeader("PRODUCT MANAGEMENT");
            System.out.println("1. Add Product");
            System.out.println("2. Update Product");
            System.out.println("3. Delete Product");
            System.out.println("4. Search Product");
            System.out.println("5. View All Products");
            System.out.println("6. Back to Main Menu");

            int choice = menu.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> addProduct();
                case 2 -> updateProduct();
                case 3 -> deleteProduct();
                case 4 -> searchProduct();
                case 5 -> viewAllProducts();
                case 6 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void addProduct() {
        menu.printHeader("ADD PRODUCT");
        String name = menu.readNonEmpty("Product Name: ");
        String category = menu.readNonEmpty("Category: ");
        double price = menu.readDouble("Price: ");
        int stock = menu.readInt("Stock Quantity: ");

        Product product = new Product(name, category, price, stock);
        boolean success = productDAO.addProduct(product);
        System.out.println(success ? "Product added successfully." : "Failed to add product.");
        menu.pause();
    }

    private static void updateProduct() {
        menu.printHeader("UPDATE PRODUCT");
        int id = menu.readInt("Enter Product ID to update: ");
        Product existing = productDAO.getProductById(id);
        if (existing == null) {
            System.out.println("Product not found.");
            menu.pause();
            return;
        }

        System.out.println("Leave a field blank to keep its current value.");
        String name = menu.readLine("Product Name [" + existing.getProductName() + "]: ");
        String category = menu.readLine("Category [" + existing.getCategory() + "]: ");
        String priceStr = menu.readLine("Price [" + existing.getPrice() + "]: ");
        String stockStr = menu.readLine("Stock [" + existing.getStock() + "]: ");

        if (!name.isEmpty()) existing.setProductName(name);
        if (!category.isEmpty()) existing.setCategory(category);
        if (!priceStr.isEmpty()) {
            try {
                existing.setPrice(Double.parseDouble(priceStr));
            } catch (NumberFormatException e) {
                System.out.println("Invalid price, keeping previous value.");
            }
        }
        if (!stockStr.isEmpty()) {
            try {
                existing.setStock(Integer.parseInt(stockStr));
            } catch (NumberFormatException e) {
                System.out.println("Invalid stock value, keeping previous value.");
            }
        }

        boolean success = productDAO.updateProduct(existing);
        System.out.println(success ? "Product updated successfully." : "Failed to update product.");
        menu.pause();
    }

    private static void deleteProduct() {
        menu.printHeader("DELETE PRODUCT");
        int id = menu.readInt("Enter Product ID to delete: ");
        String confirm = menu.readLine("Are you sure? (y/n): ");
        if (confirm.equalsIgnoreCase("y")) {
            boolean success = productDAO.deleteProduct(id);
            System.out.println(success ? "Product deleted successfully." : "Failed to delete product (it may not exist).");
        } else {
            System.out.println("Delete cancelled.");
        }
        menu.pause();
    }

    private static void searchProduct() {
        menu.printHeader("SEARCH PRODUCT");
        String keyword = menu.readNonEmpty("Enter product name or category keyword: ");
        List<Product> results = productDAO.searchProducts(keyword);
        printProductTable(results);
        menu.pause();
    }

    private static void viewAllProducts() {
        menu.printHeader("ALL PRODUCTS");
        printProductTable(productDAO.getAllProducts());
        menu.pause();
    }

    private static void printProductTable(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        System.out.printf("%-5s %-20s %-15s %-10s %-8s%n", "ID", "Name", "Category", "Price", "Stock");
        for (Product p : products) {
            System.out.println(p);
        }
    }

    // ---------------------------------------------------------------
    // Order Management
    // ---------------------------------------------------------------

    private static void orderMenu() {
        boolean back = false;
        while (!back) {
            menu.printHeader("ORDER MANAGEMENT");
            System.out.println("1. Create New Order");
            System.out.println("2. Back to Main Menu");

            int choice = menu.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> createOrder();
                case 2 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void createOrder() {
        menu.printHeader("CREATE NEW ORDER");
        int customerId = menu.readInt("Enter Customer ID: ");
        Customer customer = customerDAO.getCustomerById(customerId);
        if (customer == null) {
            System.out.println("Customer not found. Please add the customer first.");
            menu.pause();
            return;
        }

        int orderId = salesService.startOrder(customerId);
        if (orderId == -1) {
            System.out.println("Failed to create order.");
            menu.pause();
            return;
        }
        System.out.println("Order #" + orderId + " created for " + customer.getCustomerName());

        boolean addingItems = true;
        while (addingItems) {
            printProductTable(productDAO.getAllProducts());
            int productId = menu.readInt("Enter Product ID to add (0 to finish): ");
            if (productId == 0) {
                addingItems = false;
                continue;
            }
            int quantity = menu.readInt("Enter Quantity: ");
            boolean added = salesService.addProductToOrder(orderId, productId, quantity);
            if (added) {
                System.out.println("Item added to order.");
            }

            String more = menu.readLine("Add another product? (y/n): ");
            if (!more.equalsIgnoreCase("y")) {
                addingItems = false;
            }
        }

        List<OrderItem> items = salesService.getOrderItems(orderId);
        if (items.isEmpty()) {
            System.out.println("No items were added to this order.");
            menu.pause();
            return;
        }

        double total = salesService.calculateBill(orderId);
        System.out.println("\nOrder total: " + String.format("%.2f", total));

        printInvoice(orderId, customer.getCustomerName());
        menu.pause();
    }

    private static void printInvoice(int orderId, String customerName) {
        List<String> invoice = salesService.buildInvoice(orderId, customerName);
        System.out.println();
        invoice.forEach(System.out::println);

        String choice = menu.readLine("Export invoice to a text file? (y/n): ");
        if (choice.equalsIgnoreCase("y")) {
            String fileName = "invoice_order_" + orderId + ".txt";
            try (FileWriter writer = new FileWriter(fileName)) {
                for (String line : invoice) {
                    writer.write(line + System.lineSeparator());
                }
                System.out.println("Invoice exported to " + fileName);
            } catch (IOException e) {
                System.out.println("Failed to export invoice: " + e.getMessage());
            }
        }
    }

    // ---------------------------------------------------------------
    // Reports
    // ---------------------------------------------------------------

    private static void reportsMenu() {
        boolean back = false;
        while (!back) {
            menu.printHeader("REPORTS");
            System.out.println("1. Total Sales");
            System.out.println("2. Best Selling Product(s)");
            System.out.println("3. Customer Purchase Report (INNER JOIN)");
            System.out.println("4. Customers Without Orders (LEFT JOIN)");
            System.out.println("5. Top Customers (GROUP BY, SUM)");
            System.out.println("6. Low Stock Alert");
            System.out.println("7. Monthly Sales Report");
            System.out.println("8. Back to Main Menu");

            int choice = menu.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> totalSalesReport();
                case 2 -> bestSellingReport();
                case 3 -> customerPurchaseReport();
                case 4 -> customersWithoutOrdersReport();
                case 5 -> topCustomersReport();
                case 6 -> lowStockReport();
                case 7 -> monthlySalesReport();
                case 8 -> back = true;
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void totalSalesReport() {
        menu.printHeader("TOTAL SALES");
        System.out.printf("Total Sales Revenue: %.2f%n", orderDAO.getTotalSales());
        menu.pause();
    }

    private static void bestSellingReport() {
        menu.printHeader("BEST SELLING PRODUCTS");
        List<String[]> rows = orderDAO.getBestSellingProducts(5);
        if (rows.isEmpty()) {
            System.out.println("No sales data available yet.");
        } else {
            System.out.printf("%-20s %-12s %-10s%n", "Product", "Qty Sold", "Revenue");
            for (String[] row : rows) {
                System.out.printf("%-20s %-12s %-10s%n", row[0], row[1], row[2]);
            }
        }
        menu.pause();
    }

    private static void customerPurchaseReport() {
        menu.printHeader("CUSTOMER PURCHASE REPORT");
        List<String[]> rows = orderDAO.getCustomerPurchaseReport();
        if (rows.isEmpty()) {
            System.out.println("No purchase data available yet.");
        } else {
            System.out.printf("%-20s %-8s %-20s %-6s %-10s %-10s%n",
                    "Customer", "OrderID", "Product", "Qty", "Price", "Total");
            for (String[] row : rows) {
                System.out.printf("%-20s %-8s %-20s %-6s %-10s %-10s%n",
                        row[0], row[1], row[2], row[3], row[4], row[5]);
            }
        }
        menu.pause();
    }

    private static void customersWithoutOrdersReport() {
        menu.printHeader("CUSTOMERS WITHOUT ORDERS");
        List<String[]> rows = orderDAO.getCustomersWithoutOrders();
        if (rows.isEmpty()) {
            System.out.println("Every customer has placed at least one order.");
        } else {
            System.out.printf("%-5s %-20s %-25s%n", "ID", "Name", "Email");
            for (String[] row : rows) {
                System.out.printf("%-5s %-20s %-25s%n", row[0], row[1], row[2]);
            }
        }
        menu.pause();
    }

    private static void topCustomersReport() {
        menu.printHeader("TOP CUSTOMERS");
        List<String[]> rows = orderDAO.getTopCustomers(5);
        if (rows.isEmpty()) {
            System.out.println("No sales data available yet.");
        } else {
            System.out.printf("%-20s %-12s %-10s%n", "Customer", "Total Spent", "Orders");
            for (String[] row : rows) {
                System.out.printf("%-20s %-12s %-10s%n", row[0], row[1], row[2]);
            }
        }
        menu.pause();
    }

    private static void lowStockReport() {
        menu.printHeader("LOW STOCK ALERT");
        int threshold = menu.readInt("Enter stock threshold: ");
        List<String[]> rows = orderDAO.getLowStockProducts(threshold);
        if (rows.isEmpty()) {
            System.out.println("No products at or below that stock level.");
        } else {
            System.out.printf("%-5s %-20s %-8s%n", "ID", "Name", "Stock");
            for (String[] row : rows) {
                System.out.printf("%-5s %-20s %-8s%n", row[0], row[1], row[2]);
            }
        }
        menu.pause();
    }

    private static void monthlySalesReport() {
        menu.printHeader("MONTHLY SALES REPORT");
        List<String[]> rows = orderDAO.getMonthlySales();
        if (rows.isEmpty()) {
            System.out.println("No sales data available yet.");
        } else {
            System.out.printf("%-10s %-10s%n", "Month", "Revenue");
            for (String[] row : rows) {
                System.out.printf("%-10s %-10s%n", row[0], row[1]);
            }
        }
        menu.pause();
    }
}
