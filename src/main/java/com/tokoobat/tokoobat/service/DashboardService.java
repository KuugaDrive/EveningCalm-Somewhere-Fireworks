package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.PenjualanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ObatRepository obatRepository;
    private final PenjualanRepository penjualanRepository;

    // Constructor injection sesuai aturan arsitektur
    public DashboardService(ObatRepository obatRepository, PenjualanRepository penjualanRepository) {
        this.obatRepository = obatRepository;
        this.penjualanRepository = penjualanRepository;
    }

    // Menghitung total varian/jenis obat yang terdaftar di database
    public long hitungTotalJenisObat() {
        return obatRepository.count();
    }

    // Menghitung jumlah obat yang stoknya menipis (stok <= 10)
    public long hitungObatStokMenipis() {
        return obatRepository.countByStokKurangDariSamaDengan(10);
    }

    // Menghitung jumlah obat yang telah kadaluarsa (tgl_kadaluarsa <= hari ini)
    public long hitungObatKadaluarsa() {
        return obatRepository.countByTglKadaluarsaKurangDariSamaDengan(LocalDate.now());
    }

    // Menghitung total nominal penjualan pada hari ini
    public BigDecimal hitungPenjualanHariIni() {
        BigDecimal total = penjualanRepository.sumTotalBayarByTglPenjualan(LocalDate.now());
        return (total != null) ? total : BigDecimal.ZERO;
    }
}
