import dao.OrderDAO;
import dao.ProductDAO;
import model.Order;
import model.OrderItem;
import model.Product;
import service.OrderService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ProductDAO productDAO = new ProductDAO();
    private static final OrderDAO orderDAO = new OrderDAO();
    private static final OrderService orderService = new OrderService();

    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("     INVENTORY & ORDER MANAGEMENT SYSTEM (JAVA + SQL)     ");
        System.out.println("==========================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Select an option: ");

            try {
                switch (choice) {
                    case 1 -> displayProducts(productDAO.getAllProducts(), "FULL PRODUCT CATALOG");
                    case 2 -> searchCatalog();
                    case 3 -> createNewProduct();
                    case 4 -> restockInventory();
                    case 5 -> processOrderCheckout();
                    case 6 -> displayOrderHistory();
                    case 7 -> displayAnalyticsReport();
                    case 8 -> exportReport();
                    case 0 -> {
                        running = false;
                        System.out.println("Exiting system. Goodbye!");
                    }
                    default -> System.out.println("[!] Invalid option. Please enter 0-8.");
                }
            } catch (Exception e) {
                System.out.println("\n[ERROR] " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n----------------------------------------------------------");
        System.out.println("1. View All Products           5. Place Customer Order");
        System.out.println("2. Search Products (Name/SKU)  6. View Order History");
        System.out.println("3. Add New Product             7. Low-Stock & Sales Report");
        System.out.println("4. Restock Product             8. Export Inventory CSV");
        System.out.println("0. Exit");
        System.out.println("----------------------------------------------------------");
    }

    private static void displayProducts(List<Product> products, String title) {
        System.out.println("\n=== " + title + " ===");
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        System.out.printf("%-4s | %-10s | %-26s | %-12s | %-10s | %-6s | %-10s%n",
                "ID", "SKU", "Product Name", "Category", "Price(Rs)", "Stock", "Alert");
        System.out.println("-".repeat(92));
        for (Product p : products) {
            String alert = (p.getStockQty() <= p.getReorderLevel()) ? "LOW STOCK" : "OK";
            System.out.printf("%-4d | %-10s | %-26s | %-12s | %-10.2f | %-6d | %-10s%n",
                    p.getProductId(), p.getSku(), p.getName(), p.getCategoryName(),
                    p.getUnitPrice(), p.getStockQty(), alert);
        }
    }

    private static void searchCatalog() throws Exception {
        System.out.print("Enter product name or SKU keyword: ");
        String keyword = scanner.nextLine().trim();
        displayProducts(productDAO.searchProducts(keyword), "SEARCH RESULTS FOR '" + keyword + "'");
    }

    private static void createNewProduct() throws Exception {
        System.out.print("Enter SKU (e.g., ACCS-302): ");
        String sku = scanner.nextLine().trim().toUpperCase();
        System.out.print("Enter Product Name: ");
        String name = scanner.nextLine().trim();
        System.out.println("Categories: 1 = Electronics | 2 = Peripherals | 3 = Accessories");
        int categoryId = readInt("Enter Category ID: ");
        double price = readDouble("Enter Unit Price (Rs): ");
        int stock = readInt("Enter Initial Stock Quantity: ");
        int reorder = readInt("Enter Reorder Alert Threshold: ");

        Product p = new Product(sku, name, categoryId, price, stock, reorder);
        if (productDAO.addProduct(p)) {
            System.out.println("[SUCCESS] Product '" + name + "' added to catalog.");
        }
    }

    private static void restockInventory() throws Exception {
        displayProducts(productDAO.getAllProducts(), "CURRENT INVENTORY");
        int productId = readInt("Enter Product ID to restock: ");
        int qty = readInt("Enter Quantity to add: ");
        if (qty <= 0) {
            System.out.println("[!] Restock quantity must be positive.");
            return;
        }
        if (productDAO.restockProduct(productId, qty)) {
            System.out.println("[SUCCESS] Stock updated for Product ID " + productId + ".");
        } else {
            System.out.println("[!] Product ID not found.");
        }
    }

    private static void processOrderCheckout() throws Exception {
        displayProducts(productDAO.getAllProducts(), "AVAILABLE PRODUCTS");
        System.out.print("Enter Customer Name: ");
        String customerName = scanner.nextLine().trim();

        List<OrderItem> cart = new ArrayList<>();
        while (true) {
            int prodId = readInt("Enter Product ID to add to cart (or 0 to finish): ");
            if (prodId == 0) break;
            int qty = readInt("Enter Quantity: ");
            if (qty <= 0) {
                System.out.println("[!] Quantity must be greater than 0.");
                continue;
            }
            cart.add(new OrderItem(prodId, qty));
            System.out.println(" -> Added to cart.");
        }

        if (cart.isEmpty()) {
            System.out.println("[!] Order cancelled (cart was empty).");
            return;
        }

        try {
            Order completed = orderService.placeOrder(customerName, cart);
            System.out.println("\n[TRANSACTION COMMITTED] Order #" + completed.getOrderId() + " Confirmed!");
            System.out.println("Customer: " + completed.getCustomerName());
            for (OrderItem item : completed.getItems()) {
                System.out.printf("  - %-25s x%d @ Rs. %.2f = Rs. %.2f%n",
                        item.getProductName(), item.getQuantity(), item.getUnitPrice(), item.getSubtotal());
            }
            System.out.printf("Grand Total: Rs. %.2f%n", completed.getTotalAmount());
        } catch (Exception e) {
            System.out.println("\n[TRANSACTION ROLLED BACK] Order aborted: " + e.getMessage());
            System.out.println("No inventory levels were modified.");
        }
    }

    private static void displayOrderHistory() throws Exception {
        List<Order> orders = orderDAO.getAllOrders();
        System.out.println("\n=== ORDER HISTORY ===");
        if (orders.isEmpty()) {
            System.out.println("No orders recorded yet.");
            return;
        }
        System.out.printf("%-8s | %-20s | %-22s | %-10s | %-6s | %-12s%n",
                "OrderID", "Customer", "Date", "Status", "Units", "Total (Rs)");
        System.out.println("-".repeat(90));
        for (Order o : orders) {
            System.out.printf("%-8d | %-20s | %-22s | %-10s | %-6d | %-12.2f%n",
                    o.getOrderId(), o.getCustomerName(), o.getOrderDate().toString(),
                    o.getStatus(), o.getItemCount(), o.getTotalAmount());
        }
    }

    private static void displayAnalyticsReport() throws Exception {
        displayProducts(productDAO.getLowStockProducts(), "LOW-STOCK REORDER ALERTS");

        System.out.println("\n=== TOP SELLING PRODUCTS (SQL JOIN & GROUP BY) ===");
        List<String> topProducts = orderDAO.getTopSellingReport();
        if (topProducts.isEmpty()) {
            System.out.println("No completed sales data yet. Place an order (Option 5) first!");
        } else {
            topProducts.forEach(System.out::println);
        }
    }

    private static void exportReport() throws Exception {
        String fileName = "inventory_report.csv";
        orderService.exportInventoryCSV(fileName);
        System.out.println("[SUCCESS] Exported live inventory report to " + fileName);
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid decimal number.");
            }
        }
    }
}
