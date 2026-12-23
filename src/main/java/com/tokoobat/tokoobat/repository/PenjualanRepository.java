package com.tokoobat.tokoobat.repository;

import com.tokoobat.tokoobat.model.Penjualan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PenjualanRepository extends JpaRepository<Penjualan, String> {

    // Menghitung total penjualan hari ini (untuk dashboard)
    @Query("SELECT COALESCE(SUM(p.totalBayar), 0) FROM Penjualan p WHERE p.tglPenjualan = :tanggal")
    BigDecimal sumTotalBayarByTglPenjualan(@Param("tanggal") LocalDate tanggal);

    // Mengambil seluruh nomor faktur penjualan untuk pembuatan ID otomatis TRXxxx
    @Query("SELECT p.noFakturJual FROM Penjualan p")
    List<String> findAllNoFaktur();

    // Mengambil seluruh ID detail penjualan untuk pembuatan ID otomatis DTLxxx
    @Query("SELECT d.idDetailJual FROM DetailPenjualan d")
    List<String> findAllDetailIds();

    // Mengambil daftar penjualan dengan filter rentang tanggal opsional
    @Query("SELECT p FROM Penjualan p " +
           "LEFT JOIN FETCH p.pelanggan " +
           "WHERE (:tglMulai IS NULL OR p.tglPenjualan >= :tglMulai) AND " +
           "(:tglSelesai IS NULL OR p.tglPenjualan <= :tglSelesai) " +
           "ORDER BY p.tglPenjualan DESC, p.noFakturJual DESC")
    List<Penjualan> cariDenganFilterTanggal(@Param("tglMulai") LocalDate tglMulai,
                                            @Param("tglSelesai") LocalDate tglSelesai);

    // Mengambil detail lengkap penjualan beserta relasi pelanggan dan detail obat
    @Query("SELECT DISTINCT p FROM Penjualan p " +
           "LEFT JOIN FETCH p.pelanggan " +
           "LEFT JOIN FETCH p.daftarDetail d " +
           "LEFT JOIN FETCH d.obat " +
           "WHERE p.noFakturJual = :noFaktur")
    Optional<Penjualan> findByNoFakturWithDetail(@Param("noFaktur") String noFaktur);
}
