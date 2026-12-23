package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.PasokanForm;
import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.model.PasokanSupplier;
import com.tokoobat.tokoobat.model.Supplier;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.PasokanSupplierRepository;
import com.tokoobat.tokoobat.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mengelola data pasokan (batch & tanggal kedaluwarsa) yang dipasok oleh setiap supplier.
 */
@Service
@Transactional
public class PasokanSupplierService {

    public static final String PREFIX_PASOKAN = "PAS";

    private final PasokanSupplierRepository pasokanRepository;
    private final SupplierRepository supplierRepository;
    private final ObatRepository obatRepository;

    public PasokanSupplierService(PasokanSupplierRepository pasokanRepository,
                                  SupplierRepository supplierRepository,
                                  ObatRepository obatRepository) {
        this.pasokanRepository = pasokanRepository;
        this.supplierRepository = supplierRepository;
        this.obatRepository = obatRepository;
    }

    @Transactional(readOnly = true)
    public String generateNextId() {
        return IdGeneratorHelper.generateNextId(PREFIX_PASOKAN, pasokanRepository.findAllIds());
    }

    @Transactional(readOnly = true)
    public List<PasokanSupplier> cariBerdasarkanSupplier(String idSupplier) {
        return pasokanRepository.findBySupplierIdWithDetails(idSupplier);
    }

    @Transactional(readOnly = true)
    public List<PasokanSupplier> cariBerdasarkanObat(String idObat) {
        return pasokanRepository.findByObatIdWithSupplier(idObat);
    }

    @Transactional(readOnly = true)
    public Map<String, LocalDate> ambilPetaKadaluarsaTerdekat() {
        Map<String, LocalDate> map = new HashMap<>();
        for (Object[] row : pasokanRepository.findEarliestExpiryPerObat()) {
            map.put((String) row[0], (LocalDate) row[1]);
        }
        return map;
    }

    @Transactional(readOnly = true)
    public Map<String, Integer> ambilPetaStokLayakJual() {
        Map<String, Integer> map = new HashMap<>();
        for (Object[] row : pasokanRepository.findStokLayakJualPerObat(LocalDate.now())) {
            Number num = (Number) row[1];
            map.put((String) row[0], num != null ? num.intValue() : 0);
        }
        return map;
    }

    @Transactional(readOnly = true)
    public Map<String, long[]> ambilRingkasanPerSupplier() {
        LocalDate hariIni = LocalDate.now();
        LocalDate batas90 = hariIni.plusDays(90);
        Map<String, long[]> map = new HashMap<>();
        for (Object[] row : pasokanRepository.findRingkasanBatchPerSupplier(hariIni, batas90)) {
            String idSupplier = (String) row[0];
            long kadaluarsa = row[1] != null ? ((Number) row[1]).longValue() : 0L;
            long hampir = row[2] != null ? ((Number) row[2]).longValue() : 0L;
            long total = row[3] != null ? ((Number) row[3]).longValue() : 0L;
            map.put(idSupplier, new long[]{kadaluarsa, hampir, total});
        }
        return map;
    }

    // Menambahkan batch pasokan supplier langsung dan menyinkronkan total stok di master obat
    public PasokanSupplier simpanPasokanBaru(PasokanForm form) {
        Supplier supplier = supplierRepository.findById(form.getIdSupplier())
                .orElseThrow(() -> new IllegalArgumentException("Supplier tidak ditemukan"));
        Obat obat = obatRepository.findByIdForUpdate(form.getIdObat())
                .orElseThrow(() -> new IllegalArgumentException("Obat tidak ditemukan"));

        String nextId = generateNextId();
        PasokanSupplier ps = new PasokanSupplier();
        ps.setIdPasokan(nextId);
        ps.setSupplier(supplier);
        ps.setObat(obat);
        ps.setNoBatch((form.getNoBatch() != null && !form.getNoBatch().isBlank())
                ? form.getNoBatch().trim()
                : "BTH-" + nextId);
        ps.setTglMasuk(form.getTglMasuk() != null ? form.getTglMasuk() : LocalDate.now());
        ps.setTglKadaluarsa(form.getTglKadaluarsa());
        ps.setJumlahAwal(form.getJumlah());
        ps.setStokSisa(form.getJumlah());

        int stokLama = obat.getStok() != null ? obat.getStok() : 0;
        obat.setStok(stokLama + form.getJumlah());
        obatRepository.save(obat);

        return pasokanRepository.save(ps);
    }
}
