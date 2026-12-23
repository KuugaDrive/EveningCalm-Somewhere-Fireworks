package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.DetailPenjualanItem;
import com.tokoobat.tokoobat.dto.PenjualanForm;
import com.tokoobat.tokoobat.model.DetailPenjualan;
import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.model.PasokanSupplier;
import com.tokoobat.tokoobat.model.Pelanggan;
import com.tokoobat.tokoobat.model.Penjualan;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.PasokanSupplierRepository;
import com.tokoobat.tokoobat.repository.PelangganRepository;
import com.tokoobat.tokoobat.repository.PenjualanRepository;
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
public class PenjualanService {

    private static final String PREFIX_PENJUALAN = "TRX";
    private static final String PREFIX_DETAIL_JUAL = "DTL";

    private final PenjualanRepository penjualanRepository;
    private final ObatRepository obatRepository;
    private final PelangganRepository pelangganRepository;
    private final PasokanSupplierRepository pasokanRepository;

    // Constructor injection
    public PenjualanService(PenjualanRepository penjualanRepository,
                            ObatRepository obatRepository,
                            PelangganRepository pelangganRepository,
                            PasokanSupplierRepository pasokanRepository) {
        this.penjualanRepository = penjualanRepository;
        this.obatRepository = obatRepository;
        this.pelangganRepository = pelangganRepository;
        this.pasokanRepository = pasokanRepository;
    }

    // Mengambil seluruh riwayat penjualan (urut terbaru) dengan filter tanggal opsional
    @Transactional(readOnly = true)
    public List<Penjualan> cariSemua(LocalDate tglMulai, LocalDate tglSelesai) {
        return penjualanRepository.cariDenganFilterTanggal(tglMulai, tglSelesai);
    }

    // Mengambil rincian penjualan lengkap berdasarkan nomor faktur
    @Transactional(readOnly = true)
    public Optional<Penjualan> cariBerdasarkanNoFaktur(String noFaktur) {
        return penjualanRepository.findByNoFakturWithDetail(noFaktur);
    }

    // Menghasilkan nomor transaksi otomatis berurutan dengan format TRX001 .. TRX1000
    @Transactional(readOnly = true)
    public String generateNoFaktur() {
        return IdGeneratorHelper.generateNextId(PREFIX_PENJUALAN, penjualanRepository.findAllNoFaktur());
    }

    // Menyimpan transaksi penjualan dalam 1 transaksi atomik dengan pengecekan kadaluarsa per batch supplier (FEFO)
    public Penjualan simpan(PenjualanForm form) {
        // 1. Validasi keberadaan pelanggan
        Pelanggan pelanggan = pelangganRepository.findById(form.getIdPelanggan())
                .orElseThrow(() -> new IllegalArgumentException("Pelanggan yang dipilih tidak ditemukan"));

        // 2. Validasi kelengkapan baris detail obat
        List<DetailPenjualanItem> items = form.getItems();
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Penjualan harus memiliki minimal 1 baris obat");
        }

        // Cek obat duplikat dalam satu faktur
        Set<String> idObatSet = new HashSet<>();
        for (DetailPenjualanItem item : items) {
            if (item.getIdObat() == null || item.getIdObat().trim().isEmpty()) {
                throw new IllegalArgumentException("Semua baris penjualan harus memilih obat");
            }
            if (item.getJumlah() == null || item.getJumlah() <= 0) {
                throw new IllegalArgumentException("Jumlah obat harus lebih dari 0");
            }

            if (!idObatSet.add(item.getIdObat())) {
                Obat obat = obatRepository.findById(item.getIdObat()).orElse(null);
                String nama = (obat != null) ? obat.getNamaObat() : item.getIdObat();
                throw new IllegalArgumentException("Obat '" + nama + "' dipilih lebih dari satu kali dalam faktur ini. Silakan gabungkan jumlahnya.");
            }
        }

        // 3. Buat nomor transaksi & siapkan ID detail otomatis
        String noFaktur = generateNoFaktur();
        long nextDetailSeq = IdGeneratorHelper.cariNomorTerakhir(PREFIX_DETAIL_JUAL, penjualanRepository.findAllDetailIds()) + 1;

        Penjualan penjualan = new Penjualan();
        penjualan.setNoFakturJual(noFaktur);
        penjualan.setTglPenjualan(form.getTglPenjualan());
        penjualan.setPelanggan(pelanggan);

        BigDecimal totalBayar = BigDecimal.ZERO;
        BigDecimal totalLaba = BigDecimal.ZERO;
        LocalDate hariIni = LocalDate.now();

        // 4. Proses setiap item: kunci obat & batch aktif dari pasokan_supplier, terapkan FEFO
        for (DetailPenjualanItem item : items) {
            Obat obat = obatRepository.findByIdForUpdate(item.getIdObat())
                    .orElseThrow(() -> new IllegalArgumentException("Obat dengan ID '" + item.getIdObat() + "' tidak ditemukan"));

            // Ambil batch yang masih layak jual (stok > 0 dan tgl_kadaluarsa > hari ini) urut FEFO
            List<PasokanSupplier> batchLayak = pasokanRepository.findBatchLayakJualForUpdate(item.getIdObat(), hariIni);
            int stokLayakJual = batchLayak.stream()
                    .mapToInt(b -> b.getStokSisa() != null ? b.getStokSisa() : 0)
                    .sum();

            if (stokLayakJual <= 0) {
                throw new IllegalArgumentException("Obat '" + obat.getNamaObat() + "' sudah kadaluarsa di semua batch atau stok layak jual habis.");
            }

            if (item.getJumlah() > stokLayakJual) {
                throw new IllegalArgumentException("Stok layak jual obat '" + obat.getNamaObat() + "' tidak mencukupi (tersedia belum kadaluarsa: " +
                        stokLayakJual + ", diminta: " + item.getJumlah() + ").");
            }

            // Kurangi stok pada batch pasokan supplier secara berurutan (FEFO: kadaluarsa terdekat keluar lebih dulu)
            int sisaPermintaan = item.getJumlah();
            for (PasokanSupplier batch : batchLayak) {
                if (sisaPermintaan <= 0) {
                    break;
                }
                int stokBatch = batch.getStokSisa();
                int ambil = Math.min(sisaPermintaan, stokBatch);
                batch.setStokSisa(stokBatch - ambil);
                pasokanRepository.save(batch);
                sisaPermintaan -= ambil;
            }

            // Ambil SNAPSHOT harga dari master obat di database
            BigDecimal hargaBeliSnapshot = obat.getHargaBeli();
            BigDecimal hargaJualSnapshot = obat.getHargaJual();

            BigDecimal jumlahDecimal = BigDecimal.valueOf(item.getJumlah());
            BigDecimal subtotal = hargaJualSnapshot.multiply(jumlahDecimal);
            BigDecimal laba = hargaJualSnapshot.subtract(hargaBeliSnapshot).multiply(jumlahDecimal);

            totalBayar = totalBayar.add(subtotal);
            totalLaba = totalLaba.add(laba);

            DetailPenjualan detail = new DetailPenjualan();
            detail.setIdDetailJual(IdGeneratorHelper.formatId(PREFIX_DETAIL_JUAL, nextDetailSeq++));
            detail.setPenjualan(penjualan);
            detail.setObat(obat);
            detail.setHargaBeli(hargaBeliSnapshot);
            detail.setHargaJual(hargaJualSnapshot);
            detail.setJumlah(item.getJumlah());
            detail.setSubtotal(subtotal);
            detail.setLaba(laba);

            penjualan.tambahDetail(detail);

            // Mutasi stok total di master obat
            int stokMasterLama = (obat.getStok() != null) ? obat.getStok() : 0;
            obat.setStok(Math.max(0, stokMasterLama - item.getJumlah()));
            obatRepository.save(obat);
        }

        penjualan.setTotalBayar(totalBayar);
        penjualan.setTotalLaba(totalLaba);

        return penjualanRepository.save(penjualan);
    }
}
