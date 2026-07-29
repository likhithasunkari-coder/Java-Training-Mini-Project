# SmartMart – Sales & Inventory Management System

A Java console-based Sales & Inventory Management System built with **JDBC**
and **MySQL** for a college mini project. It demonstrates core Java
programming, object-oriented design, SQL, JDBC connectivity, and a
layered (Model–DAO–Service) architecture.

## Technologies Used

- Java (JDK 17+)
- JDBC (`mysql-connector-j`)
- MySQL
- Git & GitHub
- IntelliJ IDEA / VS Code

## Project Structure

```
SmartMart/
├── src/
│   ├── Main.java                 # Console entry point / menu driver
│   ├── model/                    # Customer, Product, Order, OrderItem
│   ├── dao/                      # CustomerDAO, ProductDAO, OrderDAO
│   ├── db/                       # DBConnection
│   ├── service/                  # SalesService (billing / invoice logic)
│   └── util/                     # Menu (input helper)
├── database.sql                  # Schema + sample seed data
├── lib/                          # Place mysql-connector-j-x.x.x.jar here
├── screenshots/                  # Add your run screenshots here
├── .gitignore
└── README.md
```

## Features

### Customer Management
- Add, Update, Delete, Search, View All customers

### Product Management
- Add, Update, Delete, Search, View All products

### Order Management
- Create an order for a customer
- Add multiple products to the order (with live stock validation)
- Automatically calculate the bill
- Print (and optionally export) a formatted invoice

### Reports
- Total Sales
- Best Selling Product(s)
- Customer Purchase Report (`INNER JOIN`)
- Customers Without Orders (`LEFT JOIN`)
- Top Customers (`GROUP BY`, `SUM`)

### Bonus Features Implemented
- Low Stock Alert report
- Monthly Sales Report
- Export Invoice to a text file
- Basic input validation (numeric fields, empty-field checks, confirm-before-delete)

## Database Schema

| Table         | Columns |
|---------------|---------|
| `Customers`   | customer_id, customer_name, phone, email, city |
| `Products`    | product_id, product_name, category, price, stock |
| `Orders`      | order_id, customer_id, order_date |
| `Order_Items` | item_id, order_id, product_id, quantity, price |

`Orders.customer_id` references `Customers.customer_id`.
`Order_Items.order_id` references `Orders.order_id`, and
`Order_Items.product_id` references `Products.product_id`.

See [`database.sql`](database.sql) for the full DDL and seed data.

## SQL Concepts Used

`INSERT`, `UPDATE`, `DELETE`, `SELECT`, `INNER JOIN`, `LEFT JOIN`,
`COUNT()`, `SUM()`, `AVG()`/`MAX()`/`MIN()`-ready aggregate queries,
`GROUP BY`, `ORDER BY`, and `PreparedStatement` throughout the DAO layer
to prevent SQL injection.

## Setup & Run Instructions

### 1. Prerequisites
- JDK 17 or later installed
- MySQL Server running locally
- `mysql-connector-j` JDBC driver JAR ([download here](https://dev.mysql.com/downloads/connector/j/))

### 2. Set up the database
```bash
mysql -u root -p < database.sql
```
This creates the `smartmart_db` database with all four tables and a
small set of seed customers, products, and sample orders.

### 3. Configure the connection
Open `src/db/DBConnection.java` and update these constants to match your
local MySQL setup:
```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/smartmart_db?useSSL=false&serverTimezone=UTC";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "your_password";
```

### 4. Add the JDBC driver
Download `mysql-connector-j-<version>.jar` and place it in the `lib/`
folder (or add it as a dependency if you're using Maven/Gradle).

### 5. Compile and run

**From the command line:**
```bash
# Compile
javac -cp "lib/mysql-connector-j-9.0.0.jar" -d bin $(find src -name "*.java")

# Run
java -cp "bin:lib/mysql-connector-j-9.0.0.jar" Main       # macOS / Linux
java -cp "bin;lib/mysql-connector-j-9.0.0.jar" Main       # Windows
```

**From IntelliJ IDEA / VS Code:**
1. Open the project folder.
2. Add `lib/mysql-connector-j-<version>.jar` to the project's classpath /
   external libraries.
3. Run `Main.java`.

## Sample Console Menu

```
1. Customer Management
2. Product Management
3. Order Management
4. Reports
5. Exit
```

## Screenshots

Add screenshots of the running application to the `screenshots/` folder
and reference them here, for example:

```
![Main Menu](screenshots/main-menu.png)
![Sample Invoice](screenshots/invoice.png)
```

## Author

Likhitha — B.Tech (AI & ML), Malla Reddy University
