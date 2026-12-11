package dao;

import config.DBConnection;
import model.Order;
import model.OrderItem;
import model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public Product getProductForOrder(Connection conn, int productId) throws SQLException {
        String sql = "SELECT product_id, sku, name, unit_price, stock_qty FROM products WHERE product_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Product p = new Product();
                    p.setProductId(rs.getInt("product_id"));
                    p.setSku(rs.getString("sku"));
                    p.setName(rs.getString("name"));
                    p.setUnitPrice(rs.getDouble("unit_price"));
                    p.setStockQty(rs.getInt("stock_qty"));
                    return p;
                }
            }
        }
        return null;
    }

    public int insertOrderHeader(Connection conn, Order order) throws SQLException {
        String sql = "INSERT INTO orders (customer_name, status, total_amount) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getCustomerName());
            ps.setString(2, "COMPLETED");
            ps.setDouble(3, order.getTotalAmount());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated order ID.");
    }

    public void insertOrderItem(Connection conn, int orderId, OrderItem item) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setDouble(4, item.getUnitPrice());
            ps.executeUpdate();
        }
    }

    public boolean deductStock(Connection conn, int productId, int quantity) throws SQLException {
        String sql = "UPDATE products SET stock_qty = stock_qty - ? WHERE product_id = ? AND stock_qty >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Order> getAllOrders() throws SQLException {
        String sql = "SELECT o.order_id, o.customer_name, o.order_date, o.status, o.total_amount, " +
                     "COALESCE(SUM(oi.quantity), 0) AS total_units " +
                     "FROM orders o LEFT JOIN order_items oi ON o.order_id = oi.order_id " +
                     "GROUP BY o.order_id ORDER BY o.order_id DESC";
        List<Order> orders = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Order o = new Order();
                o.setOrderId(rs.getInt("order_id"));
                o.setCustomerName(rs.getString("customer_name"));
                o.setOrderDate(rs.getTimestamp("order_date"));
                o.setStatus(rs.getString("status"));
                o.setTotalAmount(rs.getDouble("total_amount"));
                o.setItemCount(rs.getInt("total_units"));
                orders.add(o);
            }
        }
        return orders;
    }

    public List<String> getTopSellingReport() throws SQLException {
        String sql = "SELECT p.sku, p.name, SUM(oi.quantity) AS units_sold, " +
                     "SUM(oi.quantity * oi.unit_price) AS revenue " +
                     "FROM order_items oi " +
                     "JOIN products p ON oi.product_id = p.product_id " +
                     "JOIN orders o ON oi.order_id = o.order_id " +
                     "WHERE o.status = 'COMPLETED' " +
                     "GROUP BY p.product_id, p.sku, p.name " +
                     "ORDER BY revenue DESC";
        List<String> rows = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(String.format("%-10s | %-28s | Units Sold: %-5d | Revenue: Rs. %.2f",
                        rs.getString("sku"),
                        rs.getString("name"),
                        rs.getInt("units_sold"),
                        rs.getDouble("revenue")));
            }
        }
        return rows;
    }
}