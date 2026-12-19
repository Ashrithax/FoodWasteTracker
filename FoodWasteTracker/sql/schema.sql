-- Smart Stock & Food Waste Tracker (MySQL 8 / MariaDB)
CREATE DATABASE IF NOT EXISTS foodwaste_db CHARACTER SET utf8mb4;
USE foodwaste_db;

DROP TABLE IF EXISTS usage_logs;
DROP TABLE IF EXISTS batches;
DROP TABLE IF EXISTS suppliers;
DROP TABLE IF EXISTS ingredients;

CREATE TABLE ingredients (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL UNIQUE,
    unit       VARCHAR(20)  NOT NULL,
    min_stock  DECIMAL(12,2) NOT NULL DEFAULT 0
);

CREATE TABLE suppliers (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    name   VARCHAR(100) NOT NULL,
    phone  VARCHAR(30)
);

CREATE TABLE batches (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    ingredient_id  INT NOT NULL,
    supplier_id    INT NULL,
    qty_remaining  DECIMAL(12,2) NOT NULL,
    unit_cost      DECIMAL(12,2) NOT NULL,
    expiry_date    DATE NOT NULL,
    received_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_batch_ing FOREIGN KEY (ingredient_id) REFERENCES ingredients(id),
    CONSTRAINT fk_batch_sup FOREIGN KEY (supplier_id)   REFERENCES suppliers(id) ON DELETE SET NULL,
    INDEX idx_fefo (ingredient_id, expiry_date)
);

CREATE TABLE usage_logs (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id   INT NOT NULL,
    qty_used   DECIMAL(12,2) NOT NULL,
    unit_cost  DECIMAL(12,2) NOT NULL,          -- snapshot harga saat dipakai/dibuang
    reason     ENUM('COOKING','WASTE','DONATED') NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_log_batch FOREIGN KEY (batch_id) REFERENCES batches(id)
);

-- ===== DATA CONTOH (tanggal relatif terhadap hari ini) =====
INSERT INTO ingredients(name, unit, min_stock) VALUES
 ('Beras','kg',10), ('Ayam','kg',5), ('Susu','liter',5),
 ('Tomat','kg',3), ('Bawang Merah','kg',2), ('Tahu','pcs',20);

INSERT INTO suppliers(name, phone) VALUES
 ('UD Maju Jaya','0812-1111-2222'), ('Toko Sembako Barokah','0813-3333-4444'), ('Pasar Tani Segar','0857-5555-6666');

INSERT INTO batches(ingredient_id, supplier_id, qty_remaining, unit_cost, expiry_date) VALUES
 (2,1, 8,   38000, DATE_ADD(CURDATE(), INTERVAL 1 DAY)),    -- 1 Ayam, hampir expired
 (2,1, 10,  38000, DATE_ADD(CURDATE(), INTERVAL 5 DAY)),    -- 2 Ayam
 (3,2, 6,   18000, DATE_ADD(CURDATE(), INTERVAL 2 DAY)),    -- 3 Susu
 (4,3, 4,   12000, DATE_ADD(CURDATE(), INTERVAL -1 DAY)),   -- 4 Tomat SUDAH expired
 (6,3, 30,  1500,  DATE_ADD(CURDATE(), INTERVAL 3 DAY)),    -- 5 Tahu
 (1,2, 25,  14000, DATE_ADD(CURDATE(), INTERVAL 180 DAY)),  -- 6 Beras
 (4,3, 5,   12000, DATE_ADD(CURDATE(), INTERVAL 4 DAY)),    -- 7 Tomat
 (5,3, 1.5, 40000, DATE_ADD(CURDATE(), INTERVAL 10 DAY)),   -- 8 Bawang (stok menipis)
 (6,3, 10,  1500,  DATE_ADD(CURDATE(), INTERVAL -2 DAY)),   -- 9 Tahu SUDAH expired
 (3,2, 0,   18000, DATE_ADD(CURDATE(), INTERVAL -10 DAY));  -- 10 Susu (sudah dibuang)

INSERT INTO usage_logs(batch_id, qty_used, unit_cost, reason) VALUES
 (10, 4, 18000, 'WASTE'),
 (9,  5, 1500,  'WASTE'),
 (1,  2, 38000, 'COOKING');
