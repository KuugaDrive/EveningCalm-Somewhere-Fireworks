package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.DetailPembelianItem;
import com.tokoobat.tokoobat.dto.PembelianForm;
import com.tokoobat.tokoobat.model.DetailPembelian;
import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.model.Pembelian;
import com.tokoobat.tokoobat.model.Supplier;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.PembelianRepository;
import com.tokoobat.tokoobat.repository.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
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
class PembelianServiceTest {

    @Mock
    private PembelianRepository pembelianRepository;

    @Mock
    private ObatRepository obatRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private PembelianService pembelianService;

    private Supplier supplier;
    private Obat obat;

    @BeforeEach
    void setUp() {
        supplier = new Supplier();
        supplier.setIdSupplier("SUP001");
        supplier.setNamaSupplier("PT Kimia Farma Trading");

        obat = new Obat();
        obat.setIdObat("OBT001");
        obat.setNamaObat("Paracetamol 500mg");
        obat.setHargaBeli(new BigDecimal("3000.00"));
        obat.setStok(10);
    }

    @Test
    @DisplayName("Pembelian berhasil: stok bertambah, total benar, harga beli obat terbarui")
    void testSimpan_Berhasil_StokBertambah_TotalBenar_HargaBeliTerbarui() {
        // Arrange
        PembelianForm form = new PembelianForm();
        form.setIdSupplier("SUP001");
        form.setTglPembelian(LocalDate.now());

        DetailPembelianItem item = new DetailPembelianItem();
        item.setIdObat("OBT001");
        item.setJumlah(15);
        item.setHargaBeli(new BigDecimal("3500.00")); // Harga beli baru naik dari 3000 ke 3500
        form.setItems(List.of(item));

        when(supplierRepository.findById("SUP001")).thenReturn(Optional.of(supplier));
        when(pembelianRepository.findNoFakturByPrefix(anyString())).thenReturn(Collections.emptyList());
        when(obatRepository.findById("OBT001")).thenReturn(Optional.of(obat));
        when(pembelianRepository.save(any(Pembelian.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Pembelian hasil = pembelianService.simpan(form);

        // Assert: 1. Stok bertambah dari 10 + 15 = 25
        assertEquals(25, obat.getStok(), "Stok obat harus bertambah sebanyak jumlah pembelian");

        // Assert: 2. Harga beli obat terbarui ke harga beli faktur terbaru (3500)
        assertEquals(new BigDecimal("3500.00"), obat.getHargaBeli(), "Harga beli obat harus terbarui ke harga beli terbaru");
        verify(obatRepository).save(obat);

        // Assert: 3. Total bayar benar: 15 * 3500 = 52500
        assertEquals(new BigDecimal("52500.00"), hasil.getTotalBayar());
        assertEquals(1, hasil.getDaftarDetail().size());
        DetailPembelian detail = hasil.getDaftarDetail().get(0);
        assertEquals(new BigDecimal("52500.00"), detail.getSubtotal());

        verify(pembelianRepository).save(any(Pembelian.class));
    }

    @Test
    @DisplayName("Pembelian gagal: menolak jika ada obat ganda dalam satu faktur")
    void testSimpan_MenolakObatGanda() {
        // Arrange
        PembelianForm form = new PembelianForm();
        form.setIdSupplier("SUP001");
        form.setTglPembelian(LocalDate.now());

        DetailPembelianItem item1 = new DetailPembelianItem();
        item1.setIdObat("OBT001");
        item1.setJumlah(10);
        item1.setHargaBeli(new BigDecimal("3000.00"));

        DetailPembelianItem item2 = new DetailPembelianItem();
        item2.setIdObat("OBT001"); // Duplikat
        item2.setJumlah(5);
        item2.setHargaBeli(new BigDecimal("3000.00"));

        List<DetailPembelianItem> items = new ArrayList<>();
        items.add(item1);
        items.add(item2);
        form.setItems(items);

        when(supplierRepository.findById("SUP001")).thenReturn(Optional.of(supplier));
        when(obatRepository.findById("OBT001")).thenReturn(Optional.of(obat));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            pembelianService.simpan(form);
        });

        assertTrue(exception.getMessage().contains("lebih dari satu kali"));
        verify(pembelianRepository, never()).save(any(Pembelian.class));
    }

    @Test
    @DisplayName("Pembelian gagal: menolak jika jumlah obat <= 0")
    void testSimpan_MenolakJumlahKurangDariSatu() {
        // Arrange
        PembelianForm form = new PembelianForm();
        form.setIdSupplier("SUP001");
        form.setTglPembelian(LocalDate.now());

        DetailPembelianItem item = new DetailPembelianItem();
        item.setIdObat("OBT001");
        item.setJumlah(0); // Invalid
        item.setHargaBeli(new BigDecimal("3000.00"));
        form.setItems(List.of(item));

        when(supplierRepository.findById("SUP001")).thenReturn(Optional.of(supplier));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            pembelianService.simpan(form);
        });

        assertTrue(exception.getMessage().contains("harus lebih dari 0"));
        verify(pembelianRepository, never()).save(any(Pembelian.class));
    }
}
