-- EZCart dummy data for local PostgreSQL development
-- Demo passwords:
-- admin@ezcart.com / Admin@123
-- customer users / Customer@123

INSERT INTO roles (id, name, description) VALUES
(1, 'ADMIN', 'Can manage products, orders, payments, and reports'),
(2, 'CUSTOMER', 'Can browse products, place orders, and manage cart')
ON CONFLICT (name) DO NOTHING;

INSERT INTO users (id, username, password, email, first_name, last_name, telephone, role, created_at) VALUES
(1, 'admin', 'admin123', 'admin@ezcart.com', 'Admin', 'User', '+91-9000000001', 'ADMIN', now()),
(2, 'pranav', 'password123', 'pranav@example.com', 'Pranav', 'Mishra', '+91-9000000002', 'CUSTOMER', now()),
(3, 'shruvi', 'password123', 'shruvi@example.com', 'Shruvi', 'Shah', '+91-9000000003', 'CUSTOMER', now()),
(4, 'demo', 'password123', 'demo@ezcart.com', 'Demo', 'Customer', '+91-9000000004', 'CUSTOMER', now())
ON CONFLICT (username) DO NOTHING;

INSERT INTO addresses (id, user_id, label, line1, line2, city, state, postal_code, country, is_default) VALUES
(1, 2, 'Home', '120 MG Road', 'Apt 804', 'Mumbai', 'Maharashtra', '400001', 'India', true),
(2, 3, 'Home', '56 Linking Road', 'Bandra West', 'Mumbai', 'Maharashtra', '400050', 'India', true),
(3, 4, 'Office', '22 Tech Park Road', 'Phase 2', 'Bengaluru', 'Karnataka', '560037', 'India', true)
ON CONFLICT DO NOTHING;

INSERT INTO product_categories (id, name, description, created_at) VALUES
(1, 'Mobile', 'Smartphones and mobile devices', now()),
(2, 'Tablet', 'Tablets and portable screens', now()),
(3, 'Laptop', 'Personal and professional laptops', now()),
(4, 'Monitor', 'Displays and monitors', now()),
(5, 'Accessories', 'Keyboards, mice, hubs, and cases', now()),
(6, 'Audio', 'Headphones, earbuds, and speakers', now()),
(7, 'Gaming', 'Gaming peripherals and gear', now())
ON CONFLICT (name) DO NOTHING;

INSERT INTO product_inventory (id, quantity, reserved_quantity, warehouse_location, created_at) VALUES
(1, 100, 5, 'Mumbai-WH-A1', now()),
(2, 50, 2, 'Mumbai-WH-A1', now()),
(3, 35, 1, 'Pune-WH-B2', now()),
(4, 75, 6, 'Bengaluru-WH-C3', now()),
(5, 120, 10, 'Mumbai-WH-A2', now()),
(6, 40, 4, 'Delhi-WH-D1', now()),
(7, 60, 7, 'Bengaluru-WH-C2', now()),
(8, 90, 8, 'Mumbai-WH-A3', now()),
(9, 28, 3, 'Pune-WH-B1', now()),
(10, 150, 12, 'Delhi-WH-D2', now())
ON CONFLICT DO NOTHING;

INSERT INTO products (id, name, description, category_id, inventory_id, price, brand, sku, rating, active, created_at) VALUES
(1, 'iPhone 15', 'Apple flagship smartphone with A16 Bionic chip and advanced camera system.', 1, 1, 79999.00, 'Apple', 'MOB-APL-IP15', 4.8, true, now()),
(2, 'Samsung Galaxy Tab S9', 'Premium Android tablet with AMOLED display and S-Pen support.', 2, 2, 64999.00, 'Samsung', 'TAB-SAM-S9', 4.6, true, now()),
(3, 'MacBook Air M3', 'Lightweight laptop with Apple Silicon, long battery life, and Retina display.', 3, 3, 114999.00, 'Apple', 'LAP-APL-MBA-M3', 4.9, true, now()),
(4, 'Dell UltraSharp 27 Monitor', '27-inch QHD productivity monitor with USB-C connectivity.', 4, 4, 28999.00, 'Dell', 'MON-DEL-U2724', 4.5, true, now()),
(5, 'Logitech MX Master 3S', 'Ergonomic wireless mouse for productivity workflows.', 5, 5, 8999.00, 'Logitech', 'ACC-LOG-MX3S', 4.7, true, now()),
(6, 'Sony WH-1000XM5', 'Wireless noise cancelling headphones with premium audio quality.', 6, 6, 29999.00, 'Sony', 'AUD-SON-WHXM5', 4.8, true, now()),
(7, 'Keychron K2 Mechanical Keyboard', 'Hot-swappable compact mechanical keyboard with RGB backlight.', 5, 7, 7499.00, 'Keychron', 'ACC-KEY-K2', 4.4, true, now()),
(8, 'Razer DeathAdder V3', 'Lightweight wired gaming mouse with high precision optical sensor.', 7, 8, 5999.00, 'Razer', 'GAM-RAZ-DAV3', 4.5, true, now()),
(9, 'Dell XPS 13', 'Premium ultrabook with slim design and high-resolution display.', 3, 9, 124999.00, 'Dell', 'LAP-DEL-XPS13', 4.6, true, now()),
(10, 'Anker USB-C Hub 7-in-1', 'Portable USB-C adapter with HDMI, USB, SD card, and power delivery.', 5, 10, 3499.00, 'Anker', 'ACC-ANK-HUB7', 4.3, true, now())
ON CONFLICT (sku) DO NOTHING;

INSERT INTO product_images (product_id, image_url, alt_text, sort_order) VALUES
(1, 'https://images.unsplash.com/photo-1592750475338-74b7b21085ab', 'iPhone 15 product image', 1),
(2, 'https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0', 'Samsung tablet product image', 1),
(3, 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8', 'MacBook Air product image', 1),
(4, 'https://images.unsplash.com/photo-1527443224154-c4a3942d3acf', 'Dell monitor product image', 1),
(5, 'https://images.unsplash.com/photo-1527864550417-7fd91fc51a46', 'Logitech mouse product image', 1),
(6, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e', 'Sony headphones product image', 1),
(7, 'https://images.unsplash.com/photo-1587829741301-dc798b83add3', 'Mechanical keyboard product image', 1),
(8, 'https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7', 'Gaming mouse product image', 1),
(9, 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853', 'Dell XPS product image', 1),
(10, 'https://images.unsplash.com/photo-1625842268584-8f3296236761', 'USB-C hub product image', 1);

INSERT INTO carts (id, user_id, status, created_at) VALUES
(1, 2, 'ACTIVE', now()),
(2, 3, 'ACTIVE', now()),
(3, 4, 'ACTIVE', now())
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO cart_items (cart_id, product_id, quantity, unit_price) VALUES
(1, 1, 1, 79999.00),
(1, 5, 1, 8999.00),
(2, 6, 1, 29999.00),
(3, 7, 2, 7499.00)
ON CONFLICT (cart_id, product_id) DO NOTHING;

INSERT INTO orders (id, user_id, total, status, payment_status, razorpay_order_id, shipping_address_id, created_at) VALUES
(1, 2, 88998.00, 'ACCEPTED', 'PAID', 'order_demo_001', 1, now() - interval '4 days'),
(2, 3, 29999.00, 'PLACED', 'PAID', 'order_demo_002', 2, now() - interval '2 days'),
(3, 4, 14998.00, 'CANCELLED', 'UNPAID', 'order_demo_003', 3, now() - interval '1 day')
ON CONFLICT (id) DO NOTHING;

INSERT INTO order_items (order_id, product_id, quantity, unit_price, created_at) VALUES
(1, 1, 1, 79999.00, now() - interval '4 days'),
(1, 5, 1, 8999.00, now() - interval '4 days'),
(2, 6, 1, 29999.00, now() - interval '2 days'),
(3, 7, 2, 7499.00, now() - interval '1 day');

INSERT INTO payments (order_id, provider, provider_order_id, provider_payment_id, amount, currency, status, verified, created_at) VALUES
(1, 'RAZORPAY', 'order_demo_001', 'pay_demo_001', 88998.00, 'INR', 'CAPTURED', true, now() - interval '4 days'),
(2, 'RAZORPAY', 'order_demo_002', 'pay_demo_002', 29999.00, 'INR', 'CAPTURED', true, now() - interval '2 days'),
(3, 'RAZORPAY', 'order_demo_003', null, 14998.00, 'INR', 'FAILED', false, now() - interval '1 day')
ON CONFLICT (order_id) DO NOTHING;

INSERT INTO payment_transactions (payment_id, event_type, gateway_payload, signature_valid, created_at) VALUES
(1, 'payment.captured', '{"source":"seed","status":"captured"}'::jsonb, true, now() - interval '4 days'),
(2, 'payment.captured', '{"source":"seed","status":"captured"}'::jsonb, true, now() - interval '2 days'),
(3, 'payment.failed', '{"source":"seed","status":"failed"}'::jsonb, false, now() - interval '1 day');

INSERT INTO wishlists (id, user_id, created_at) VALUES
(1, 2, now()),
(2, 3, now())
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO wishlist_items (wishlist_id, product_id) VALUES
(1, 3),
(1, 6),
(2, 1),
(2, 9)
ON CONFLICT (wishlist_id, product_id) DO NOTHING;

INSERT INTO reviews (user_id, product_id, rating, comment) VALUES
(2, 1, 5, 'Smooth checkout and excellent product quality.'),
(2, 5, 4, 'Very comfortable for daily work.'),
(3, 6, 5, 'Noise cancellation is excellent.'),
(4, 7, 4, 'Great keyboard for the price.')
ON CONFLICT (user_id, product_id) DO NOTHING;

INSERT INTO audit_events (actor_user_id, event_type, entity_type, entity_id, metadata) VALUES
(1, 'PRODUCT_CREATED', 'PRODUCT', 1, '{"source":"seed"}'::jsonb),
(1, 'ORDER_STATUS_UPDATED', 'ORDER', 1, '{"from":"PLACED","to":"ACCEPTED"}'::jsonb),
(2, 'ORDER_PLACED', 'ORDER', 1, '{"payment":"RAZORPAY"}'::jsonb);

SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('product_categories_id_seq', (SELECT MAX(id) FROM product_categories));
SELECT setval('product_inventory_id_seq', (SELECT MAX(id) FROM product_inventory));
SELECT setval('products_id_seq', (SELECT MAX(id) FROM products));
SELECT setval('orders_id_seq', (SELECT MAX(id) FROM orders));
