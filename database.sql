-- Jalankan di phpMyAdmin (tab SQL) atau MySQL console
CREATE DATABASE IF NOT EXISTS salon_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE salon_db;

CREATE TABLE IF NOT EXISTS treatments (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  nama_perawatan  VARCHAR(80)  NOT NULL,
  kategori        VARCHAR(30)  NOT NULL,
  durasi_menit    INT          NOT NULL,
  harga           INT          NOT NULL
);
