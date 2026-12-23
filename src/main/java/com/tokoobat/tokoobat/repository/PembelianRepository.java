package com.tokoobat.tokoobat.repository;

import com.tokoobat.tokoobat.model.Pembelian;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PembelianRepository extends JpaRepository<Pembelian, String> {

    // Mengambil seluruh nomor faktur pembelian untuk pembuatan ID otomatis BLIxxx
    @Query("SELECT p.noFakturBeli FROM Pembelian p")
    List<String> findAllNoFaktur();

    // Mengambil seluruh ID detail pembelian untuk pembuatan ID otomatis DTBxxx
    @Query("SELECT d.idDetailBeli FROM DetailPembelian d")
    List<String> findAllDetailIds();

    // Mengambil daftar pembelian dengan filter rentang tanggal opsional
    @Query("SELECT p FROM Pembelian p " +
           "LEFT JOIN FETCH p.supplier " +
           "WHERE (:tglMulai IS NULL OR p.tglPembelian >= :tglMulai) AND " +
           "(:tglSelesai IS NULL OR p.tglPembelian <= :tglSelesai) " +
           "ORDER BY p.tglPembelian DESC, p.noFakturBeli DESC")
    List<Pembelian> cariDenganFilterTanggal(@Param("tglMulai") LocalDate tglMulai,
                                            @Param("tglSelesai") LocalDate tglSelesai);

    // Mengambil data pembelian lengkap beserta supplier dan daftar detail obat
    @Query("SELECT DISTINCT p FROM Pembelian p " +
           "LEFT JOIN FETCH p.supplier " +
           "LEFT JOIN FETCH p.daftarDetail d " +
           "LEFT JOIN FETCH d.obat " +
           "WHERE p.noFakturBeli = :noFaktur")
    Optional<Pembelian> findByNoFakturWithDetail(@Param("noFaktur") String noFaktur);
}
