package com.tokoobat.tokoobat.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DetailPembelianItem {

    @NotBlank(message = "Obat harus dipilih")
    private String idObat;

    @NotNull(message = "Harga beli tidak boleh kosong")
    @DecimalMin(value = "0.0", inclusive = true, message = "Harga beli tidak boleh kurang dari 0")
    private BigDecimal hargaBeli;

    @NotNull(message = "Jumlah tidak boleh kosong")
    @Min(value = 1, message = "Jumlah minimal 1 unit")
    private Integer jumlah;

    @NotNull(message = "Tanggal kadaluarsa wajib diisi")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglKadaluarsa;

    private BigDecimal subtotal;

    // Getter dan Setter
    public String getIdObat() {
        return idObat;
    }

    public void setIdObat(String idObat) {
        this.idObat = idObat;
    }

    public BigDecimal getHargaBeli() {
        return hargaBeli;
    }

    public void setHargaBeli(BigDecimal hargaBeli) {
        this.hargaBeli = hargaBeli;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

    public LocalDate getTglKadaluarsa() {
        return tglKadaluarsa;
    }

    public void setTglKadaluarsa(LocalDate tglKadaluarsa) {
        this.tglKadaluarsa = tglKadaluarsa;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
