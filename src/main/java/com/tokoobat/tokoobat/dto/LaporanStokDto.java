package com.tokoobat.tokoobat.dto;

import java.time.LocalDate;

public class LaporanStokDto {
    private String idPasokan;
    private String idObat;
    private String namaObat;
    private String kategori;
    private String namaSupplier;
    private String noBatch;
    private Integer stokTersedia;
    private LocalDate tglKadaluarsa;
    private String statusKadaluarsa;

    public String getIdPasokan() { return idPasokan; }
    public void setIdPasokan(String idPasokan) { this.idPasokan = idPasokan; }

    public String getIdObat() { return idObat; }
    public void setIdObat(String idObat) { this.idObat = idObat; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getNamaSupplier() { return namaSupplier; }
    public void setNamaSupplier(String namaSupplier) { this.namaSupplier = namaSupplier; }

    public String getNoBatch() { return noBatch; }
    public void setNoBatch(String noBatch) { this.noBatch = noBatch; }

    public Integer getStokTersedia() { return stokTersedia; }
    public void setStokTersedia(Integer stokTersedia) { this.stokTersedia = stokTersedia; }

    public LocalDate getTglKadaluarsa() { return tglKadaluarsa; }
    public void setTglKadaluarsa(LocalDate tglKadaluarsa) { this.tglKadaluarsa = tglKadaluarsa; }

    public String getStatusKadaluarsa() { return statusKadaluarsa; }
    public void setStatusKadaluarsa(String statusKadaluarsa) { this.statusKadaluarsa = statusKadaluarsa; }
}
