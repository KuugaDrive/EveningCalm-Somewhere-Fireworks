-- =============================================================================
-- Skrip Pembuatan View Laporan untuk Aplikasi Toko Obat
-- Database: jwp_apotek
-- Catatan: View ini bersifat read-only. v_laporan_stok_kadaluarsa membaca
--          kedaluwarsa per batch dari tabel pasokan_supplier.
-- =============================================================================

-- 1. View Laporan Penjualan
CREATE OR REPLACE VIEW v_laporan_penjualan AS
SELECT 
    p.no_faktur_jual AS no_faktur,
    p.tgl_penjualan AS tanggal_jual,
    pl.nama_pelanggan AS nama_pelanggan,
    o.nama_obat AS nama_obat,
    dj.harga_jual AS harga_satuan,
    dj.jumlah AS jumlah,
    dj.subtotal AS subtotal
FROM penjualan p
JOIN pelanggan pl ON pl.id_pelanggan = p.id_pelanggan
JOIN detail_penjualan dj ON dj.no_faktur_jual = p.no_faktur_jual
JOIN obat o ON o.id_obat = dj.id_obat;

-- 2. View Laporan Pembelian
CREATE OR REPLACE VIEW v_laporan_pembelian AS
SELECT 
    b.no_faktur_beli AS no_faktur_beli,
    b.tgl_pembelian AS tanggal_beli,
    s.nama_supplier AS nama_supplier,
    o.nama_obat AS nama_obat,
    db.harga_beli AS harga_beli,
    db.jumlah AS jumlah,
    db.subtotal AS subtotal,
    db.tgl_kadaluarsa AS tgl_kadaluarsa
FROM pembelian b
JOIN supplier s ON s.id_supplier = b.id_supplier
JOIN detail_pembelian db ON db.no_faktur_beli = b.no_faktur_beli
JOIN obat o ON o.id_obat = db.id_obat;

-- 3. View Laporan Stok & Kadaluarsa (per batch pasokan dari supplier)
CREATE OR REPLACE VIEW v_laporan_stok_kadaluarsa AS
SELECT 
    ps.id_pasokan AS id_pasokan,
    o.id_obat AS id_obat,
    o.nama_obat AS nama_obat,
    o.kategori AS kategori,
    s.nama_supplier AS nama_supplier,
    ps.no_batch AS no_batch,
    ps.stok_sisa AS stok_tersedia,
    ps.tgl_kadaluarsa AS tgl_kadaluarsa,
    CASE 
        WHEN CURDATE() >= ps.tgl_kadaluarsa THEN 'Kadaluarsa'
        WHEN ps.tgl_kadaluarsa <= DATE_ADD(CURDATE(), INTERVAL 90 DAY) THEN 'Hampir Kadaluarsa'
        ELSE 'Aman'
    END AS status_kadaluarsa
FROM pasokan_supplier ps
JOIN obat o ON o.id_obat = ps.id_obat
JOIN supplier s ON s.id_supplier = ps.id_supplier;

-- 4. View Laporan Laba
CREATE OR REPLACE VIEW v_laporan_laba AS
SELECT 
    p.no_faktur_jual AS no_faktur,
    p.tgl_penjualan AS tanggal,
    o.nama_obat AS nama_obat,
    dj.jumlah AS jumlah_terjual,
    (dj.harga_jual * dj.jumlah) AS total_pendapatan,
    (dj.harga_beli * dj.jumlah) AS total_modal_hpp,
    dj.laba AS laba_bersih
FROM penjualan p
JOIN detail_penjualan dj ON dj.no_faktur_jual = p.no_faktur_jual
JOIN obat o ON o.id_obat = dj.id_obat;
