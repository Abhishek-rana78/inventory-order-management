package dao;

import config.DBConnection;
import model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> getAllProducts() throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "ORDER BY p.product_id";
        List<Product> products = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        }
        return products;
    }

    public boolean addProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products (sku, name, category_id, unit_price, stock_qty, reorder_level) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, product.getSku());
            ps.setString(2, product.getName());
            ps.setInt(3, product.getCategoryId());
            ps.setDouble(4, product.getUnitPrice());
            ps.setInt(5, product.getStockQty());
            ps.setInt(6, product.getReorderLevel());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean restockProduct(int productId, int addedQty) throws SQLException {
        String sql = "UPDATE products SET stock_qty = stock_qty + ? WHERE product_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, addedQty);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Product> searchProducts(String keyword) throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "WHERE p.name LIKE ? OR p.sku LIKE ? ORDER BY p.product_id";
        List<Product> results = new ArrayList<>();
        String pattern = "%" + keyword + "%";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRowToProduct(rs));
                }
            }
        }
        return results;
    }

    public List<Product> getLowStockProducts() throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "WHERE p.stock_qty <= p.reorder_level ORDER BY p.stock_qty ASC";
        List<Product> lowStock = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lowStock.add(mapRowToProduct(rs));
            }
        }
        return lowStock;
    }

    public boolean deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            return ps.executeUpdate() > 0;
        }
    }

    private Product mapRowToProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("product_id"));
        p.setSku(rs.getString("sku"));
        p.setName(rs.getString("name"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setUnitPrice(rs.getDouble("unit_price"));
        p.setStockQty(rs.getInt("stock_qty"));
        p.setReorderLevel(rs.getInt("reorder_level"));
        return p;
    }
}
