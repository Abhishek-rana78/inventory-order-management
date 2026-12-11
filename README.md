# Inventory & Order Management System

A layered backend console application built with **Core Java (JDK 25)**, **JDBC**, and **MySQL 8.0** to manage product catalogs, inventory restocking, ACID-compliant customer order processing, and sales reporting.

## Key Engineering Highlights
- **Layered DAO Architecture:** Separates database configuration (`config`), domain entities (`model`), parameterized SQL queries (`dao`), transactional business logic (`service`), and CLI presentation (`Main`).
- **ACID-Compliant Order Processing:** Uses explicit JDBC transaction control (`setAutoCommit(false)`, row-level `SELECT ... FOR UPDATE` locks, `commit()`, and `rollback()`) to prevent overselling or partial order writes when any cart item lacks sufficient stock.
- **3NF Normalized Relational Schema:** Enforces referential integrity across `categories`, `products`, `orders`, and `order_items` using primary/foreign keys, `CHECK` constraints, and indexes.
- **SQL Injection Protection:** Uses `PreparedStatement` across all CRUD, search (`LIKE`), and reporting (`JOIN` / `GROUP BY`) operations.

## Project Structure
```text
├── lib/                  # MySQL Connector/J JDBC driver
├── screenshots/          # Application & transaction demo screenshots
├── sql/
│   ├── schema.sql        # 3NF DDL tables, constraints, and indexes
│   └── seed_data.sql     # Sample categories and product catalog
└── src/
    ├── config/           # DBConnection.java
    ├── model/            # Product.java, Order.java, OrderItem.java
    ├── dao/              # ProductDAO.java, OrderDAO.java
    ├── service/          # OrderService.java (ACID transactions & CSV export)
    └── Main.java         # Interactive CLI controller
```

## Demo Screenshots
### 1. Product Catalog & Automated Low-Stock Alerts
![Product Catalog](screenshots/catalog.png)

### 2. ACID Transaction Commit & Rollback Protection
![Transaction Rollback](screenshots/transaction-rollback.png)

### 3. Low-Stock & Top-Selling Revenue Analytics
![Analytics Report](screenshots/analytics-report.png)

## Local Setup & Execution
1. **Initialize MySQL Database:**
   ```bash
   mysql -u root -p < sql/schema.sql
   mysql -u root -p inventory_db < sql/seed_data.sql
   ```
2. **Set Database Password & Compile:**
   ```powershell
   $env:DB_PASSWORD="your_mysql_password"
   javac -cp ".;lib/*" -d out src\config\*.java src\model\*.java src\dao\*.java src\service\*.java src\Main.java
   ```
3. **Run the Application:**
   ```powershell
   java -cp "out;lib/*" Main
   ```