package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.DetailPenjualanItem;
import com.tokoobat.tokoobat.dto.PenjualanForm;
import com.tokoobat.tokoobat.model.DetailPenjualan;
import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.model.Pelanggan;
import com.tokoobat.tokoobat.model.Penjualan;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.PelangganRepository;
import com.tokoobat.tokoobat.repository.PenjualanRepository;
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
class PenjualanServiceTest {

    @Mock
    private PenjualanRepository penjualanRepository;

    @Mock
    private ObatRepository obatRepository;

    @Mock
    private PelangganRepository pelangganRepository;

    @InjectMocks
    private PenjualanService penjualanService;

    private Pelanggan pelanggan;
    private Obat obat;

    @BeforeEach
    void setUp() {
        pelanggan = new Pelanggan();
        pelanggan.setIdPelanggan("PLG001");
        pelanggan.setNamaPelanggan("Budi Santoso");

        obat = new Obat();
        obat.setIdObat("OBT001");
        obat.setNamaObat("Paracetamol 500mg");
        obat.setHargaBeli(new BigDecimal("3000.00"));
        obat.setHargaJual(new BigDecimal("5000.00"));
        obat.setStok(20);
        obat.setTglKadaluarsa(LocalDate.now().plusMonths(6));
    }

    @Test
    @DisplayName("Penjualan berhasil: stok berkurang, subtotal/laba/total benar, snapshot harga benar")
    void testSimpan_Berhasil_StokBerkurang_SubtotalLabaTotalDanSnapshotBenar() {
        // Arrange
        PenjualanForm form = new PenjualanForm();
        form.setIdPelanggan("PLG001");
        form.setTglPenjualan(LocalDate.now());

        DetailPenjualanItem item = new DetailPenjualanItem();
        item.setIdObat("OBT001");
        item.setJumlah(4);
        form.setItems(List.of(item));

        when(pelangganRepository.findById("PLG001")).thenReturn(Optional.of(pelanggan));
        when(penjualanRepository.findNoFakturByPrefix(anyString())).thenReturn(Collections.emptyList());
        when(obatRepository.findByIdForUpdate("OBT001")).thenReturn(Optional.of(obat));
        when(penjualanRepository.save(any(Penjualan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Penjualan hasil = penjualanService.simpan(form);

        // Assert: 1. Stok obat berkurang dari 20 menjadi 16
        assertEquals(16, obat.getStok(), "Stok obat harus berkurang sebanyak jumlah terjual");
        verify(obatRepository).save(obat);

        // Assert: 2. Perhitungan Total Bayar & Total Laba benar
        // Total bayar: 4 * 5.000 = 20.000
        assertEquals(new BigDecimal("20000.00"), hasil.getTotalBayar());
        // Total laba: (5.000 - 3.000) * 4 = 8.000
        assertEquals(new BigDecimal("8000.00"), hasil.getTotalLaba());

        // Assert: 3. Snapshot harga pada detail benar
        assertEquals(1, hasil.getDaftarDetail().size());
        DetailPenjualan detail = hasil.getDaftarDetail().get(0);
        assertEquals(new BigDecimal("3000.00"), detail.getHargaBeli(), "Snapshot harga beli harus sesuai obat di database");
        assertEquals(new BigDecimal("5000.00"), detail.getHargaJual(), "Snapshot harga jual harus sesuai obat di database");
        assertEquals(new BigDecimal("20000.00"), detail.getSubtotal());
        assertEquals(new BigDecimal("8000.00"), detail.getLaba());
        assertEquals(4, detail.getJumlah());

        verify(penjualanRepository).save(any(Penjualan.class));
    }

    @Test
    @DisplayName("Penjualan gagal: menolak transaksi jika jumlah melebihi stok yang tersedia")
    void testSimpan_MenolakJumlahMelebihiStok() {
        // Arrange
        obat.setStok(5);

        PenjualanForm form = new PenjualanForm();
        form.setIdPelanggan("PLG001");
        form.setTglPenjualan(LocalDate.now());

        DetailPenjualanItem item = new DetailPenjualanItem();
        item.setIdObat("OBT001");
        item.setJumlah(10); // Melebihi stok 5
        form.setItems(List.of(item));

        when(pelangganRepository.findById("PLG001")).thenReturn(Optional.of(pelanggan));
        when(penjualanRepository.findNoFakturByPrefix(anyString())).thenReturn(Collections.emptyList());
        when(obatRepository.findByIdForUpdate("OBT001")).thenReturn(Optional.of(obat));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            penjualanService.simpan(form);
        });

        assertTrue(exception.getMessage().contains("tidak mencukupi"),
                "Pesan error harus menginformasikan bahwa stok tidak mencukupi");
        verify(penjualanRepository, never()).save(any(Penjualan.class));
    }

    @Test
    @DisplayName("Penjualan gagal: menolak transaksi jika obat sudah kadaluarsa")
    void testSimpan_MenolakObatKadaluarsa() {
        // Arrange
        obat.setTglKadaluarsa(LocalDate.now().minusDays(1)); // Sudah lewat hari ini

        PenjualanForm form = new PenjualanForm();
        form.setIdPelanggan("PLG001");
        form.setTglPenjualan(LocalDate.now());

        DetailPenjualanItem item = new DetailPenjualanItem();
        item.setIdObat("OBT001");
        item.setJumlah(1);
        form.setItems(List.of(item));

        when(pelangganRepository.findById("PLG001")).thenReturn(Optional.of(pelanggan));
        when(penjualanRepository.findNoFakturByPrefix(anyString())).thenReturn(Collections.emptyList());
        when(obatRepository.findByIdForUpdate("OBT001")).thenReturn(Optional.of(obat));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            penjualanService.simpan(form);
        });

        assertTrue(exception.getMessage().contains("kadaluarsa"),
                "Pesan error harus menyebutkan bahwa obat sudah kadaluarsa");
        verify(penjualanRepository, never()).save(any(Penjualan.class));
    }

    @Test
    @DisplayName("Penjualan gagal: menolak jika ada obat duplikat dalam satu faktur")
    void testSimpan_MenolakObatGanda() {
        // Arrange
        PenjualanForm form = new PenjualanForm();
        form.setIdPelanggan("PLG001");
        form.setTglPenjualan(LocalDate.now());

        DetailPenjualanItem item1 = new DetailPenjualanItem();
        item1.setIdObat("OBT001");
        item1.setJumlah(2);

        DetailPenjualanItem item2 = new DetailPenjualanItem();
        item2.setIdObat("OBT001"); // Obat yang sama berulang
        item2.setJumlah(3);

        List<DetailPenjualanItem> items = new ArrayList<>();
        items.add(item1);
        items.add(item2);
        form.setItems(items);

        when(pelangganRepository.findById("PLG001")).thenReturn(Optional.of(pelanggan));
        when(obatRepository.findById("OBT001")).thenReturn(Optional.of(obat));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            penjualanService.simpan(form);
        });

        assertTrue(exception.getMessage().contains("lebih dari satu kali"),
                "Pesan error harus menolak obat yang dipilih berulang kali");
        verify(obatRepository, never()).findByIdForUpdate(anyString());
        verify(penjualanRepository, never()).save(any(Penjualan.class));
    }
}
