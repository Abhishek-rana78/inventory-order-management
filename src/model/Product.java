package model;

public class Product {
    private int productId;
    private String sku;
    private String name;
    private int categoryId;
    private String categoryName;
    private double unitPrice;
    private int stockQty;
    private int reorderLevel;

    public Product() {}

    public Product(String sku, String name, int categoryId, double unitPrice, int stockQty, int reorderLevel) {
        this.sku = sku;
        this.name = name;
        this.categoryId = categoryId;
        this.unitPrice = unitPrice;
        this.stockQty = stockQty;
        this.reorderLevel = reorderLevel;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
}
