package com.tokoobat.tokoobat.repository;

import com.tokoobat.tokoobat.model.PasokanSupplier;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PasokanSupplierRepository extends JpaRepository<PasokanSupplier, String> {

    // Mengambil seluruh ID pasokan untuk pembuatan ID otomatis PASxxx
    @Query("SELECT ps.idPasokan FROM PasokanSupplier ps")
    List<String> findAllIds();

    // Mengambil semua data pasokan per supplier beserta informasi obat
    @Query("SELECT ps FROM PasokanSupplier ps " +
           "JOIN FETCH ps.obat " +
           "JOIN FETCH ps.supplier " +
           "WHERE ps.supplier.idSupplier = :idSupplier " +
           "ORDER BY ps.tglKadaluarsa ASC, ps.idPasokan ASC")
    List<PasokanSupplier> findBySupplierIdWithDetails(@Param("idSupplier") String idSupplier);

    // Mengambil semua data pasokan untuk obat tertentu (urut kedaluwarsa terdekat)
    @Query("SELECT ps FROM PasokanSupplier ps " +
           "JOIN FETCH ps.supplier " +
           "WHERE ps.obat.idObat = :idObat " +
           "ORDER BY ps.tglKadaluarsa ASC, ps.idPasokan ASC")
    List<PasokanSupplier> findByObatIdWithSupplier(@Param("idObat") String idObat);

    // Mengambil batch pasokan yang masih layak jual (stok > 0 dan belum kadaluarsa) dengan urutan FEFO + kunci baris
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ps FROM PasokanSupplier ps " +
           "WHERE ps.obat.idObat = :idObat AND ps.stokSisa > 0 AND ps.tglKadaluarsa > :hariIni " +
           "ORDER BY ps.tglKadaluarsa ASC, ps.idPasokan ASC")
    List<PasokanSupplier> findBatchLayakJualForUpdate(@Param("idObat") String idObat,
                                                      @Param("hariIni") LocalDate hariIni);

    // Mengambil batch pasokan untuk retur (memprioritaskan batch milik supplier tujuan & kedaluwarsa terdekat)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ps FROM PasokanSupplier ps " +
           "WHERE ps.obat.idObat = :idObat AND ps.stokSisa > 0 " +
           "ORDER BY CASE WHEN ps.supplier.idSupplier = :idSupplier THEN 0 ELSE 1 END, ps.tglKadaluarsa ASC, ps.idPasokan ASC")
    List<PasokanSupplier> findBatchUntukReturForUpdate(@Param("idObat") String idObat,
                                                       @Param("idSupplier") String idSupplier);

    // Menghitung jumlah batch aktif (stok_sisa > 0) yang sudah melewati/sama dengan tanggal kadaluarsa
    @Query("SELECT COUNT(ps) FROM PasokanSupplier ps WHERE ps.stokSisa > 0 AND ps.tglKadaluarsa <= :hariIni")
    long countBatchKadaluarsa(@Param("hariIni") LocalDate hariIni);

    // Menghitung jumlah batch aktif (stok_sisa > 0) yang hampir kadaluarsa (dalam rentang N hari ke depan)
    @Query("SELECT COUNT(ps) FROM PasokanSupplier ps WHERE ps.stokSisa > 0 AND ps.tglKadaluarsa > :hariIni AND ps.tglKadaluarsa <= :batas")
    long countBatchHampirKadaluarsa(@Param("hariIni") LocalDate hariIni, @Param("batas") LocalDate batas);

    // Mengambil daftar batch aktif yang sudah kadaluarsa atau mendekati kadaluarsa untuk notifikasi/dashboard
    @Query("SELECT ps FROM PasokanSupplier ps " +
           "JOIN FETCH ps.obat " +
           "JOIN FETCH ps.supplier " +
           "WHERE ps.stokSisa > 0 AND ps.tglKadaluarsa <= :batas " +
           "ORDER BY ps.tglKadaluarsa ASC, ps.stokSisa ASC")
    List<PasokanSupplier> findBatchPerluPerhatian(@Param("batas") LocalDate batas);

    // Mengambil tanggal kadaluarsa terdekat (stok > 0) per ID obat untuk tampilan katalog
    @Query("SELECT ps.obat.idObat, MIN(ps.tglKadaluarsa) FROM PasokanSupplier ps " +
           "WHERE ps.stokSisa > 0 GROUP BY ps.obat.idObat")
    List<Object[]> findEarliestExpiryPerObat();

    // Menghitung total stok layak jual (batch belum kadaluarsa) per ID obat
    @Query("SELECT ps.obat.idObat, COALESCE(SUM(ps.stokSisa), 0) FROM PasokanSupplier ps " +
           "WHERE ps.stokSisa > 0 AND ps.tglKadaluarsa > :hariIni GROUP BY ps.obat.idObat")
    List<Object[]> findStokLayakJualPerObat(@Param("hariIni") LocalDate hariIni);

    // Menghitung ringkasan jumlah batch kadaluarsa per ID supplier
    @Query("SELECT ps.supplier.idSupplier, " +
           "SUM(CASE WHEN ps.stokSisa > 0 AND ps.tglKadaluarsa <= :hariIni THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN ps.stokSisa > 0 AND ps.tglKadaluarsa > :hariIni AND ps.tglKadaluarsa <= :batas THEN 1 ELSE 0 END), " +
           "COUNT(ps) " +
           "FROM PasokanSupplier ps GROUP BY ps.supplier.idSupplier")
    List<Object[]> findRingkasanBatchPerSupplier(@Param("hariIni") LocalDate hariIni,
                                                 @Param("batas") LocalDate batas);
}
