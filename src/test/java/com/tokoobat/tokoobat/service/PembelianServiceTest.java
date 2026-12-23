package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.dto.DetailPembelianItem;
import com.tokoobat.tokoobat.dto.PembelianForm;
import com.tokoobat.tokoobat.model.DetailPembelian;
import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.model.PasokanSupplier;
import com.tokoobat.tokoobat.model.Pembelian;
import com.tokoobat.tokoobat.model.Supplier;
import com.tokoobat.tokoobat.repository.ObatRepository;
import com.tokoobat.tokoobat.repository.PasokanSupplierRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PembelianServiceTest {

    @Mock
    private PembelianRepository pembelianRepository;

    @Mock
    private ObatRepository obatRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private PasokanSupplierRepository pasokanRepository;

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
    @DisplayName("Pembelian berhasil: ID otomatis BLI/DTB/PAS, stok bertambah, batch pasokan & kadaluarsa tercatat")
    void testSimpan_Berhasil_StokBertambah_TotalBenar_HargaBeliTerbarui() {
        // Arrange
        LocalDate tglExp = LocalDate.now().plusYears(1);
        PembelianForm form = new PembelianForm();
        form.setIdSupplier("SUP001");
        form.setTglPembelian(LocalDate.now());

        DetailPembelianItem item = new DetailPembelianItem();
        item.setIdObat("OBT001");
        item.setJumlah(15);
        item.setHargaBeli(new BigDecimal("3500.00"));
        item.setTglKadaluarsa(tglExp);
        form.setItems(List.of(item));

        when(supplierRepository.findById("SUP001")).thenReturn(Optional.of(supplier));
        when(pembelianRepository.findAllNoFaktur()).thenReturn(Collections.emptyList());
        when(pembelianRepository.findAllDetailIds()).thenReturn(Collections.emptyList());
        when(pasokanRepository.findAllIds()).thenReturn(Collections.emptyList());
        when(obatRepository.findById("OBT001")).thenReturn(Optional.of(obat));
        when(pembelianRepository.save(any(Pembelian.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(pasokanRepository.save(any(PasokanSupplier.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Pembelian hasil = pembelianService.simpan(form);

        // Assert: 1. ID Otomatis
        assertEquals("BLI001", hasil.getNoFakturBeli());

        // Assert: 2. Stok bertambah dari 10 + 15 = 25 & harga beli terbarui
        assertEquals(25, obat.getStok(), "Stok obat harus bertambah sebanyak jumlah pembelian");
        assertEquals(new BigDecimal("3500.00"), obat.getHargaBeli(), "Harga beli obat harus terbarui ke harga beli terbaru");
        verify(obatRepository).save(obat);

        // Assert: 3. Total bayar & detail ID + tanggal kadaluarsa benar
        assertEquals(new BigDecimal("52500.00"), hasil.getTotalBayar());
        assertEquals(1, hasil.getDaftarDetail().size());
        DetailPembelian detail = hasil.getDaftarDetail().get(0);
        assertEquals("DTB001", detail.getIdDetailBeli());
        assertEquals(tglExp, detail.getTglKadaluarsa());
        assertEquals(new BigDecimal("52500.00"), detail.getSubtotal());

        // Assert: 4. Batch pasokan supplier ikut tersimpan
        verify(pasokanRepository).save(argThat(ps ->
                "PAS001".equals(ps.getIdPasokan())
                        && tglExp.equals(ps.getTglKadaluarsa())
                        && Integer.valueOf(15).equals(ps.getStokSisa())
        ));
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
        item1.setTglKadaluarsa(LocalDate.now().plusYears(1));

        DetailPembelianItem item2 = new DetailPembelianItem();
        item2.setIdObat("OBT001");
        item2.setJumlah(5);
        item2.setHargaBeli(new BigDecimal("3000.00"));
        item2.setTglKadaluarsa(LocalDate.now().plusYears(1));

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
        item.setJumlah(0);
        item.setHargaBeli(new BigDecimal("3000.00"));
        item.setTglKadaluarsa(LocalDate.now().plusYears(1));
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
