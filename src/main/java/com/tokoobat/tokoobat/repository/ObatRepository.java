package com.tokoobat.tokoobat.repository;

import com.tokoobat.tokoobat.model.Obat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ObatRepository extends JpaRepository<Obat, String> {
}