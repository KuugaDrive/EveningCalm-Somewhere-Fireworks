package com.tokoobat.tokoobat.repository;

import com.tokoobat.tokoobat.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SupplierRepository extends JpaRepository<Supplier, String> {

    // Mengambil seluruh ID supplier untuk pembuatan ID otomatis SUPxxx
    @Query("SELECT s.idSupplier FROM Supplier s")
    List<String> findAllIds();

    // Pencarian berdasarkan nama supplier (case-insensitive)
    @Query("SELECT s FROM Supplier s WHERE LOWER(s.namaSupplier) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY s.namaSupplier ASC")
    List<Supplier> cariBerdasarkanNama(@Param("keyword") String keyword);

    // Mengambil seluruh data supplier terurut berdasarkan nama alfabetis
    List<Supplier> findAllByOrderByNamaSupplierAsc();
}
