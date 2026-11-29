-- 第二個資料庫（DB_*_2, MySQL @ localhost:3307）的初始化腳本。
-- app_user 只擁有 `my_db`.* 權限，因此資料庫名稱固定為 my_db。
-- 可重複執行：會 DROP 後重建資料表並重新寫入測試資料。
CREATE DATABASE IF NOT EXISTS my_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE my_db;

DROP TABLE IF EXISTS products;

CREATE TABLE products (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  sku         VARCHAR(32)   NOT NULL,
  name        VARCHAR(100)  NOT NULL,
  price       DECIMAL(10,2) NOT NULL,
  stock       INT           NOT NULL DEFAULT 0,
  created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_products_sku (sku)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO products (sku, name, price, stock) VALUES
  ('SKU-001', '旅行收納袋', 299.00, 50),
  ('SKU-002', '萬用轉接頭', 590.00, 20),
  ('SKU-003', '頸枕',       450.00, 35),
  ('SKU-004', '行李秤',     380.00, 0);
