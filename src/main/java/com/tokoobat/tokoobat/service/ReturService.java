package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.DetailReturItem;
import com.tokoobat.tokoobat.dto.ReturForm;
import com.tokoobat.tokoobat.model.DetailRetur;
import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.model.PasokanSupplier;
import com.tokoobat.tokoobat.model.ReturObat;
import com.tokoobat.tokoobat.model.Supplier;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.PasokanSupplierRepository;
import com.tokoobat.tokoobat.repository.ReturRepository;
import com.tokoobat.tokoobat.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class ReturService {

    private static final String PREFIX_RETUR = "RTR";
    private static final String PREFIX_DETAIL_RETUR = "DTR";

    private final ReturRepository returRepository;
    private final ObatRepository obatRepository;
    private final SupplierRepository supplierRepository;
    private final PasokanSupplierRepository pasokanRepository;

    // Constructor injection
    public ReturService(ReturRepository returRepository,
                        ObatRepository obatRepository,
                        SupplierRepository supplierRepository,
                        PasokanSupplierRepository pasokanRepository) {
        this.returRepository = returRepository;
        this.obatRepository = obatRepository;
        this.supplierRepository = supplierRepository;
        this.pasokanRepository = pasokanRepository;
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

    // Menghasilkan nomor retur otomatis dengan format RTR001 .. RTR1000
    @Transactional(readOnly = true)
    public String generateNoRetur() {
        return IdGeneratorHelper.generateNextId(PREFIX_RETUR, returRepository.findAllNoRetur());
    }

    // Menyimpan transaksi pengembalian (retur) obat ke supplier dan mengurangi stok di master & batch supplier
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

        // 3. Buat nomor retur & siapkan ID detail otomatis
        String noRetur = generateNoRetur();
        long nextDetailSeq = IdGeneratorHelper.cariNomorTerakhir(PREFIX_DETAIL_RETUR, returRepository.findAllDetailIds()) + 1;

        ReturObat retur = new ReturObat();
        retur.setNoRetur(noRetur);
        retur.setTglRetur(form.getTglRetur());
        retur.setSupplier(supplier);
        retur.setKeterangan(form.getKeterangan());

        // 4. Proses pemotongan stok di master obat & batch pasokan supplier
        for (DetailReturItem item : items) {
            Obat obat = obatRepository.findByIdForUpdate(item.getIdObat())
                    .orElseThrow(() -> new IllegalArgumentException("Obat dengan ID '" + item.getIdObat() + "' tidak ditemukan"));

            int stokTersedia = (obat.getStok() != null) ? obat.getStok() : 0;
            if (item.getJumlah() > stokTersedia) {
                throw new IllegalArgumentException("Jumlah retur obat '" + obat.getNamaObat() + "' melebihi stok yang tersedia (stok apotek: " +
                        stokTersedia + ", ingin diretur: " + item.getJumlah() + ").");
            }

            // Kurangi juga stok sisa pada batch pasokan (memprioritaskan batch milik supplier tujuan & kedaluwarsa terdekat)
            List<PasokanSupplier> batches = pasokanRepository.findBatchUntukReturForUpdate(item.getIdObat(), form.getIdSupplier());
            int sisaRetur = item.getJumlah();
            for (PasokanSupplier batch : batches) {
                if (sisaRetur <= 0) {
                    break;
                }
                int stokBatch = batch.getStokSisa();
                int ambil = Math.min(sisaRetur, stokBatch);
                batch.setStokSisa(stokBatch - ambil);
                pasokanRepository.save(batch);
                sisaRetur -= ambil;
            }

            DetailRetur detail = new DetailRetur();
            detail.setIdDetailRetur(IdGeneratorHelper.formatId(PREFIX_DETAIL_RETUR, nextDetailSeq++));
            detail.setReturObat(retur);
            detail.setObat(obat);
            detail.setJumlah(item.getJumlah());
            retur.tambahDetail(detail);

            obat.setStok(stokTersedia - item.getJumlah());
            obatRepository.save(obat);
        }

        return returRepository.save(retur);
    }
}
