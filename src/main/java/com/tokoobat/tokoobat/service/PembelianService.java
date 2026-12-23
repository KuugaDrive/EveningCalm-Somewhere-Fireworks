package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.DetailPembelianItem;
import com.tokoobat.tokoobat.dto.PembelianForm;
import com.tokoobat.tokoobat.model.DetailPembelian;
import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.model.PasokanSupplier;
import com.tokoobat.tokoobat.model.Pembelian;
import com.tokoobat.tokoobat.model.Supplier;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.PasokanSupplierRepository;
import com.tokoobat.tokoobat.repository.PembelianRepository;
import com.tokoobat.tokoobat.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class PembelianService {

    private static final String PREFIX_PEMBELIAN = "BLI";
    private static final String PREFIX_DETAIL_BELI = "DTB";
    private static final String PREFIX_PASOKAN = "PAS";

    private final PembelianRepository pembelianRepository;
    private final ObatRepository obatRepository;
    private final SupplierRepository supplierRepository;
    private final PasokanSupplierRepository pasokanRepository;

    // Constructor injection
    public PembelianService(PembelianRepository pembelianRepository,
                            ObatRepository obatRepository,
                            SupplierRepository supplierRepository,
                            PasokanSupplierRepository pasokanRepository) {
        this.pembelianRepository = pembelianRepository;
        this.obatRepository = obatRepository;
        this.supplierRepository = supplierRepository;
        this.pasokanRepository = pasokanRepository;
    }

    // Mengambil semua riwayat pembelian (urut terbaru) dengan filter rentang tanggal
    @Transactional(readOnly = true)
    public List<Pembelian> cariSemua(LocalDate tglMulai, LocalDate tglSelesai) {
        return pembelianRepository.cariDenganFilterTanggal(tglMulai, tglSelesai);
    }

    // Mencari detail pembelian lengkap berdasarkan nomor faktur
    @Transactional(readOnly = true)
    public Optional<Pembelian> cariBerdasarkanNoFaktur(String noFaktur) {
        return pembelianRepository.findByNoFakturWithDetail(noFaktur);
    }

    // Menghasilkan nomor faktur pembelian otomatis dengan format BLI001 .. BLI1000
    @Transactional(readOnly = true)
    public String generateNoFaktur() {
        return IdGeneratorHelper.generateNextId(PREFIX_PEMBELIAN, pembelianRepository.findAllNoFaktur());
    }

    // Menyimpan transaksi pembelian dalam 1 transaksi database atomik (termasuk pencatatan batch & tgl kadaluarsa di pasokan_supplier)
    public Pembelian simpan(PembelianForm form) {
        // 1. Validasi keberadaan supplier
        Supplier supplier = supplierRepository.findById(form.getIdSupplier())
                .orElseThrow(() -> new IllegalArgumentException("Supplier yang dipilih tidak ditemukan"));

        // 2. Validasi kelengkapan baris detail obat
        List<DetailPembelianItem> items = form.getItems();
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Pembelian harus memiliki minimal 1 baris obat");
        }

        // Cek validitas setiap baris dan pastikan tidak ada obat duplikat
        Set<String> idObatSet = new HashSet<>();
        for (DetailPembelianItem item : items) {
            if (item.getIdObat() == null || item.getIdObat().trim().isEmpty()) {
                throw new IllegalArgumentException("Semua baris pembelian harus memilih obat");
            }
            if (item.getJumlah() == null || item.getJumlah() <= 0) {
                throw new IllegalArgumentException("Jumlah obat harus lebih dari 0");
            }
            if (item.getHargaBeli() == null || item.getHargaBeli().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Harga beli obat tidak boleh kurang dari 0");
            }
            if (item.getTglKadaluarsa() == null) {
                throw new IllegalArgumentException("Tanggal kadaluarsa wajib diisi untuk setiap obat yang dibeli");
            }

            if (!idObatSet.add(item.getIdObat())) {
                Obat obat = obatRepository.findById(item.getIdObat()).orElse(null);
                String nama = (obat != null) ? obat.getNamaObat() : item.getIdObat();
                throw new IllegalArgumentException("Obat '" + nama + "' dipilih lebih dari satu kali dalam faktur ini. Silakan gabungkan jumlahnya.");
            }
        }

        // 3. Buat nomor faktur pembelian & siapkan urutan ID detail + batch pasokan
        String noFaktur = generateNoFaktur();
        long nextDetailSeq = IdGeneratorHelper.cariNomorTerakhir(PREFIX_DETAIL_BELI, pembelianRepository.findAllDetailIds()) + 1;
        long nextPasokanSeq = IdGeneratorHelper.cariNomorTerakhir(PREFIX_PASOKAN, pasokanRepository.findAllIds()) + 1;

        Pembelian pembelian = new Pembelian();
        pembelian.setNoFakturBeli(noFaktur);
        pembelian.setTglPembelian(form.getTglPembelian());
        pembelian.setSupplier(supplier);

        BigDecimal totalBayar = BigDecimal.ZERO;

        // 4. Proses perhitungan subtotal, penambahan stok, pembaruan harga beli, dan pencatatan batch pasokan supplier
        int urutBaris = 1;
        for (DetailPembelianItem item : items) {
            Obat obat = obatRepository.findById(item.getIdObat())
                    .orElseThrow(() -> new IllegalArgumentException("Obat dengan ID '" + item.getIdObat() + "' tidak ditemukan"));

            BigDecimal subtotal = item.getHargaBeli().multiply(BigDecimal.valueOf(item.getJumlah()));
            totalBayar = totalBayar.add(subtotal);

            DetailPembelian detail = new DetailPembelian();
            detail.setIdDetailBeli(IdGeneratorHelper.formatId(PREFIX_DETAIL_BELI, nextDetailSeq++));
            detail.setPembelian(pembelian);
            detail.setObat(obat);
            detail.setHargaBeli(item.getHargaBeli());
            detail.setJumlah(item.getJumlah());
            detail.setSubtotal(subtotal);
            detail.setTglKadaluarsa(item.getTglKadaluarsa());
            pembelian.tambahDetail(detail);

            // Mutasi: stok obat bertambah sebanyak jumlah pembelian
            int stokLama = (obat.getStok() != null) ? obat.getStok() : 0;
            obat.setStok(stokLama + item.getJumlah());
            obat.setHargaBeli(item.getHargaBeli());
            obatRepository.save(obat);

            // Catat batch pasokan baru di pasokan_supplier dengan tanggal kadaluarsa per batch
            String idPasokan = IdGeneratorHelper.formatId(PREFIX_PASOKAN, nextPasokanSeq++);
            PasokanSupplier pasokan = new PasokanSupplier();
            pasokan.setIdPasokan(idPasokan);
            pasokan.setSupplier(supplier);
            pasokan.setObat(obat);
            pasokan.setPembelian(pembelian);
            pasokan.setNoBatch("BTH-" + noFaktur + "-" + urutBaris++);
            pasokan.setTglMasuk(form.getTglPembelian());
            pasokan.setTglKadaluarsa(item.getTglKadaluarsa());
            pasokan.setJumlahAwal(item.getJumlah());
            pasokan.setStokSisa(item.getJumlah());
            pasokanRepository.save(pasokan);
        }

        pembelian.setTotalBayar(totalBayar);
        return pembelianRepository.save(pembelian);
    }
}
