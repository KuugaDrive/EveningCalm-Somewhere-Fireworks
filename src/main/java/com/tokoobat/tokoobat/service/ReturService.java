package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.DetailReturItem;
import com.tokoobat.tokoobat.dto.ReturForm;
import com.tokoobat.tokoobat.model.DetailRetur;
import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.model.ReturObat;
import com.tokoobat.tokoobat.model.Supplier;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.ReturRepository;
import com.tokoobat.tokoobat.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class ReturService {

    private final ReturRepository returRepository;
    private final ObatRepository obatRepository;
    private final SupplierRepository supplierRepository;

    // Constructor injection
    public ReturService(ReturRepository returRepository,
                        ObatRepository obatRepository,
                        SupplierRepository supplierRepository) {
        this.returRepository = returRepository;
        this.obatRepository = obatRepository;
        this.supplierRepository = supplierRepository;
    }

    // Mengambil seluruh riwayat retur obat (urut terbaru) dengan filter rentang tanggal
    @Transactional(readOnly = true)
    public List<ReturObat> cariSemua(LocalDate tglMulai, LocalDate tglSelesai) {
        return returRepository.cariDenganFilterTanggal(tglMulai, tglSelesai);
    }

    // Mencari rincian retur lengkap berdasarkan nomor retur
    @Transactional(readOnly = true)
    public Optional<ReturObat> cariBerdasarkanNoRetur(String noRetur) {
        return returRepository.findByNoReturWithDetail(noRetur);
    }

    // Menghasilkan nomor retur otomatis berurutan per hari dengan format RT-yyyyMMdd-NNN
    @Transactional(readOnly = true)
    public String generateNoRetur(LocalDate tanggal) {
        if (tanggal == null) {
            tanggal = LocalDate.now();
        }
        String prefix = "RT-" + tanggal.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        List<String> existingRetur = returRepository.findNoReturByPrefix(prefix);

        int nextSeq = 1;
        if (!existingRetur.isEmpty()) {
            String lastNo = existingRetur.get(0);
            try {
                String seqStr = lastNo.substring(lastNo.lastIndexOf('-') + 1);
                nextSeq = Integer.parseInt(seqStr) + 1;
            } catch (NumberFormatException ignored) {
                nextSeq = existingRetur.size() + 1;
            }
        }
        return String.format("%s%03d", prefix, nextSeq);
    }

    // Menyimpan transaksi pengembalian (retur) obat ke supplier dalam 1 transaksi atomik
    public ReturObat simpan(ReturForm form) {
        // 1. Validasi keberadaan supplier
        Supplier supplier = supplierRepository.findById(form.getIdSupplier())
                .orElseThrow(() -> new IllegalArgumentException("Supplier yang dipilih tidak ditemukan"));

        // 2. Validasi kelengkapan baris retur
        List<DetailReturItem> items = form.getItems();
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Retur obat harus memiliki minimal 1 baris obat");
        }

        // Cek duplikasi obat dalam satu formulir retur
        Set<String> idObatSet = new HashSet<>();
        for (DetailReturItem item : items) {
            if (item.getIdObat() == null || item.getIdObat().trim().isEmpty()) {
                throw new IllegalArgumentException("Semua baris retur harus memilih obat");
            }
            if (item.getJumlah() == null || item.getJumlah() <= 0) {
                throw new IllegalArgumentException("Jumlah retur obat harus lebih dari 0");
            }
            if (!idObatSet.add(item.getIdObat())) {
                Obat obat = obatRepository.findById(item.getIdObat()).orElse(null);
                String nama = (obat != null) ? obat.getNamaObat() : item.getIdObat();
                throw new IllegalArgumentException("Obat '" + nama + "' dipilih lebih dari satu kali dalam transaksi retur ini. Silakan gabungkan jumlahnya.");
            }
        }

        // 3. Buat nomor retur
        String noRetur = generateNoRetur(form.getTglRetur());

        ReturObat retur = new ReturObat();
        retur.setNoRetur(noRetur);
        retur.setTglRetur(form.getTglRetur());
        retur.setSupplier(supplier);
        retur.setKeterangan(form.getKeterangan());

        // 4. Proses pemotongan stok dengan penguncian PESSIMISTIC_WRITE
        for (DetailReturItem item : items) {
            // Penguncian PESSIMISTIC_WRITE agar aman dari persaingan data (race condition)
            Obat obat = obatRepository.findByIdForUpdate(item.getIdObat())
                    .orElseThrow(() -> new IllegalArgumentException("Obat dengan ID '" + item.getIdObat() + "' tidak ditemukan"));

            int stokTersedia = (obat.getStok() != null) ? obat.getStok() : 0;
            // Validasi: jumlah retur tidak boleh melebihi stok yang ada di apotek
            if (item.getJumlah() > stokTersedia) {
                throw new IllegalArgumentException("Jumlah retur obat '" + obat.getNamaObat() + "' melebihi stok yang tersedia (stok apotek: " +
                        stokTersedia + ", ingin diretur: " + item.getJumlah() + ").");
            }

            DetailRetur detail = new DetailRetur();
            detail.setReturObat(retur);
            detail.setObat(obat);
            detail.setJumlah(item.getJumlah());
            retur.tambahDetail(detail);

            // Mutasi: stok obat di apotek berkurang karena dikembalikan ke supplier
            obat.setStok(stokTersedia - item.getJumlah());
            obatRepository.save(obat);
        }

        return returRepository.save(retur);
    }
}
