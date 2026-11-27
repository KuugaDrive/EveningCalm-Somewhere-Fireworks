-- =============================================================================
-- Skrip Pembuatan View Laporan untuk Aplikasi Toko Obat
-- Database: jwp_apotek
-- Catatan: View ini bersifat read-only untuk kebutuhan pelaporan.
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
    db.subtotal AS subtotal
FROM pembelian b
JOIN supplier s ON s.id_supplier = b.id_supplier
JOIN detail_pembelian db ON db.no_faktur_beli = b.no_faktur_beli
JOIN obat o ON o.id_obat = db.id_obat;

-- 3. View Laporan Stok & Kadaluarsa
CREATE OR REPLACE VIEW v_laporan_stok_kadaluarsa AS
SELECT 
    o.id_obat AS id_obat,
    o.nama_obat AS nama_obat,
    o.kategori AS kategori,
    o.stok AS stok_tersedia,
    o.tgl_kadaluarsa AS tgl_kadaluarsa,
    CASE 
        WHEN CURDATE() >= o.tgl_kadaluarsa THEN 'Kadaluarsa' 
        ELSE 'Aman' 
    END AS status_kadaluarsa
FROM obat o;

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
