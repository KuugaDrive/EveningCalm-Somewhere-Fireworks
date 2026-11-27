package com.tokoobat.tokoobat.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "obat")
public class Obat {

    @Id
    @Column(name = "id_obat", length = 10)
    @NotBlank(message = "ID obat tidak boleh kosong")
    @Size(max = 10, message = "ID obat maksimal 10 karakter")
    private String idObat;

    @Column(name = "nama_obat", length = 100, nullable = false)
    @NotBlank(message = "Nama obat tidak boleh kosong")
    @Size(max = 100, message = "Nama obat maksimal 100 karakter")
    private String namaObat;

    @Column(name = "kategori", length = 50)
    @Size(max = 50, message = "Kategori maksimal 50 karakter")
    private String kategori;

    @Column(name = "satuan", length = 20)
    @Size(max = 20, message = "Satuan maksimal 20 karakter")
    private String satuan;

    @Column(name = "harga_beli", nullable = false)
    @NotNull(message = "Harga beli tidak boleh kosong")
    @DecimalMin(value = "0.0", inclusive = true, message = "Harga beli tidak boleh kurang dari 0")
    private BigDecimal hargaBeli;

    @Column(name = "harga_jual", nullable = false)
    @NotNull(message = "Harga jual tidak boleh kosong")
    @DecimalMin(value = "0.0", inclusive = true, message = "Harga jual tidak boleh kurang dari 0")
    private BigDecimal hargaJual;

    @Column(name = "stok", nullable = false)
    @NotNull(message = "Stok tidak boleh kosong")
    @Min(value = 0, message = "Stok tidak boleh kurang dari 0")
    private Integer stok;

    @Column(name = "tgl_kadaluarsa")
    @NotNull(message = "Tanggal kadaluarsa wajib diisi")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglKadaluarsa;

    // Getter dan Setter manual tanpa Lombok
    public String getIdObat() {
        return idObat;
    }

    public void setIdObat(String idObat) {
        this.idObat = idObat;
    }

    public String getNamaObat() {
        return namaObat;
    }

    public void setNamaObat(String namaObat) {
        this.namaObat = namaObat;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public BigDecimal getHargaBeli() {
        return hargaBeli;
    }

    public void setHargaBeli(BigDecimal hargaBeli) {
        this.hargaBeli = hargaBeli;
    }

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public void setHargaJual(BigDecimal hargaJual) {
        this.hargaJual = hargaJual;
    }

    public Integer getStok() {
        return stok;
    }

    public void setStok(Integer stok) {
        this.stok = stok;
    }

    public LocalDate getTglKadaluarsa() {
        return tglKadaluarsa;
    }

    public void setTglKadaluarsa(LocalDate tglKadaluarsa) {
        this.tglKadaluarsa = tglKadaluarsa;
    }
}
