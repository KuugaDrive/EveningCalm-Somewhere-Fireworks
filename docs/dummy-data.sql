-- =============================================================================
-- Skrip Penambahan Data Dummy Lengkap untuk Aplikasi Toko Obat
-- Database: jwp_apotek
-- Tanggal: 27 November 2026
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 1. DATA MASTER SUPPLIER (8 Pedagang Besar Farmasi)
-- -----------------------------------------------------------------------------
INSERT INTO supplier (id_supplier, nama_supplier, no_telp, alamat) VALUES
('SUP001', 'PT Kimia Farma Trading & Distribution', '021-5550001', 'Jl. Veteran No. 9, Gambir, Jakarta Pusat'),
('SUP002', 'PT Penta Valent', '021-5550002', 'Jl. Ciputat Raya No. 21, Tangerang Selatan'),
('SUP003', 'PT Anugrah Argon Medica (AAM)', '021-8899001', 'Jl. Pulo Gadung No. 10, Kawasan Industri Pulogadung, Jakarta Timur'),
('SUP004', 'PT Enseval Putera Megatrading', '021-4609002', 'Jl. Pulo Lentut No. 10, Cakung, Jakarta Timur'),
('SUP005', 'PT Mensa Bina Sukses', '021-7201003', 'Jl. TB Simatupang No. 8, Cilandak, Jakarta Selatan'),
('SUP006', 'PT Tempo Scan Pacific', '021-5201004', 'Tempo Scan Tower Lt. 15, Jl. HR Rasuna Said, Jakarta'),
('SUP007', 'PT Kalbe Farma Tbk', '021-4287005', 'Jl. Letjen Suprapto Kav. 4, Cempaka Putih, Jakarta Pusat'),
('SUP008', 'PT Sanbe Farma', '022-6011006', 'Jl. Tamansari No. 10, Bandung, Jawa Barat')
ON DUPLICATE KEY UPDATE 
    nama_supplier = VALUES(nama_supplier),
    no_telp = VALUES(no_telp),
    alamat = VALUES(alamat);

-- -----------------------------------------------------------------------------
-- 2. DATA MASTER PELANGGAN (10 Pelanggan Umum & Member)
-- -----------------------------------------------------------------------------
INSERT INTO pelanggan (id_pelanggan, nama_pelanggan, no_telp, alamat) VALUES
('PLG001', 'Budi Santoso', '081234567890', 'Jl. Mawar No. 5, Ciputat, Tangerang Selatan'),
('PLG002', 'Siti Aminah', '081298765432', 'Jl. Melati No. 12, Pamulang, Tangerang Selatan'),
('PLG003', 'Hendra Wijaya', '081311223344', 'Jl. Kenanga No. 8, Ciputat, Tangerang Selatan'),
('PLG004', 'Dewi Lestari', '085712345678', 'Jl. Flamboyan No. 14, Pamulang Barat'),
('PLG005', 'Ahmad Fauzi', '081899887766', 'Jl. Cendrawasih No. 22, Bintaro Jaya Sektor 2'),
('PLG006', 'Rina Marlina', '082155667788', 'Jl. Anggrek No. 3, Rawa Buntu, Serpong'),
('PLG007', 'Agus Pratama', '081277665544', 'Jl. Merpati No. 19, Ciputat Timur'),
('PLG008', 'Sri Wahyuni', '085699112233', 'Jl. Garuda No. 7, Pamulang Permai'),
('PLG009', 'Doni Kusuma', '081933445566', 'Jl. Dahlia No. 11, Pondok Ranji'),
('PLG010', 'Pelanggan Umum (Walk-in)', '081100000000', 'Apotek Toko Obat (Transaksi Langsung Kasir)')
ON DUPLICATE KEY UPDATE 
    nama_pelanggan = VALUES(nama_pelanggan),
    no_telp = VALUES(no_telp),
    alamat = VALUES(alamat);

-- -----------------------------------------------------------------------------
-- 3. DATA MASTER OBAT (25 Macam Obat: Berbagai Kategori, Kadaluarsa, & Stok Kritis)
-- -----------------------------------------------------------------------------
INSERT INTO obat (id_obat, nama_obat, kategori, satuan, harga_beli, harga_jual, stok, tgl_kadaluarsa) VALUES
('OBT001', 'Paracetamol 500mg', 'Analgesik', 'Strip', 3500.00, 5000.00, 120, '2028-06-30'),
('OBT002', 'Amoxicillin 500mg', 'Antibiotik', 'Strip', 8500.00, 12000.00, 60, '2027-12-31'),
('OBT003', 'OBH Combi Batuk 100ml', 'Batuk & Flu', 'Botol', 12000.00, 17000.00, 40, '2027-03-31'),
('OBT004', 'Vitamin C 500mg Botol', 'Vitamin', 'Botol', 15000.00, 22000.00, 5, '2026-10-31'),
('OBT005', 'Ibuprofen 400mg', 'Analgesik', 'Strip', 4500.00, 7000.00, 85, '2027-08-20'),
('OBT006', 'Asam Mefenamat 500mg', 'Analgesik', 'Strip', 5000.00, 7500.00, 6, '2028-01-15'),
('OBT007', 'Cetirizine 10mg', 'Antihistamin', 'Strip', 6000.00, 9000.00, 45, '2027-11-10'),
('OBT008', 'CTM 4mg', 'Antihistamin', 'Strip', 1500.00, 3000.00, 150, '2028-04-25'),
('OBT009', 'Antasida Doen Tablet', 'Lambung', 'Strip', 3000.00, 5000.00, 8, '2027-05-18'),
('OBT010', 'Omeprazole 20mg', 'Lambung', 'Strip', 14000.00, 20000.00, 75, '2028-09-30'),
('OBT011', 'Lansoprazole 30mg', 'Lambung', 'Strip', 16000.00, 24000.00, 50, '2027-10-15'),
('OBT012', 'Cefixime 100mg', 'Antibiotik', 'Strip', 22000.00, 32000.00, 35, '2028-02-28'),
('OBT013', 'Ciprofloxacin 500mg', 'Antibiotik', 'Strip', 11000.00, 16500.00, 4, '2026-08-15'),
('OBT014', 'Siladex Mucolytic 60ml', 'Batuk & Flu', 'Botol', 13500.00, 19000.00, 28, '2027-04-10'),
('OBT015', 'Decolgen Flu & Batuk', 'Batuk & Flu', 'Strip', 3200.00, 5000.00, 95, '2027-12-05'),
('OBT016', 'Mixagrip Flu & Batuk', 'Batuk & Flu', 'Strip', 2800.00, 4500.00, 110, '2028-03-20'),
('OBT017', 'Enervon-C Multivitamin', 'Vitamin', 'Botol', 35000.00, 48000.00, 22, '2027-06-30'),
('OBT018', 'Imboost Force Tablet', 'Suplemen', 'Strip', 38000.00, 52000.00, 18, '2027-09-15'),
('OBT019', 'Sangobion Kapsul', 'Suplemen', 'Strip', 18000.00, 25000.00, 40, '2028-05-10'),
('OBT020', 'Diapet Kapsul', 'Pencernaan', 'Strip', 4000.00, 6500.00, 60, '2027-07-25'),
('OBT021', 'Entrostop Tablet', 'Pencernaan', 'Strip', 7500.00, 11000.00, 7, '2026-09-20'),
('OBT022', 'Bioplacenton Gel 15g', 'Salep Kulit', 'Tube', 23000.00, 32000.00, 30, '2027-01-15'),
('OBT023', 'Betadine Salep Luka 10g', 'Antiseptik', 'Tube', 16500.00, 23000.00, 42, '2028-08-15'),
('OBT024', 'Panadol Extra Merah', 'Analgesik', 'Strip', 11000.00, 15500.00, 80, '2026-12-25'),
('OBT025', 'Bodrex Sakit Kepala', 'Analgesik', 'Strip', 4500.00, 6500.00, 120, '2028-10-30')
ON DUPLICATE KEY UPDATE 
    nama_obat = VALUES(nama_obat),
    kategori = VALUES(kategori),
    satuan = VALUES(satuan),
    harga_beli = VALUES(harga_beli),
    harga_jual = VALUES(harga_jual),
    stok = VALUES(stok),
    tgl_kadaluarsa = VALUES(tgl_kadaluarsa);

-- -----------------------------------------------------------------------------
-- 4. DATA TRANSAKSI PEMBELIAN & DETAIL PEMBELIAN
-- -----------------------------------------------------------------------------
INSERT INTO pembelian (no_faktur_beli, tgl_pembelian, id_supplier, total_bayar) VALUES
('BL-20261105-001', '2026-11-05', 'SUP003', 405000.00),
('BL-20261110-001', '2026-11-10', 'SUP004', 1040000.00),
('BL-20261115-001', '2026-11-15', 'SUP005', 416000.00),
('BL-20261122-001', '2026-11-22', 'SUP006', 1270000.00),
('BL-20261125-001', '2026-11-25', 'SUP007', 700000.00),
('BL-20261127-002', '2026-11-27', 'SUP002', 872500.00)
ON DUPLICATE KEY UPDATE 
    tgl_pembelian = VALUES(tgl_pembelian),
    id_supplier = VALUES(id_supplier),
    total_bayar = VALUES(total_bayar);

-- Hapus detail lama jika sudah ada untuk menghindari duplikasi id_detail_beli
DELETE FROM detail_pembelian WHERE no_faktur_beli IN (
    'BL-20261105-001', 'BL-20261110-001', 'BL-20261115-001', 
    'BL-20261122-001', 'BL-20261125-001', 'BL-20261127-002'
);

INSERT INTO detail_pembelian (no_faktur_beli, id_obat, harga_beli, jumlah, subtotal) VALUES
('BL-20261105-001', 'OBT005', 4500.00, 50, 225000.00),
('BL-20261105-001', 'OBT007', 6000.00, 30, 180000.00),
('BL-20261110-001', 'OBT010', 14000.00, 40, 560000.00),
('BL-20261110-001', 'OBT011', 16000.00, 30, 480000.00),
('BL-20261115-001', 'OBT015', 3200.00, 60, 192000.00),
('BL-20261115-001', 'OBT016', 2800.00, 80, 224000.00),
('BL-20261122-001', 'OBT017', 35000.00, 20, 700000.00),
('BL-20261122-001', 'OBT018', 38000.00, 15, 570000.00),
('BL-20261125-001', 'OBT019', 18000.00, 30, 540000.00),
('BL-20261125-001', 'OBT020', 4000.00, 40, 160000.00),
('BL-20261127-002', 'OBT022', 23000.00, 20, 460000.00),
('BL-20261127-002', 'OBT023', 16500.00, 25, 412500.00);

-- -----------------------------------------------------------------------------
-- 5. DATA TRANSAKSI PENJUALAN & DETAIL PENJUALAN
-- -----------------------------------------------------------------------------
INSERT INTO penjualan (no_faktur_jual, tgl_penjualan, id_pelanggan, total_bayar, total_laba) VALUES
('JL-20261122-001', '2026-11-22', 'PLG003', 34000.00, 11000.00),
('JL-20261123-001', '2026-11-23', 'PLG004', 55000.00, 18000.00),
('JL-20261124-001', '2026-11-24', 'PLG005', 98000.00, 27000.00),
('JL-20261125-001', '2026-11-25', 'PLG006', 54000.00, 17200.00),
('JL-20261126-002', '2026-11-26', 'PLG007', 79000.00, 23000.00),
('JL-20261127-002', '2026-11-27', 'PLG008', 62500.00, 19600.00),
('JL-20261127-003', '2026-11-27', 'PLG009', 67500.00, 23500.00),
('JL-20261127-004', '2026-11-27', 'PLG010', 49000.00, 14500.00)
ON DUPLICATE KEY UPDATE 
    tgl_penjualan = VALUES(tgl_penjualan),
    id_pelanggan = VALUES(id_pelanggan),
    total_bayar = VALUES(total_bayar),
    total_laba = VALUES(total_laba);

-- Hapus detail lama jika sudah ada
DELETE FROM detail_penjualan WHERE no_faktur_jual IN (
    'JL-20261122-001', 'JL-20261123-001', 'JL-20261124-001', 
    'JL-20261125-001', 'JL-20261126-002', 'JL-20261127-002', 
    'JL-20261127-003', 'JL-20261127-004'
);

INSERT INTO detail_penjualan (no_faktur_jual, id_obat, harga_beli, harga_jual, jumlah, subtotal, laba) VALUES
-- JL-20261122-001 (Total: 34.000, Laba: 11.000)
('JL-20261122-001', 'OBT001', 3500.00, 5000.00, 4, 20000.00, 6000.00),
('JL-20261122-001', 'OBT005', 4500.00, 7000.00, 2, 14000.00, 5000.00),

-- JL-20261123-001 (Total: 55.000, Laba: 18.000)
('JL-20261123-001', 'OBT010', 14000.00, 20000.00, 2, 40000.00, 12000.00),
('JL-20261123-001', 'OBT009', 3000.00, 5000.00, 3, 15000.00, 6000.00),

-- JL-20261124-001 (Total: 98.000, Laba: 27.000)
('JL-20261124-001', 'OBT017', 35000.00, 48000.00, 1, 48000.00, 13000.00),
('JL-20261124-001', 'OBT019', 18000.00, 25000.00, 2, 50000.00, 14000.00),

-- JL-20261125-001 (Total: 54.000, Laba: 17.200)
('JL-20261125-001', 'OBT003', 12000.00, 17000.00, 2, 34000.00, 10000.00),
('JL-20261125-001', 'OBT015', 3200.00, 5000.00, 4, 20000.00, 7200.00),

-- JL-20261126-002 (Total: 79.000, Laba: 23.000)
('JL-20261126-002', 'OBT007', 6000.00, 9000.00, 3, 27000.00, 9000.00),
('JL-20261126-002', 'OBT018', 38000.00, 52000.00, 1, 52000.00, 14000.00),

-- Transaksi Hari Ini: JL-20261127-002 (Total: 62.500, Laba: 19.600)
('JL-20261127-002', 'OBT001', 3500.00, 5000.00, 5, 25000.00, 7500.00),
('JL-20261127-002', 'OBT002', 8500.00, 12000.00, 2, 24000.00, 7000.00),
('JL-20261127-002', 'OBT016', 2800.00, 4500.00, 3, 13500.00, 5100.00),

-- Transaksi Hari Ini: JL-20261127-003 (Total: 67.500, Laba: 23.500)
('JL-20261127-003', 'OBT011', 16000.00, 24000.00, 2, 48000.00, 16000.00),
('JL-20261127-003', 'OBT020', 4000.00, 6500.00, 3, 19500.00, 7500.00),

-- Transaksi Hari Ini: JL-20261127-004 (Total: 49.000, Laba: 14.500)
('JL-20261127-004', 'OBT023', 16500.00, 23000.00, 1, 23000.00, 6500.00),
('JL-20261127-004', 'OBT025', 4500.00, 6500.00, 4, 26000.00, 8000.00);

-- -----------------------------------------------------------------------------
-- 6. DATA TRANSAKSI RETUR OBAT & DETAIL RETUR
-- -----------------------------------------------------------------------------
INSERT INTO retur_obat (no_retur, tgl_retur, id_supplier, keterangan) VALUES
('RT-20261120-001', '2026-11-20', 'SUP003', 'Kemasan strip sobek saat pengiriman ekspedisi'),
('RT-20261124-001', '2026-11-24', 'SUP004', 'Segel botol rusak / kemasan penyok'),
('RT-20261127-002', '2026-11-27', 'SUP005', 'Tutup botol pecah dan isi merembes')
ON DUPLICATE KEY UPDATE 
    tgl_retur = VALUES(tgl_retur),
    id_supplier = VALUES(id_supplier),
    keterangan = VALUES(keterangan);

-- Hapus detail lama jika sudah ada
DELETE FROM detail_retur WHERE no_retur IN (
    'RT-20261120-001', 'RT-20261124-001', 'RT-20261127-002'
);

INSERT INTO detail_retur (no_retur, id_obat, jumlah) VALUES
('RT-20261120-001', 'OBT005', 3),
('RT-20261124-001', 'OBT014', 2),
('RT-20261127-002', 'OBT003', 2);
