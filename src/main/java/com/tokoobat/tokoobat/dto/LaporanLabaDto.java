package com.tokoobat.tokoobat.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LaporanLabaDto {
    private String noFaktur;
    private LocalDate tanggal;
    private String namaObat;
    private Integer jumlahTerjual;
    private BigDecimal totalPendapatan;
    private BigDecimal totalModalHpp;
    private BigDecimal labaBersih;

    public String getNoFaktur() { return noFaktur; }
    public void setNoFaktur(String noFaktur) { this.noFaktur = noFaktur; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public Integer getJumlahTerjual() { return jumlahTerjual; }
    public void setJumlahTerjual(Integer jumlahTerjual) { this.jumlahTerjual = jumlahTerjual; }

    public BigDecimal getTotalPendapatan() { return totalPendapatan; }
    public void setTotalPendapatan(BigDecimal totalPendapatan) { this.totalPendapatan = totalPendapatan; }

    public BigDecimal getTotalModalHpp() { return totalModalHpp; }
    public void setTotalModalHpp(BigDecimal totalModalHpp) { this.totalModalHpp = totalModalHpp; }

    public BigDecimal getLabaBersih() { return labaBersih; }
    public void setLabaBersih(BigDecimal labaBersih) { this.labaBersih = labaBersih; }
}
