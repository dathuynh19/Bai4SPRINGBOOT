INSERT INTO category (id, name) VALUES (1, 'Programming');
INSERT INTO category (id, name) VALUES (2, 'Fiction');
INSERT INTO category (id, name) VALUES (3, 'Science');

INSERT INTO book (id, title, author, price, category_id) VALUES (1, 'Clean Code', 'Robert C. Martin', 29.99, 1);
INSERT INTO book (id, title, author, price, category_id) VALUES (2, 'The Hobbit', 'J.R.R. Tolkien', 19.99, 2);
INSERT INTO book (id, title, author, price, category_id) VALUES (3, 'A Brief History of Time', 'Stephen Hawking', 24.99, 3);

-- Insert roles into role table
INSERT INTO role (id, name) VALUES (1, 'ADMIN');
INSERT INTO role (id, name) VALUES (2, 'USER');

-- Insert test users
-- Password: 123456 (bcrypt encoded: $2a$10$I3YQKnkcLJ2V8hi/ZumPEe0FfJ8IuVB3hVWflA4ce0Y.gNpbMxdm.)
INSERT INTO user (username, email, phone, password, provider) VALUES ('admin', 'admin@hutech.edu.vn', '0123456789', '$2a$10$I3YQKnkcLJ2V8hi/ZumPEe0FfJ8IuVB3hVWflA4ce0Y.gNpbMxdm.', 'LOCAL');
INSERT INTO user (username, email, phone, password, provider) VALUES ('user', 'user@hutech.edu.vn', '0987654321', '$2a$10$I3YQKnkcLJ2V8hi/ZumPEe0FfJ8IuVB3hVWflA4ce0Y.gNpbMxdm.', 'LOCAL');

-- Assign roles to users
INSERT INTO user_role (user_id, role_id) VALUES (1, 1);
INSERT INTO user_role (user_id, role_id) VALUES (2, 2);

-- Insert sample promotions
INSERT INTO promotions (code, description, discount_type, discount_value, min_order_amount, max_uses, current_uses, start_date, end_date, is_active) VALUES ('SAVE10', 'Save 10% on orders over 50 VND', 'PERCENTAGE', 10, 50, NULL, 0, CURRENT_TIMESTAMP, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 30 DAY), 1);

INSERT INTO promotions (code, description, discount_type, discount_value, min_order_amount, max_uses, current_uses, start_date, end_date, is_active) VALUES ('SAVE20', 'Save 20% on orders over 100 VND', 'PERCENTAGE', 20, 100, NULL, 0, CURRENT_TIMESTAMP, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 30 DAY), 1);

INSERT INTO promotions (code, description, discount_type, discount_value, min_order_amount, max_uses, current_uses, start_date, end_date, is_active) VALUES ('FLAT15', 'Flat 15 VND discount', 'FIXED_AMOUNT', 15, 50, 100, 0, CURRENT_TIMESTAMP, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 30 DAY), 1);

INSERT INTO promotions (code, description, discount_type, discount_value, min_order_amount, max_uses, current_uses, start_date, end_date, is_active) VALUES ('WELCOME5', 'Welcome promotion 5% off', 'PERCENTAGE', 5, 0, 1000, 0, CURRENT_TIMESTAMP, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 60 DAY), 1);

INSERT INTO invoices (id, invoice_date, total, user_id, promotion_code, discount_amount, final_total, payment_status) VALUES (1, CURRENT_TIMESTAMP, 100, 2, NULL, 0, 100, 'COMPLETED');

INSERT INTO invoices (id, invoice_date, total, user_id, promotion_code, discount_amount, final_total, payment_status) VALUES (2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 7 DAY), 150, 2, 'SAVE10', 15, 135, 'COMPLETED');

INSERT INTO invoices (id, invoice_date, total, user_id, promotion_code, discount_amount, final_total, payment_status) VALUES (3, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 14 DAY), 200, 2, 'FLAT15', 15, 185, 'COMPLETED');

