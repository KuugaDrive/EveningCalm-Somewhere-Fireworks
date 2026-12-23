package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.model.PasokanSupplier;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.PasokanSupplierRepository;
import com.tokoobat.tokoobat.repository.PenjualanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ObatRepository obatRepository;
    private final PenjualanRepository penjualanRepository;
    private final PasokanSupplierRepository pasokanRepository;

    // Constructor injection
    public DashboardService(ObatRepository obatRepository,
                            PenjualanRepository penjualanRepository,
                            PasokanSupplierRepository pasokanRepository) {
        this.obatRepository = obatRepository;
        this.penjualanRepository = penjualanRepository;
        this.pasokanRepository = pasokanRepository;
    }

    // Menghitung total varian/jenis obat yang terdaftar di database
    public long hitungTotalJenisObat() {
        return obatRepository.count();
    }

    // Menghitung jumlah obat yang stoknya menipis (stok <= 10)
    public long hitungObatStokMenipis() {
        return obatRepository.countByStokKurangDariSamaDengan(10);
    }

    // Menghitung jumlah batch pasokan supplier (stok > 0) yang telah kadaluarsa
    public long hitungBatchKadaluarsa() {
        return pasokanRepository.countBatchKadaluarsa(LocalDate.now());
    }

    // Menghitung jumlah batch pasokan supplier (stok > 0) yang hampir kadaluarsa (dalam 90 hari ke depan)
    public long hitungBatchHampirKadaluarsa() {
        LocalDate hariIni = LocalDate.now();
        return pasokanRepository.countBatchHampirKadaluarsa(hariIni, hariIni.plusDays(90));
    }

    // Menghitung total nominal penjualan pada hari ini
    public BigDecimal hitungPenjualanHariIni() {
        BigDecimal total = penjualanRepository.sumTotalBayarByTglPenjualan(LocalDate.now());
        return (total != null) ? total : BigDecimal.ZERO;
    }

    // Mengambil maksimal 6 batch pasokan supplier yang sudah kadaluarsa atau hampir kadaluarsa
    public List<PasokanSupplier> ambilBatchPerluPerhatian() {
        List<PasokanSupplier> semua = pasokanRepository.findBatchPerluPerhatian(LocalDate.now().plusDays(90));
        return semua.size() > 6 ? semua.subList(0, 6) : semua;
    }
}
