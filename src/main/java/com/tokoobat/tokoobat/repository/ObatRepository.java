package com.tokoobat.tokoobat.repository;

import com.tokoobat.tokoobat.model.Obat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ObatRepository extends JpaRepository<Obat, String> {

    // Penguncian PESSIMISTIC_WRITE (SELECT ... FOR UPDATE) untuk mencegah stok negatif akibat race condition kasir bersamaan
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Obat o WHERE o.idObat = :id")
    Optional<Obat> findByIdForUpdate(@Param("id") String id);

    // Pencarian berdasarkan nama obat ATAU kategori obat (case-insensitive)
    @Query("SELECT o FROM Obat o WHERE " +
           "LOWER(o.namaObat) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(o.kategori) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY o.namaObat ASC")
    List<Obat> cariBerdasarkanKeyword(@Param("keyword") String keyword);

    // Mengambil seluruh data obat dengan urutan nama alfabetis
    List<Obat> findAllByOrderByNamaObatAsc();

    // Menghitung jumlah obat dengan stok menipis (stok <= ambang batas)
    @Query("SELECT COUNT(o) FROM Obat o WHERE o.stok <= :stok")
    long countByStokKurangDariSamaDengan(@Param("stok") int stok);

    // Menghitung jumlah obat yang sudah kadaluarsa (tgl_kadaluarsa <= hari ini)
    @Query("SELECT COUNT(o) FROM Obat o WHERE o.tglKadaluarsa IS NOT NULL AND o.tglKadaluarsa <= :tanggal")
    long countByTglKadaluarsaKurangDariSamaDengan(@Param("tanggal") LocalDate tanggal);
}
