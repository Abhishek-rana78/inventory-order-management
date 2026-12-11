package service;

import config.DBConnection;
import dao.OrderDAO;
import dao.ProductDAO;
import model.Order;
import model.OrderItem;
import model.Product;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public Order placeOrder(String customerName, List<OrderItem> items) throws Exception {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Begin ACID Transaction

            double totalAmount = 0.0;

            for (OrderItem item : items) {
                Product dbProduct = orderDAO.getProductForOrder(conn, item.getProductId());
                if (dbProduct == null) {
                    throw new IllegalArgumentException("Product ID " + item.getProductId() + " does not exist.");
                }
                if (dbProduct.getStockQty() < item.getQuantity()) {
                    throw new IllegalStateException(
                        "Insufficient stock for '" + dbProduct.getName() +
                        "' (Available: " + dbProduct.getStockQty() + ", Requested: " + item.getQuantity() + ")."
                    );
                }

                item.setProductName(dbProduct.getName());
                item.setSku(dbProduct.getSku());
                item.setUnitPrice(dbProduct.getUnitPrice());
                totalAmount += item.getSubtotal();
            }

            Order order = new Order();
            order.setCustomerName(customerName);
            order.setStatus("COMPLETED");
            order.setTotalAmount(totalAmount);
            order.setItems(items);

            int orderId = orderDAO.insertOrderHeader(conn, order);
            order.setOrderId(orderId);

            for (OrderItem item : items) {
                orderDAO.insertOrderItem(conn, orderId, item);
                boolean updated = orderDAO.deductStock(conn, item.getProductId(), item.getQuantity());
                if (!updated) {
                    throw new IllegalStateException("Concurrent stock conflict on Product ID " + item.getProductId());
                }
            }

            conn.commit(); // Commit all changes atomically
            return order;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Revert all partial inserts/updates on failure
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    public void exportInventoryCSV(String fileName) throws SQLException, IOException {
        List<Product> products = productDAO.getAllProducts();
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("Product_ID,SKU,Name,Category,Unit_Price,Stock_Qty,Reorder_Level,Status");
            for (Product p : products) {
                String status = (p.getStockQty() <= p.getReorderLevel()) ? "LOW_STOCK" : "IN_STOCK";
                writer.printf("%d,%s,\"%s\",%s,%.2f,%d,%d,%s%n",
                        p.getProductId(), p.getSku(), p.getName(), p.getCategoryName(),
                        p.getUnitPrice(), p.getStockQty(), p.getReorderLevel(), status);
            }
        }
    }
}