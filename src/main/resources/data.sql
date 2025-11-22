


INSERT INTO users (nombre, email, password, rol, estado, creation_date)
VALUES ('Admin Mangelos', 'admin@mangelos.com', '$2a$10$T.XeKG.Qh3.t9kDrpFFg.uKSx.jTxw/xH7G/4f/9Z4UllGgzuRNyS', 'super-admin', 'activo', NOW())
ON DUPLICATE KEY UPDATE nombre = nombre;


INSERT INTO users (nombre, email, password, rol, estado, creation_date)
VALUES ('Matías Mercado', 'matias.mercado@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'cliente', 'activo', NOW())
ON DUPLICATE KEY UPDATE nombre = nombre;


--  INSERTAR PRODUCTOS

-- Categoria: Componentes PC
INSERT INTO products (name, description, price, stock, category, image_url, status, creation_date) VALUES
('Procesador AMD Ryzen 5 5600X', 'CPU AMD Ryzen 5, 6 nucleos, 12 hilos, Socket AM4', 150000, 50, 'Componentes PC', 'https://content.app-sources.com/s/06812195814293589/uploads/Productos_tienda/2075-0642735.png?format=webp', 'activo', NOW()),
('Tarjeta Grafica Nvidia RTX 3060 12GB', 'GPU Nvidia GeForce RTX 3060 12GB GDDR6', 350000, 20, 'Componentes PC', 'https://media.solotodo.com/media/products/1368899_picture_1674048076.png', 'activo', NOW()),
('Memoria RAM Corsair Vengeance LPX 16GB (2x8GB) DDR4 3200MHz', 'Kit de memoria RAM DDR4 de alto rendimiento, color negro', 65000, 100, 'Componentes PC', 'https://www.invidcomputers.com/images/000000000041193011770Corsair-Memoria-DDR4-Kit-Vengeance-RGB-PRO-1.png', 'activo', NOW()),
('SSD NVMe Crucial P3 1TB', 'Disco de estado solido NVMe M.2 Gen3, hasta 3500MB/s lectura', 80000, 75, 'Componentes PC', 'https://store.webredes.cl/7635-large_default/nvme-crucial-p3-1000gb-3d-nand-pcie-m2-gen3-3500-mb-s-read-3000-mb-s-write.jpg', 'activo', NOW());

-- Categoria: Perifericos
INSERT INTO products (name, description, price, stock, category, image_url, status, creation_date) VALUES
('Teclado Mecanico Redragon K552 Kumara RGB', 'Teclado TKL (sin pad numerico) con switches Outemu Red e iluminacion RGB', 55000, 60, 'Perifericos', 'https://media.solotodo.com/media/products/754633_picture_1528247905.png', 'activo', NOW()),
('Mouse Gamer Logitech G502 HERO', 'Mouse optico cableado con sensor HERO 25K y pesos ajustables', 45000, 80, 'Perifericos', 'https://cdnx.jumpseller.com/gtigx1/image/19900405/resize/640/640?1634678226', 'activo', NOW()),
('Monitor Curvo Samsung Odyssey G5 27" QHD 144Hz', 'Monitor curvo VA 1000R, 2560x1440, 1ms, FreeSync Premium', 280000, 15, 'Perifericos', 'https://media.spdigital.cl/thumbnails/products/ikd6b_vb_4da8a005_thumbnail_4096.png', 'activo', NOW());

-- Categoria: Laptops
INSERT INTO products (name, description, price, stock, category, image_url, status, creation_date) VALUES
('Laptop Gamer Acer Nitro 5 AN515-57', 'Intel Core i5-11400H, RTX 3050, 16GB RAM, 512GB SSD, 15.6" FHD 144Hz', 750000, 10, 'Laptops', 'https://media.solotodo.com/media/products/1537957_picture_1644066494.png', 'activo', NOW()),
('Apple MacBook Air M2 Chip (2022)', 'Chip M2, CPU 8 nucleos, GPU 8 nucleos, 8GB RAM, 256GB SSD, Pantalla Liquid Retina 13.6"', 1100000, 5, 'Laptops', 'https://photos5.appleinsider.com/price_guide/macbook-air-m2-midnight-pp-header.png', 'activo', NOW()),
('Laptop Lenovo ThinkPad E14 Gen 4', 'Intel Core i7-1255U, 16GB RAM, 1TB SSD NVMe, 14" FHD IPS', 900000, 25, 'Laptops', 'https://diparco.com/wp-content/uploads/2024/01/THINKPAD-E14-GEN-4-INTEL.webp', 'activo', NOW());

-- Categoria: Audio
INSERT INTO products (name, description, price, stock, category, image_url, status, creation_date) VALUES
('Audifonos Gamer HyperX Cloud II', 'Audifonos over-ear con sonido envolvente 7.1 virtual, microfono desmontable', 70000, 40, 'Audio', 'https://media.spdigital.cl/thumbnails/products/4uskcpud_85117974_thumbnail_512.png', 'activo', NOW()),
('Parlante Bluetooth JBL Flip 6 Negro', 'Parlante portatil con sonido potente, resistente al agua y polvo IP67', 95000, 30, 'Audio', 'https://volmart.cl/wp-content/uploads/2025/04/3_JBL_FLIP6_FRONT_BLACK_29509_x2.png', 'activo', NOW()),
('Microfono USB Blue Yeti Negro', 'Microfono condensador USB con multiples patrones polares', 110000, 18, 'Audio', 'https://cdnx.jumpseller.com/killstore/image/47388330/resize/610/610?1718121120', 'activo', NOW());

-- Categoria: Accesorios
INSERT INTO products (name, description, price, stock, category, image_url, status, creation_date) VALUES
('Webcam Logitech C920s Pro HD', 'Camara web Full HD 1080p con tapa de privacidad y correccion de iluminacion', 60000, 55, 'Accesorios', 'https://www.alcaplus.cl/media/2020/08/Logitech-Webcam-C920S-Pro-HD2-pdp.png', 'activo', NOW()),
('Mousepad Gamer Razer Goliathus Extended Chroma', 'Alfombrilla RGB extra grande (920x294mm) optimizada para velocidad y control', 48000, 4, 'Accesorios', 'https://dl.razerzone.com/src2/eeimages/1395/1395_goliathusextended.png', 'activo', NOW());