package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.DetailPembelianItem;
import com.tokoobat.tokoobat.dto.PembelianForm;
import com.tokoobat.tokoobat.model.DetailPembelian;
import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.model.Pembelian;
import com.tokoobat.tokoobat.model.Supplier;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.PembelianRepository;
import com.tokoobat.tokoobat.repository.SupplierRepository;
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
public class PembelianService {

    private final PembelianRepository pembelianRepository;
    private final ObatRepository obatRepository;
    private final SupplierRepository supplierRepository;

    // Constructor injection
    public PembelianService(PembelianRepository pembelianRepository,
                            ObatRepository obatRepository,
                            SupplierRepository supplierRepository) {
        this.pembelianRepository = pembelianRepository;
        this.obatRepository = obatRepository;
        this.supplierRepository = supplierRepository;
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

    // Menghasilkan nomor faktur otomatis berurutan per hari dengan format BL-yyyyMMdd-NNN
    @Transactional(readOnly = true)
    public String generateNoFaktur(LocalDate tanggal) {
        if (tanggal == null) {
            tanggal = LocalDate.now();
        }
        String prefix = "BL-" + tanggal.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        List<String> existingFaktur = pembelianRepository.findNoFakturByPrefix(prefix);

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

    // Menyimpan transaksi pembelian dalam 1 transaksi database atomik (rollback jika gagal)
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

            // Tolak jika obat yang sama dipilih berulang kali pada faktur yang sama
            if (!idObatSet.add(item.getIdObat())) {
                Obat obat = obatRepository.findById(item.getIdObat()).orElse(null);
                String nama = (obat != null) ? obat.getNamaObat() : item.getIdObat();
                throw new IllegalArgumentException("Obat '" + nama + "' dipilih lebih dari satu kali dalam faktur ini. Silakan gabungkan jumlahnya.");
            }
        }

        // 3. Buat nomor faktur pembelian
        String noFaktur = generateNoFaktur(form.getTglPembelian());

        Pembelian pembelian = new Pembelian();
        pembelian.setNoFakturBeli(noFaktur);
        pembelian.setTglPembelian(form.getTglPembelian());
        pembelian.setSupplier(supplier);

        BigDecimal totalBayar = BigDecimal.ZERO;

        // 4. Proses perhitungan subtotal, penambahan stok, dan update harga beli obat
        for (DetailPembelianItem item : items) {
            Obat obat = obatRepository.findById(item.getIdObat())
                    .orElseThrow(() -> new IllegalArgumentException("Obat dengan ID '" + item.getIdObat() + "' tidak ditemukan"));

            // Hitung subtotal di SERVER (subtotal = harga_beli x jumlah)
            BigDecimal subtotal = item.getHargaBeli().multiply(BigDecimal.valueOf(item.getJumlah()));
            totalBayar = totalBayar.add(subtotal);

            DetailPembelian detail = new DetailPembelian();
            detail.setPembelian(pembelian);
            detail.setObat(obat);
            detail.setHargaBeli(item.getHargaBeli());
            detail.setJumlah(item.getJumlah());
            detail.setSubtotal(subtotal);
            pembelian.tambahDetail(detail);

            // Mutasi: stok obat bertambah sebanyak jumlah pembelian
            int stokLama = (obat.getStok() != null) ? obat.getStok() : 0;
            obat.setStok(stokLama + item.getJumlah());

            // Perbarui harga beli obat menjadi harga beli terbaru dari faktur ini
            obat.setHargaBeli(item.getHargaBeli());

            obatRepository.save(obat);
        }

        pembelian.setTotalBayar(totalBayar);
        return pembelianRepository.save(pembelian);
    }
}
