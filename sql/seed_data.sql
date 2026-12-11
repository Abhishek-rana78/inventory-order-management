USE inventory_db;

INSERT INTO categories (name, description) VALUES
('Electronics', 'Laptops, monitors, and core computing hardware'),
('Peripherals', 'Keyboards, mice, webcams, and audio gear'),
('Accessories', 'Cables, hubs, stands, and storage drives');

INSERT INTO products (sku, name, category_id, unit_price, stock_qty, reorder_level) VALUES
('ELEC-101', '27-Inch IPS Monitor', 1, 18500.00, 14, 5),
('ELEC-102', '1TB NVMe External SSD', 1, 7499.00, 4, 5),
('PERI-201', 'Mechanical Gaming Keyboard', 2, 3299.00, 22, 8),
('PERI-202', 'Wireless Ergonomic Mouse', 2, 1499.00, 30, 10),
('PERI-203', '1080p HD Webcam', 2, 2499.00, 3, 5),
('ACCS-301', '7-in-1 USB-C Hub', 3, 1999.00, 18, 6);