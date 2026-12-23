package com.tokoobat.tokoobat.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LaporanPembelianDto {
    private String noFakturBeli;
    private LocalDate tanggalBeli;
    private String namaSupplier;
    private String namaObat;
    private BigDecimal hargaBeli;
    private Integer jumlah;
    private BigDecimal subtotal;
    private LocalDate tglKadaluarsa;

    public String getNoFakturBeli() { return noFakturBeli; }
    public void setNoFakturBeli(String noFakturBeli) { this.noFakturBeli = noFakturBeli; }

    public LocalDate getTanggalBeli() { return tanggalBeli; }
    public void setTanggalBeli(LocalDate tanggalBeli) { this.tanggalBeli = tanggalBeli; }

    public String getNamaSupplier() { return namaSupplier; }
    public void setNamaSupplier(String namaSupplier) { this.namaSupplier = namaSupplier; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public BigDecimal getHargaBeli() { return hargaBeli; }
    public void setHargaBeli(BigDecimal hargaBeli) { this.hargaBeli = hargaBeli; }

    public Integer getJumlah() { return jumlah; }
    public void setJumlah(Integer jumlah) { this.jumlah = jumlah; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public LocalDate getTglKadaluarsa() { return tglKadaluarsa; }
    public void setTglKadaluarsa(LocalDate tglKadaluarsa) { this.tglKadaluarsa = tglKadaluarsa; }
}
