package com.tokoobat.tokoobat.repository;

import com.tokoobat.tokoobat.model.Pelanggan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PelangganRepository extends JpaRepository<Pelanggan, String> {

    // Mengambil seluruh ID pelanggan untuk pembuatan ID otomatis PLGxxx
    @Query("SELECT p.idPelanggan FROM Pelanggan p")
    List<String> findAllIds();

    // Pencarian berdasarkan nama pelanggan (case-insensitive)
    @Query("SELECT p FROM Pelanggan p WHERE LOWER(p.namaPelanggan) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY p.namaPelanggan ASC")
    List<Pelanggan> cariBerdasarkanNama(@Param("keyword") String keyword);

    // Mengambil seluruh data pelanggan terurut berdasarkan nama alfabetis
    List<Pelanggan> findAllByOrderByNamaPelangganAsc();
}
