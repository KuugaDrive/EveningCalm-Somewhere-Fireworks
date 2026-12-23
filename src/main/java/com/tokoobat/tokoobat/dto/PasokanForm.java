package com.tokoobat.tokoobat.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Form DTO untuk menambah / memperbarui data pasokan (batch & tanggal kadaluarsa) pada supplier.
 */
public class PasokanForm {

    private String idPasokan;

    @NotBlank(message = "Supplier harus dipilih")
    private String idSupplier;

    @NotBlank(message = "Obat harus dipilih")
    private String idObat;

    private String noBatch;

    @NotNull(message = "Tanggal masuk wajib diisi")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglMasuk;

    @NotNull(message = "Tanggal kadaluarsa wajib diisi")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglKadaluarsa;

    @NotNull(message = "Jumlah stok pasokan wajib diisi")
    @Min(value = 1, message = "Jumlah minimal 1 unit")
    private Integer jumlah;

    public String getIdPasokan() { return idPasokan; }
    public void setIdPasokan(String idPasokan) { this.idPasokan = idPasokan; }

    public String getIdSupplier() { return idSupplier; }
    public void setIdSupplier(String idSupplier) { this.idSupplier = idSupplier; }

    public String getIdObat() { return idObat; }
    public void setIdObat(String idObat) { this.idObat = idObat; }

    public String getNoBatch() { return noBatch; }
    public void setNoBatch(String noBatch) { this.noBatch = noBatch; }

    public LocalDate getTglMasuk() { return tglMasuk; }
    public void setTglMasuk(LocalDate tglMasuk) { this.tglMasuk = tglMasuk; }

    public LocalDate getTglKadaluarsa() { return tglKadaluarsa; }
    public void setTglKadaluarsa(LocalDate tglKadaluarsa) { this.tglKadaluarsa = tglKadaluarsa; }

    public Integer getJumlah() { return jumlah; }
    public void setJumlah(Integer jumlah) { this.jumlah = jumlah; }
}
