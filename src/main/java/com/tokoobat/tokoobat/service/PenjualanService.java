package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.DetailPenjualanItem;
import com.tokoobat.tokoobat.dto.PenjualanForm;
import com.tokoobat.tokoobat.model.DetailPenjualan;
import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.model.Pelanggan;
import com.tokoobat.tokoobat.model.Penjualan;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.PelangganRepository;
import com.tokoobat.tokoobat.repository.PenjualanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class PenjualanService {

    private final PenjualanRepository penjualanRepository;
    private final ObatRepository obatRepository;
    private final PelangganRepository pelangganRepository;

    // Constructor injection
    public PenjualanService(PenjualanRepository penjualanRepository,
                            ObatRepository obatRepository,
                            PelangganRepository pelangganRepository) {
        this.penjualanRepository = penjualanRepository;
        this.obatRepository = obatRepository;
        this.pelangganRepository = pelangganRepository;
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

    // Menghasilkan nomor faktur otomatis berurutan per hari dengan format JL-yyyyMMdd-NNN
    @Transactional(readOnly = true)
    public String generateNoFaktur(LocalDate tanggal) {
        if (tanggal == null) {
            tanggal = LocalDate.now();
        }
        String prefix = "JL-" + tanggal.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        List<String> existingFaktur = penjualanRepository.findNoFakturByPrefix(prefix);

        int nextSeq = 1;
        if (!existingFaktur.isEmpty()) {
            String lastNo = existingFaktur.get(0);
            try {
                String seqStr = lastNo.substring(lastNo.lastIndexOf('-') + 1);
                nextSeq = Integer.parseInt(seqStr) + 1;
            } catch (NumberFormatException ignored) {
                nextSeq = existingFaktur.size() + 1;
            }
        }
        return String.format("%s%03d", prefix, nextSeq);
    }

    // Menyimpan transaksi penjualan dalam 1 transaksi database atomik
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

        // 3. Buat nomor faktur penjualan
        String noFaktur = generateNoFaktur(form.getTglPenjualan());

        Penjualan penjualan = new Penjualan();
        penjualan.setNoFakturJual(noFaktur);
        penjualan.setTglPenjualan(form.getTglPenjualan());
        penjualan.setPelanggan(pelanggan);

        BigDecimal totalBayar = BigDecimal.ZERO;
        BigDecimal totalLaba = BigDecimal.ZERO;
        LocalDate hariIni = LocalDate.now();

        // 4. Proses setiap item obat: penguncian PESSIMISTIC_WRITE, validasi kadaluarsa, stok, snapshot harga, dan laba
        for (DetailPenjualanItem item : items) {
            // Penguncian PESSIMISTIC_WRITE (SELECT ... FOR UPDATE) mengunci baris obat sampai transaksi ini selesai
            Obat obat = obatRepository.findByIdForUpdate(item.getIdObat())
                    .orElseThrow(() -> new IllegalArgumentException("Obat dengan ID '" + item.getIdObat() + "' tidak ditemukan"));

            // Validasi: Obat yang sudah kadaluarsa (tgl_kadaluarsa <= hari ini) tidak boleh dijual
            if (obat.getTglKadaluarsa() != null && !obat.getTglKadaluarsa().isAfter(hariIni)) {
                throw new IllegalArgumentException("Obat '" + obat.getNamaObat() + "' sudah kadaluarsa (" +
                        obat.getTglKadaluarsa() + ") dan tidak boleh dijual.");
            }

            // Validasi: Jumlah tidak melebihi stok yang tersedia
            int stokTersedia = (obat.getStok() != null) ? obat.getStok() : 0;
            if (item.getJumlah() > stokTersedia) {
                throw new IllegalArgumentException("Stok obat '" + obat.getNamaObat() + "' tidak mencukupi (stok tersedia: " +
                        stokTersedia + ", diminta: " + item.getJumlah() + ").");
            }

            // Ambil SNAPSHOT harga dari data obat di database (tidak bergantung input browser)
            BigDecimal hargaBeliSnapshot = obat.getHargaBeli();
            BigDecimal hargaJualSnapshot = obat.getHargaJual();

            // Hitung di server
            BigDecimal jumlahDecimal = BigDecimal.valueOf(item.getJumlah());
            BigDecimal subtotal = hargaJualSnapshot.multiply(jumlahDecimal);
            BigDecimal laba = hargaJualSnapshot.subtract(hargaBeliSnapshot).multiply(jumlahDecimal);

            totalBayar = totalBayar.add(subtotal);
            totalLaba = totalLaba.add(laba);

            DetailPenjualan detail = new DetailPenjualan();
            detail.setPenjualan(penjualan);
            detail.setObat(obat);
            detail.setHargaBeli(hargaBeliSnapshot);
            detail.setHargaJual(hargaJualSnapshot);
            detail.setJumlah(item.getJumlah());
            detail.setSubtotal(subtotal);
            detail.setLaba(laba);

            penjualan.tambahDetail(detail);

            // Mutasi: stok obat berkurang sebanyak jumlah penjualan
            obat.setStok(stokTersedia - item.getJumlah());
            obatRepository.save(obat);
        }

        penjualan.setTotalBayar(totalBayar);
        penjualan.setTotalLaba(totalLaba);

        return penjualanRepository.save(penjualan);
    }
}
