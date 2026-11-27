package com.tokoobat.tokoobat.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LaporanPenjualanDto {
    private String noFaktur;
    private LocalDate tanggalJual;
    private String namaPelanggan;
    private String namaObat;
    private BigDecimal hargaSatuan;
    private Integer jumlah;
    private BigDecimal subtotal;

    public String getNoFaktur() { return noFaktur; }
    public void setNoFaktur(String noFaktur) { this.noFaktur = noFaktur; }

    public LocalDate getTanggalJual() { return tanggalJual; }
    public void setTanggalJual(LocalDate tanggalJual) { this.tanggalJual = tanggalJual; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public BigDecimal getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(BigDecimal hargaSatuan) { this.hargaSatuan = hargaSatuan; }

    public Integer getJumlah() { return jumlah; }
    public void setJumlah(Integer jumlah) { this.jumlah = jumlah; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
