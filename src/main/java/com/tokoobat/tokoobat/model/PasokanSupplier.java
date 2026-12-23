package com.tokoobat.tokoobat.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Menyimpan data pasokan / batch obat dari supplier beserta tanggal kedaluwarsa per batch.
 */
@Entity
@Table(name = "pasokan_supplier")
public class PasokanSupplier {

    @Id
    @Column(name = "id_pasokan", length = 20)
    private String idPasokan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_supplier", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_obat", nullable = false)
    private Obat obat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "no_faktur_beli")
    private Pembelian pembelian;

    @Column(name = "no_batch", length = 30)
    private String noBatch;

    @Column(name = "tgl_masuk", nullable = false)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglMasuk;

    @Column(name = "tgl_kadaluarsa", nullable = false)
    @NotNull(message = "Tanggal kadaluarsa batch wajib diisi")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglKadaluarsa;

    @Column(name = "jumlah_awal", nullable = false)
    @Min(value = 0, message = "Jumlah awal tidak boleh kurang dari 0")
    private Integer jumlahAwal;

    @Column(name = "stok_sisa", nullable = false)
    @Min(value = 0, message = "Stok sisa tidak boleh kurang dari 0")
    private Integer stokSisa;

    public String getIdPasokan() {
        return idPasokan;
    }

    public void setIdPasokan(String idPasokan) {
        this.idPasokan = idPasokan;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public Obat getObat() {
        return obat;
    }

    public void setObat(Obat obat) {
        this.obat = obat;
    }

    public Pembelian getPembelian() {
        return pembelian;
    }

    public void setPembelian(Pembelian pembelian) {
        this.pembelian = pembelian;
    }

    public String getNoBatch() {
        return noBatch;
    }

    public void setNoBatch(String noBatch) {
        this.noBatch = noBatch;
    }

    public LocalDate getTglMasuk() {
        return tglMasuk;
    }

    public void setTglMasuk(LocalDate tglMasuk) {
        this.tglMasuk = tglMasuk;
    }

    public LocalDate getTglKadaluarsa() {
        return tglKadaluarsa;
    }

    public void setTglKadaluarsa(LocalDate tglKadaluarsa) {
        this.tglKadaluarsa = tglKadaluarsa;
    }

    public Integer getJumlahAwal() {
        return jumlahAwal;
    }

    public void setJumlahAwal(Integer jumlahAwal) {
        this.jumlahAwal = jumlahAwal;
    }

    public Integer getStokSisa() {
        return stokSisa;
    }

    public void setStokSisa(Integer stokSisa) {
        this.stokSisa = stokSisa;
    }
}
