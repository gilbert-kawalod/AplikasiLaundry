DROP DATABASE IF EXISTS db_laundry;
CREATE DATABASE db_laundry;
USE db_laundry;

CREATE TABLE users (
    id_user      INT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(30)  NOT NULL UNIQUE,
    password     CHAR(64)     NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role         ENUM('ADMIN','KASIR') NOT NULL
);

CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama         VARCHAR(100) NOT NULL,
    no_hp        VARCHAR(15)  NOT NULL UNIQUE,
    alamat       VARCHAR(255) NOT NULL,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE jenis_cucian (
    id_jenis     INT AUTO_INCREMENT PRIMARY KEY,
    nama_jenis   VARCHAR(50)   NOT NULL UNIQUE,
    harga_per_kg DECIMAL(10,2) NOT NULL CHECK (harga_per_kg > 0),
    aktif        BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE TABLE transaksi_laundry (
    id_transaksi  INT AUTO_INCREMENT PRIMARY KEY,
    id_pelanggan  INT NOT NULL,
    id_user       INT NOT NULL,
    tanggal_masuk DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status        ENUM('DITERIMA','DICUCI','SELESAI','DIAMBIL') NOT NULL DEFAULT 'DITERIMA',
    subtotal      DECIMAL(12,2) NOT NULL DEFAULT 0,
    persen_diskon INT           NOT NULL DEFAULT 0,
    total         DECIMAL(12,2) NOT NULL DEFAULT 0,
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan),
    FOREIGN KEY (id_user) REFERENCES users(id_user)
);

CREATE TABLE detail_transaksi (
    id_detail    INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi INT NOT NULL,
    id_jenis     INT NOT NULL,
    berat_kg     DECIMAL(6,2)  NOT NULL CHECK (berat_kg > 0),
    harga_per_kg DECIMAL(10,2) NOT NULL,
    subtotal     DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (id_transaksi) REFERENCES transaksi_laundry(id_transaksi) ON DELETE CASCADE,
    FOREIGN KEY (id_jenis) REFERENCES jenis_cucian(id_jenis)
);

INSERT INTO users (username, password, nama_lengkap, role) VALUES
('admin', SHA2('admin123',256), 'Administrator', 'ADMIN'),
('kasir', SHA2('kasir123',256), 'Kasir Satu', 'KASIR');

INSERT INTO jenis_cucian (nama_jenis, harga_per_kg) VALUES
('Cuci Kering', 5000), ('Cuci Setrika', 7000), ('Setrika Saja', 4000);

INSERT INTO pelanggan (nama, no_hp, alamat) VALUES
('Budi Santoso', '081234567890', 'Jl. Melati 1');

-- Data uji diskon: 5 transaksi di bulan lalu
INSERT INTO transaksi_laundry
(id_transaksi, id_pelanggan, id_user, tanggal_masuk, status, subtotal, total) VALUES
(1,1,2, DATE_FORMAT(CURDATE() - INTERVAL 1 MONTH,'%Y-%m-02'), 'DIAMBIL', 21000, 21000),
(2,1,2, DATE_FORMAT(CURDATE() - INTERVAL 1 MONTH,'%Y-%m-06'), 'DIAMBIL', 21000, 21000),
(3,1,2, DATE_FORMAT(CURDATE() - INTERVAL 1 MONTH,'%Y-%m-10'), 'DIAMBIL', 21000, 21000),
(4,1,2, DATE_FORMAT(CURDATE() - INTERVAL 1 MONTH,'%Y-%m-14'), 'DIAMBIL', 21000, 21000),
(5,1,2, DATE_FORMAT(CURDATE() - INTERVAL 1 MONTH,'%Y-%m-18'), 'DIAMBIL', 21000, 21000);

INSERT INTO detail_transaksi (id_transaksi, id_jenis, berat_kg, harga_per_kg, subtotal) VALUES
(1,2,3,7000,21000), (2,2,3,7000,21000), (3,2,3,7000,21000),
(4,2,3,7000,21000), (5,2,3,7000,21000);