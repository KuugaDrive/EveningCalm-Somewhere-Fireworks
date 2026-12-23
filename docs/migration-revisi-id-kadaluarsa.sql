-- =============================================================================
-- Skrip Migrasi Revisi Database Toko Obat:
-- 1. ID Otomatis berawalan prefix + nomor urut 3+ digit pada SEMUA tabel
-- 2. Pemindahan tanggal kedaluwarsa dari master obat ke pasokan_supplier & detail_pembelian
-- =============================================================================

USE jwp_apotek;

SET FOREIGN_KEY_CHECKS = 0;

-- -----------------------------------------------------------------------------
-- 1. Lepas sementara Foreign Key agar pelebaran tipe kolom ID berjalan mulus
-- -----------------------------------------------------------------------------
ALTER TABLE detail_pembelian
    DROP FOREIGN KEY fk_dbeli_obat,
    DROP FOREIGN KEY fk_dbeli_pembelian;

ALTER TABLE detail_penjualan
    DROP FOREIGN KEY fk_djual_obat,
    DROP FOREIGN KEY fk_djual_penjualan;

ALTER TABLE detail_retur
    DROP FOREIGN KEY fk_dretur_obat,
    DROP FOREIGN KEY fk_dretur_retur;

ALTER TABLE pembelian DROP FOREIGN KEY fk_pembelian_supplier;
ALTER TABLE penjualan DROP FOREIGN KEY fk_penjualan_pelanggan;
ALTER TABLE retur_obat DROP FOREIGN KEY fk_retur_supplier;

-- -----------------------------------------------------------------------------
-- 2. Ubah semua kolom PK & FK menjadi VARCHAR(20) agar mendukung ID > 999 (OBT1000+)
-- -----------------------------------------------------------------------------
ALTER TABLE obat MODIFY COLUMN id_obat VARCHAR(20) NOT NULL;
ALTER TABLE supplier MODIFY COLUMN id_supplier VARCHAR(20) NOT NULL;
ALTER TABLE pelanggan MODIFY COLUMN id_pelanggan VARCHAR(20) NOT NULL;

ALTER TABLE pembelian
    MODIFY COLUMN no_faktur_beli VARCHAR(20) NOT NULL,
    MODIFY COLUMN id_supplier VARCHAR(20) NOT NULL;

ALTER TABLE penjualan
    MODIFY COLUMN no_faktur_jual VARCHAR(20) NOT NULL,
    MODIFY COLUMN id_pelanggan VARCHAR(20) NOT NULL;

ALTER TABLE retur_obat
    MODIFY COLUMN no_retur VARCHAR(20) NOT NULL,
    MODIFY COLUMN id_supplier VARCHAR(20) NOT NULL;

-- Hapus AUTO_INCREMENT lalu ubah PK tabel detail menjadi VARCHAR(20)
ALTER TABLE detail_pembelian
    MODIFY COLUMN id_detail_beli INT NOT NULL,
    MODIFY COLUMN no_faktur_beli VARCHAR(20) NOT NULL,
    MODIFY COLUMN id_obat VARCHAR(20) NOT NULL;
ALTER TABLE detail_pembelian MODIFY COLUMN id_detail_beli VARCHAR(20) NOT NULL;

ALTER TABLE detail_penjualan
    MODIFY COLUMN id_detail_jual INT NOT NULL,
    MODIFY COLUMN no_faktur_jual VARCHAR(20) NOT NULL,
    MODIFY COLUMN id_obat VARCHAR(20) NOT NULL;
ALTER TABLE detail_penjualan MODIFY COLUMN id_detail_jual VARCHAR(20) NOT NULL;

ALTER TABLE detail_retur
    MODIFY COLUMN id_detail_retur INT NOT NULL,
    MODIFY COLUMN no_retur VARCHAR(20) NOT NULL,
    MODIFY COLUMN id_obat VARCHAR(20) NOT NULL;
ALTER TABLE detail_retur MODIFY COLUMN id_detail_retur VARCHAR(20) NOT NULL;

-- -----------------------------------------------------------------------------
-- 3. Konversi ID transaksi & detail lama ke format PREFIX + 3 digit urut
--    Pembelian: BLI001.., Detail Beli: DTB001..
--    Penjualan: TRX001.., Detail Jual: DTL001..
--    Retur    : RTR001.., Detail Retur: DTR001..
-- -----------------------------------------------------------------------------

-- 3a. Pembelian (BLI001, ...)
DROP TEMPORARY TABLE IF EXISTS tmp_map_beli;
CREATE TEMPORARY TABLE tmp_map_beli (
    old_id VARCHAR(20) PRIMARY KEY,
    new_id VARCHAR(20) NOT NULL
);
SET @rn := 0;
INSERT INTO tmp_map_beli (old_id, new_id)
SELECT no_faktur_beli, CONCAT('BLI', LPAD(@rn := @rn + 1, 3, '0'))
FROM pembelian
ORDER BY tgl_pembelian ASC, no_faktur_beli ASC;

UPDATE detail_pembelian db
JOIN tmp_map_beli m ON db.no_faktur_beli = m.old_id
SET db.no_faktur_beli = m.new_id;

UPDATE pembelian p
JOIN tmp_map_beli m ON p.no_faktur_beli = m.old_id
SET p.no_faktur_beli = m.new_id;

-- 3b. Detail Pembelian (DTB001, ...)
SET @rn := 0;
UPDATE detail_pembelian
SET id_detail_beli = CONCAT('DTB', LPAD(@rn := @rn + 1, 3, '0'))
ORDER BY CAST(id_detail_beli AS UNSIGNED) ASC;

-- 3c. Penjualan (TRX001, ...)
DROP TEMPORARY TABLE IF EXISTS tmp_map_jual;
CREATE TEMPORARY TABLE tmp_map_jual (
    old_id VARCHAR(20) PRIMARY KEY,
    new_id VARCHAR(20) NOT NULL
);
SET @rn := 0;
INSERT INTO tmp_map_jual (old_id, new_id)
SELECT no_faktur_jual, CONCAT('TRX', LPAD(@rn := @rn + 1, 3, '0'))
FROM penjualan
ORDER BY tgl_penjualan ASC, no_faktur_jual ASC;

UPDATE detail_penjualan dj
JOIN tmp_map_jual m ON dj.no_faktur_jual = m.old_id
SET dj.no_faktur_jual = m.new_id;

UPDATE penjualan p
JOIN tmp_map_jual m ON p.no_faktur_jual = m.old_id
SET p.no_faktur_jual = m.new_id;

-- 3d. Detail Penjualan (DTL001, ...)
SET @rn := 0;
UPDATE detail_penjualan
SET id_detail_jual = CONCAT('DTL', LPAD(@rn := @rn + 1, 3, '0'))
ORDER BY CAST(id_detail_jual AS UNSIGNED) ASC;

-- 3e. Retur Obat (RTR001, ...)
DROP TEMPORARY TABLE IF EXISTS tmp_map_retur;
CREATE TEMPORARY TABLE tmp_map_retur (
    old_id VARCHAR(20) PRIMARY KEY,
    new_id VARCHAR(20) NOT NULL
);
SET @rn := 0;
INSERT INTO tmp_map_retur (old_id, new_id)
SELECT no_retur, CONCAT('RTR', LPAD(@rn := @rn + 1, 3, '0'))
FROM retur_obat
ORDER BY tgl_retur ASC, no_retur ASC;

UPDATE detail_retur dr
JOIN tmp_map_retur m ON dr.no_retur = m.old_id
SET dr.no_retur = m.new_id;

UPDATE retur_obat r
JOIN tmp_map_retur m ON r.no_retur = m.old_id
SET r.no_retur = m.new_id;

-- 3f. Detail Retur (DTR001, ...)
SET @rn := 0;
UPDATE detail_retur
SET id_detail_retur = CONCAT('DTR', LPAD(@rn := @rn + 1, 3, '0'))
ORDER BY CAST(id_detail_retur AS UNSIGNED) ASC;

-- -----------------------------------------------------------------------------
-- 4. Tambah kolom tgl_kadaluarsa pada detail_pembelian & buat tabel pasokan_supplier
-- -----------------------------------------------------------------------------
ALTER TABLE detail_pembelian ADD COLUMN tgl_kadaluarsa DATE NULL AFTER subtotal;

UPDATE detail_pembelian db
JOIN obat o ON db.id_obat = o.id_obat
SET db.tgl_kadaluarsa = COALESCE(o.tgl_kadaluarsa, DATE_ADD(CURDATE(), INTERVAL 1 YEAR));

ALTER TABLE detail_pembelian MODIFY COLUMN tgl_kadaluarsa DATE NOT NULL;

CREATE TABLE IF NOT EXISTS pasokan_supplier (
    id_pasokan VARCHAR(20) NOT NULL,
    id_supplier VARCHAR(20) NOT NULL,
    id_obat VARCHAR(20) NOT NULL,
    no_faktur_beli VARCHAR(20) NULL,
    no_batch VARCHAR(30) NULL,
    tgl_masuk DATE NOT NULL,
    tgl_kadaluarsa DATE NOT NULL,
    jumlah_awal INT NOT NULL,
    stok_sisa INT NOT NULL,
    PRIMARY KEY (id_pasokan),
    KEY idx_pasokan_supplier (id_supplier),
    KEY idx_pasokan_obat (id_obat),
    KEY idx_pasokan_kadaluarsa (tgl_kadaluarsa),
    CONSTRAINT fk_pasokan_supplier FOREIGN KEY (id_supplier) REFERENCES supplier (id_supplier) ON UPDATE CASCADE,
    CONSTRAINT fk_pasokan_obat FOREIGN KEY (id_obat) REFERENCES obat (id_obat) ON UPDATE CASCADE,
    CONSTRAINT fk_pasokan_pembelian FOREIGN KEY (no_faktur_beli) REFERENCES pembelian (no_faktur_beli) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_pasokan_stok CHECK (jumlah_awal >= 0 AND stok_sisa >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- -----------------------------------------------------------------------------
-- 5. Migrasi seluruh data tgl_kadaluarsa & stok dari tabel obat ke pasokan_supplier
--    agar tidak ada data kedaluwarsa lama yang hilang
-- -----------------------------------------------------------------------------
SET @rn := 0;
INSERT INTO pasokan_supplier (
    id_pasokan, id_supplier, id_obat, no_faktur_beli, no_batch,
    tgl_masuk, tgl_kadaluarsa, jumlah_awal, stok_sisa
)
SELECT
    CONCAT('PAS', LPAD(@rn := @rn + 1, 3, '0')),
    COALESCE(
        (SELECT p.id_supplier
         FROM detail_pembelian db
         JOIN pembelian p ON p.no_faktur_beli = db.no_faktur_beli
         WHERE db.id_obat = o.id_obat
         ORDER BY p.tgl_pembelian DESC, p.no_faktur_beli DESC
         LIMIT 1),
        (SELECT s.id_supplier FROM supplier s ORDER BY s.id_supplier ASC LIMIT 1)
    ),
    o.id_obat,
    (SELECT p.no_faktur_beli
     FROM detail_pembelian db
     JOIN pembelian p ON p.no_faktur_beli = db.no_faktur_beli
     WHERE db.id_obat = o.id_obat
     ORDER BY p.tgl_pembelian DESC, p.no_faktur_beli DESC
     LIMIT 1),
    CONCAT('BTH-', o.id_obat),
    COALESCE(
        (SELECT p.tgl_pembelian
         FROM detail_pembelian db
         JOIN pembelian p ON p.no_faktur_beli = db.no_faktur_beli
         WHERE db.id_obat = o.id_obat
         ORDER BY p.tgl_pembelian DESC, p.no_faktur_beli DESC
         LIMIT 1),
        '2026-11-01'
    ),
    COALESCE(o.tgl_kadaluarsa, DATE_ADD(CURDATE(), INTERVAL 1 YEAR)),
    o.stok,
    o.stok
FROM obat o
ORDER BY o.id_obat ASC;

-- -----------------------------------------------------------------------------
-- 6. Hapus kolom tgl_kadaluarsa dari master obat
-- -----------------------------------------------------------------------------
ALTER TABLE obat DROP INDEX idx_obat_kadaluarsa;
ALTER TABLE obat DROP COLUMN tgl_kadaluarsa;

-- -----------------------------------------------------------------------------
-- 7. Pasang kembali seluruh Foreign Key
-- -----------------------------------------------------------------------------
ALTER TABLE detail_pembelian
    ADD CONSTRAINT fk_dbeli_obat FOREIGN KEY (id_obat) REFERENCES obat (id_obat) ON UPDATE CASCADE,
    ADD CONSTRAINT fk_dbeli_pembelian FOREIGN KEY (no_faktur_beli) REFERENCES pembelian (no_faktur_beli) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE detail_penjualan
    ADD CONSTRAINT fk_djual_obat FOREIGN KEY (id_obat) REFERENCES obat (id_obat) ON UPDATE CASCADE,
    ADD CONSTRAINT fk_djual_penjualan FOREIGN KEY (no_faktur_jual) REFERENCES penjualan (no_faktur_jual) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE detail_retur
    ADD CONSTRAINT fk_dretur_obat FOREIGN KEY (id_obat) REFERENCES obat (id_obat) ON UPDATE CASCADE,
    ADD CONSTRAINT fk_dretur_retur FOREIGN KEY (no_retur) REFERENCES retur_obat (no_retur) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE pembelian
    ADD CONSTRAINT fk_pembelian_supplier FOREIGN KEY (id_supplier) REFERENCES supplier (id_supplier) ON UPDATE CASCADE;

ALTER TABLE penjualan
    ADD CONSTRAINT fk_penjualan_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id_pelanggan) ON UPDATE CASCADE;

ALTER TABLE retur_obat
    ADD CONSTRAINT fk_retur_supplier FOREIGN KEY (id_supplier) REFERENCES supplier (id_supplier) ON UPDATE CASCADE;

SET FOREIGN_KEY_CHECKS = 1;
