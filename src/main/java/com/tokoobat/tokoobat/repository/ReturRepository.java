package com.tokoobat.tokoobat.repository;

import com.tokoobat.tokoobat.model.ReturObat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReturRepository extends JpaRepository<ReturObat, String> {

    // Mengambil seluruh nomor retur untuk pembuatan ID otomatis RTRxxx
    @Query("SELECT r.noRetur FROM ReturObat r")
    List<String> findAllNoRetur();

    // Mengambil seluruh ID detail retur untuk pembuatan ID otomatis DTRxxx
    @Query("SELECT d.idDetailRetur FROM DetailRetur d")
    List<String> findAllDetailIds();

    // Mengambil daftar transaksi retur dengan filter rentang tanggal opsional
    @Query("SELECT r FROM ReturObat r " +
           "LEFT JOIN FETCH r.supplier " +
           "WHERE (:tglMulai IS NULL OR r.tglRetur >= :tglMulai) AND " +
           "(:tglSelesai IS NULL OR r.tglRetur <= :tglSelesai) " +
           "ORDER BY r.tglRetur DESC, r.noRetur DESC")
    List<ReturObat> cariDenganFilterTanggal(@Param("tglMulai") LocalDate tglMulai,
                                            @Param("tglSelesai") LocalDate tglSelesai);

    // Mengambil detail lengkap transaksi retur beserta supplier dan daftar detail obat
    @Query("SELECT DISTINCT r FROM ReturObat r " +
           "LEFT JOIN FETCH r.supplier " +
           "LEFT JOIN FETCH r.daftarDetail d " +
           "LEFT JOIN FETCH d.obat " +
           "WHERE r.noRetur = :noRetur")
    Optional<ReturObat> findByNoReturWithDetail(@Param("noRetur") String noRetur);
}
