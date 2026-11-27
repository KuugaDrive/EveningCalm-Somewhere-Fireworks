package com.tokoobat.tokoobat.dto;

import java.time.LocalDate;

public class LaporanStokDto {
    private String idObat;
    private String namaObat;
    private String kategori;
    private Integer stokTersedia;
    private LocalDate tglKadaluarsa;
    private String statusKadaluarsa;

    public String getIdObat() { return idObat; }
    public void setIdObat(String idObat) { this.idObat = idObat; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public Integer getStokTersedia() { return stokTersedia; }
    public void setStokTersedia(Integer stokTersedia) { this.stokTersedia = stokTersedia; }

    public LocalDate getTglKadaluarsa() { return tglKadaluarsa; }
    public void setTglKadaluarsa(LocalDate tglKadaluarsa) { this.tglKadaluarsa = tglKadaluarsa; }

    public String getStatusKadaluarsa() { return statusKadaluarsa; }
    public void setStatusKadaluarsa(String statusKadaluarsa) { this.statusKadaluarsa = statusKadaluarsa; }
}
