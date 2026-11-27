package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.DetailReturItem;
import com.tokoobat.tokoobat.dto.ReturForm;
import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.model.ReturObat;
import com.tokoobat.tokoobat.model.Supplier;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.ReturRepository;
import com.tokoobat.tokoobat.repository.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReturServiceTest {

    @Mock
    private ReturRepository returRepository;

    @Mock
    private ObatRepository obatRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private ReturService returService;

    private Supplier supplier;
    private Obat obat;

    @BeforeEach
    void setUp() {
        supplier = new Supplier();
        supplier.setIdSupplier("SUP001");
        supplier.setNamaSupplier("PT Kalbe Farma");

        obat = new Obat();
        obat.setIdObat("OBT001");
        obat.setNamaObat("Amoxicillin 500mg");
        obat.setStok(20);
    }

    @Test
    @DisplayName("Retur berhasil: stok obat di apotek berkurang")
    void testSimpan_Berhasil_StokBerkurang() {
        // Arrange
        ReturForm form = new ReturForm();
        form.setIdSupplier("SUP001");
        form.setTglRetur(LocalDate.now());
        form.setKeterangan("Kemasan rusak saat pengiriman");

        DetailReturItem item = new DetailReturItem();
        item.setIdObat("OBT001");
        item.setJumlah(5);
        form.setItems(List.of(item));

        when(supplierRepository.findById("SUP001")).thenReturn(Optional.of(supplier));
        when(returRepository.findNoReturByPrefix(anyString())).thenReturn(Collections.emptyList());
        when(obatRepository.findByIdForUpdate("OBT001")).thenReturn(Optional.of(obat));
        when(returRepository.save(any(ReturObat.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ReturObat hasil = returService.simpan(form);

        // Assert: Stok berkurang dari 20 - 5 = 15
        assertEquals(15, obat.getStok(), "Stok obat harus berkurang setelah diretur");
        verify(obatRepository).save(obat);

        assertNotNull(hasil);
        assertEquals(1, hasil.getDaftarDetail().size());
        assertEquals(5, hasil.getDaftarDetail().get(0).getJumlah());
        verify(returRepository).save(any(ReturObat.class));
    }

    @Test
    @DisplayName("Retur gagal: menolak retur jika jumlah melebihi stok yang ada")
    void testSimpan_MenolakJumlahMelebihiStok() {
        // Arrange
        obat.setStok(3); // Stok hanya 3

        ReturForm form = new ReturForm();
        form.setIdSupplier("SUP001");
        form.setTglRetur(LocalDate.now());
        form.setKeterangan("Kadaluarsa");

        DetailReturItem item = new DetailReturItem();
        item.setIdObat("OBT001");
        item.setJumlah(5); // Ingin retur 5
        form.setItems(List.of(item));

        when(supplierRepository.findById("SUP001")).thenReturn(Optional.of(supplier));
        when(returRepository.findNoReturByPrefix(anyString())).thenReturn(Collections.emptyList());
        when(obatRepository.findByIdForUpdate("OBT001")).thenReturn(Optional.of(obat));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            returService.simpan(form);
        });

        assertTrue(exception.getMessage().contains("melebihi stok yang tersedia"),
                "Pesan error harus menolak retur yang melebihi stok");
        verify(returRepository, never()).save(any(ReturObat.class));
    }

    @Test
    @DisplayName("Retur gagal: menolak jika ada obat ganda dalam satu transaksi retur")
    void testSimpan_MenolakObatGanda() {
        // Arrange
        ReturForm form = new ReturForm();
        form.setIdSupplier("SUP001");
        form.setTglRetur(LocalDate.now());
        form.setKeterangan("Rusak");

        DetailReturItem item1 = new DetailReturItem();
        item1.setIdObat("OBT001");
        item1.setJumlah(2);

        DetailReturItem item2 = new DetailReturItem();
        item2.setIdObat("OBT001"); // Duplikat
        item2.setJumlah(3);

        List<DetailReturItem> items = new ArrayList<>();
        items.add(item1);
        items.add(item2);
        form.setItems(items);

        when(supplierRepository.findById("SUP001")).thenReturn(Optional.of(supplier));
        when(obatRepository.findById("OBT001")).thenReturn(Optional.of(obat));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            returService.simpan(form);
        });

        assertTrue(exception.getMessage().contains("lebih dari satu kali"));
        verify(obatRepository, never()).findByIdForUpdate(anyString());
        verify(returRepository, never()).save(any(ReturObat.class));
    }
}
