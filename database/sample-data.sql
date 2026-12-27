-- Run once after schema.sql in a fresh demo database.
-- Prices, stock levels, descriptions and features are illustrative.
START TRANSACTION;

INSERT INTO category (category_id, category_name, description) VALUES
  (1, 'Electronics', 'Headphones, laptops and phones'),
  (2, 'Fashion', 'Beauty products, clothing and shoes'),
  (3, 'Home Appliances', 'Kitchen, laundry and household appliances');

INSERT INTO product
  (product_id, product_name, price, stock_quantity, product_image, category_id,
   product_description, product_details, availability, product_features)
VALUES
  (101, 'Wireless HeadPhones', 1799.00, 21, '/Images/electronics/headphone (1).jpg', 1, 'Lightweight wireless headphones for commuting.', 'Lightweight wireless headphones for commuting. Padded ear cups.', 'In Stock', 'Padded ear cups'),
  (102, 'Wireless Headphones', 2499.00, 0, '/Images/electronics/headphone (2).jpg', 1, 'Over-ear headphones for long listening sessions.', 'Over-ear headphones for long listening sessions. Adjustable headband.', 'Out of Stock', 'Adjustable headband'),
  (103, 'Wireless HeadPhones', 1999.00, 6, '/Images/electronics/headphone (3).jpg', 1, 'Wireless headphones for calls and music.', 'Wireless headphones for calls and music. Built-in microphone.', 'In Stock', 'Built-in microphone'),
  (104, 'Wireless Headphones', 3299.00, 7, '/Images/electronics/headphone (4).jpg', 1, 'Foldable headphones for travel.', 'Foldable headphones for travel. Folding hinges.', 'In Stock', 'Folding hinges'),
  (105, 'Laptop', 45990.00, 8, '/Images/electronics/laptop (1).jpg', 1, 'Everyday laptop for coursework and browsing.', 'Everyday laptop for coursework and browsing. 8 GB RAM.', 'In Stock', '8 GB RAM'),
  (106, 'Laptop', 52990.00, 9, '/Images/electronics/laptop (2).jpg', 1, 'Portable laptop for presentations and meetings.', 'Portable laptop for presentations and meetings. 14-inch screen.', 'In Stock', '14-inch screen'),
  (107, 'Laptop', 61990.00, 10, '/Images/electronics/laptop (3).jpg', 1, 'Laptop for coding and multitasking.', 'Laptop for coding and multitasking. 16 GB RAM.', 'In Stock', '16 GB RAM'),
  (108, 'Laptop', 68990.00, 0, '/Images/electronics/laptop (4).jpg', 1, 'Wide-screen laptop for home study.', 'Wide-screen laptop for home study. 15.6-inch screen.', 'Out of Stock', '15.6-inch screen'),
  (109, 'Laptop', 74990.00, 12, '/Images/electronics/laptop (5).jpg', 1, 'Work laptop with room for large projects.', 'Work laptop with room for large projects. 1 TB SSD.', 'In Stock', '1 TB SSD'),
  (110, 'Laptop', 84990.00, 0, '/Images/electronics/laptop (6).jpg', 1, 'Performance laptop for creative work.', 'Performance laptop for creative work. Dedicated graphics.', 'Out of Stock', 'Dedicated graphics'),
  (111, 'Phone', 12999.00, 14, '/Images/electronics/phone (1).jpg', 1, 'Everyday smartphone for messaging and calls.', 'Everyday smartphone for messaging and calls. 64 GB storage.', 'In Stock', '64 GB storage'),
  (112, 'Phone', 15999.00, 15, '/Images/electronics/phone (2).jpg', 1, 'Dual SIM smartphone for work and travel.', 'Dual SIM smartphone for work and travel. Dual SIM.', 'In Stock', 'Dual SIM'),
  (113, 'Phone', 18999.00, 16, '/Images/electronics/phone (3).jpg', 1, 'Smartphone with extra space for photos.', 'Smartphone with extra space for photos. 128 GB storage.', 'In Stock', '128 GB storage'),
  (114, 'Phone', 22999.00, 17, '/Images/electronics/phone (4).jpg', 1, 'Smartphone for watching videos on the go.', 'Smartphone for watching videos on the go. OLED display.', 'In Stock', 'OLED display'),
  (115, 'Phone', 27999.00, 18, '/Images/electronics/phone (5).jpg', 1, 'Smartphone for travel photography.', 'Smartphone for travel photography. Wide-angle camera.', 'In Stock', 'Wide-angle camera'),
  (116, 'Phone', 32999.00, 19, '/Images/electronics/phone (6).jpg', 1, 'Smartphone with space for offline media.', 'Smartphone with space for offline media. 256 GB storage.', 'In Stock', '256 GB storage'),
  (201, 'Stylish Lipstick', 499.00, 19, '/Images/fashion/beauty (1).jpg', 2, 'Lip colour for everyday wear.', 'Lip colour for everyday wear. Satin finish.', 'In Stock', 'Satin finish'),
  (202, 'Sunscreen Lotion', 599.00, 20, '/Images/fashion/beauty (2).jpg', 2, 'Travel-size lotion for a daily skincare routine.', 'Travel-size lotion for a daily skincare routine. 100 ml bottle.', 'In Stock', '100 ml bottle'),
  (203, 'Beauty Makeup Kit', 1499.00, 21, '/Images/fashion/beauty (3).jpg', 2, 'A compact selection of makeup essentials.', 'A compact selection of makeup essentials. Portable case.', 'In Stock', 'Portable case'),
  (204, 'Premium Face Cream', 899.00, 0, '/Images/fashion/beauty (4).jpg', 2, 'Face cream for a daily skincare routine.', 'Face cream for a daily skincare routine. 50 ml jar.', 'Out of Stock', '50 ml jar'),
  (205, 'Makeup Brush Set', 799.00, 6, '/Images/fashion/beauty (5).jpg', 2, 'Brushes for powder and blending.', 'Brushes for powder and blending. Five-piece set.', 'In Stock', 'Five-piece set'),
  (206, 'Luxury Beauty Product', 1199.00, 0, '/Images/fashion/beauty (6).jpg', 2, 'Beauty accessory for a dressing table.', 'Beauty accessory for a dressing table. Gift packaging.', 'Out of Stock', 'Gift packaging'),
  (207, 'Classic Men''s Shirt', 999.00, 8, '/Images/fashion/men (1).jpg', 2, 'Button-front shirt for office wear.', 'Button-front shirt for office wear. Regular fit.', 'In Stock', 'Regular fit'),
  (208, 'Men''s Casual Outfit', 1499.00, 9, '/Images/fashion/men (2).jpg', 2, 'A relaxed outfit for weekends.', 'A relaxed outfit for weekends. Easy-care fabric.', 'In Stock', 'Easy-care fabric'),
  (209, 'Men''s Premium Jacket', 2499.00, 0, '/Images/fashion/men (3).jpg', 2, 'Outer layer for cooler evenings.', 'Outer layer for cooler evenings. Side pockets.', 'Out of Stock', 'Side pockets'),
  (210, 'Men''s Formal Wear', 2799.00, 11, '/Images/fashion/men (4).jpg', 2, 'Tailored clothing for formal occasions.', 'Tailored clothing for formal occasions. Structured fit.', 'In Stock', 'Structured fit'),
  (211, 'Men''s Casual T-Shirt', 599.00, 12, '/Images/fashion/men (5).jpg', 2, 'Everyday tee for warm weather.', 'Everyday tee for warm weather. Short sleeves.', 'In Stock', 'Short sleeves'),
  (212, 'Men''s Fashion Outfit', 1799.00, 0, '/Images/fashion/men (6).jpg', 2, 'Coordinated outfit for casual outings.', 'Coordinated outfit for casual outings. Regular fit.', 'Out of Stock', 'Regular fit'),
  (213, 'Classic Casual Shoes', 1299.00, 14, '/Images/fashion/shoes (1).jpg', 2, 'Everyday shoes for casual outings.', 'Everyday shoes for casual outings. Flexible sole.', 'In Stock', 'Flexible sole'),
  (214, 'Stylish Fashion Shoes', 1599.00, 15, '/Images/fashion/shoes (2).jpg', 2, 'Casual shoes for weekend wear.', 'Casual shoes for weekend wear. Textured outsole.', 'In Stock', 'Textured outsole'),
  (215, 'Premium Sports Shoes', 2399.00, 0, '/Images/fashion/shoes (3).jpg', 2, 'Sports shoes for light training.', 'Sports shoes for light training. Cushioned footbed.', 'Out of Stock', 'Cushioned footbed'),
  (216, 'Elegant Women''s Shoes', 1899.00, 17, '/Images/fashion/shoes (4).jpg', 2, 'Dress shoes for special occasions.', 'Dress shoes for special occasions. Smooth finish.', 'In Stock', 'Smooth finish'),
  (217, 'Comfort Walking Shoes', 1499.00, 18, '/Images/fashion/shoes (5).jpg', 2, 'Light shoes for daily walks.', 'Light shoes for daily walks. Padded lining.', 'In Stock', 'Padded lining'),
  (218, 'Premium Fashion Footwear', 2199.00, 0, '/Images/fashion/shoes (6).jpg', 2, 'Footwear for evening occasions.', 'Footwear for evening occasions. Durable sole.', 'Out of Stock', 'Durable sole'),
  (219, 'Women''s Stylish Dress', 1699.00, 20, '/Images/fashion/women (1).jpg', 2, 'A dress for daytime outings.', 'A dress for daytime outings. Soft fabric.', 'In Stock', 'Soft fabric'),
  (220, 'Women''s Casual Wear', 999.00, 21, '/Images/fashion/women (2).jpg', 2, 'Comfortable clothing for everyday wear.', 'Comfortable clothing for everyday wear. Relaxed fit.', 'In Stock', 'Relaxed fit'),
  (221, 'Women''s Fashion Outfit', 1899.00, 0, '/Images/fashion/women (3).jpg', 2, 'A coordinated look for weekends.', 'A coordinated look for weekends. Lightweight fabric.', 'Out of Stock', 'Lightweight fabric'),
  (222, 'Women''s Elegant Wear', 2299.00, 6, '/Images/fashion/women (4).jpg', 2, 'Occasion wear for celebrations.', 'Occasion wear for celebrations. Flowing silhouette.', 'In Stock', 'Flowing silhouette'),
  (223, 'Women''s Trendy Outfit', 1599.00, 7, '/Images/fashion/women (5).jpg', 2, 'An everyday outfit for casual plans.', 'An everyday outfit for casual plans. Easy-care fabric.', 'In Stock', 'Easy-care fabric'),
  (224, 'Women''s Premium Fashion Wear', 2599.00, 0, '/Images/fashion/women (6).jpg', 2, 'Dressy outfit for special occasions.', 'Dressy outfit for special occasions. Detailed finish.', 'Out of Stock', 'Detailed finish'),
  (301, 'Pressure Cooker', 2199.00, 17, '/Images/home/home (1).jpg', 3, 'Stovetop cooker for family meals.', 'Stovetop cooker for family meals. 5 litre capacity.', 'In Stock', '5 litre capacity'),
  (302, 'Steel Vegetable Maker', 899.00, 18, '/Images/home/home (2).jpg', 3, 'Kitchen tool for vegetable preparation.', 'Kitchen tool for vegetable preparation. Steel body.', 'In Stock', 'Steel body'),
  (303, 'Wall Clock', 799.00, 19, '/Images/home/home (3).jpg', 3, 'Wall clock for a kitchen or living room.', 'Wall clock for a kitchen or living room. Battery operated.', 'In Stock', 'Battery operated'),
  (304, 'Ironing Machine', 1299.00, 0, '/Images/home/home (4).jpg', 3, 'Clothes iron for everyday garments.', 'Clothes iron for everyday garments. Adjustable heat.', 'Out of Stock', 'Adjustable heat'),
  (305, 'Freezer Refrigerator', 18990.00, 21, '/Images/home/home (5).jpg', 3, 'Refrigerator with a freezer compartment.', 'Refrigerator with a freezer compartment. 190 litre capacity.', 'In Stock', '190 litre capacity'),
  (306, 'Double Door Refrigerator', 28990.00, 5, '/Images/home/home (6).jpg', 3, 'Separate cooling and freezing compartments.', 'Separate cooling and freezing compartments. 260 litre capacity.', 'In Stock', '260 litre capacity'),
  (307, 'Front Load Washing Machine', 32990.00, 6, '/Images/home/home (7).jpg', 3, 'Front loader for regular laundry.', 'Front loader for regular laundry. 7 kg capacity.', 'In Stock', '7 kg capacity'),
  (308, 'Front Load Washing Machine', 38990.00, 0, '/Images/home/home (8).jpg', 3, 'Front loader for larger laundry loads.', 'Front loader for larger laundry loads. 8 kg capacity.', 'Out of Stock', '8 kg capacity'),
  (309, 'Smart LED TV', 26990.00, 8, '/Images/home/home (9).jpg', 3, 'Smart television for home entertainment.', 'Smart television for home entertainment. 43-inch screen.', 'In Stock', '43-inch screen'),
  (310, 'Vegetable Chopper', 499.00, 9, '/Images/home/home (10).jpg', 3, 'Manual chopper for quick meal preparation.', 'Manual chopper for quick meal preparation. Pull cord.', 'In Stock', 'Pull cord'),
  (311, 'Roti Dough Maker', 1299.00, 0, '/Images/home/home (11).jpg', 3, 'Kitchen tool for mixing dough.', 'Kitchen tool for mixing dough. Manual operation.', 'Out of Stock', 'Manual operation'),
  (312, 'Toaster', 1599.00, 11, '/Images/home/home (12).jpg', 3, 'Countertop toaster for breakfast.', 'Countertop toaster for breakfast. Two slots.', 'In Stock', 'Two slots');

COMMIT;
