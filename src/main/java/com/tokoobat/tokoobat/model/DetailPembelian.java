package com.tokoobat.tokoobat.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "detail_pembelian")
public class DetailPembelian {

    @Id
    @Column(name = "id_detail_beli", length = 20)
    private String idDetailBeli;

    // Relasi ke induk Pembelian (LAZY)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "no_faktur_beli", nullable = false)
    private Pembelian pembelian;

    // Relasi ke Obat (LAZY)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_obat", nullable = false)
    private Obat obat;

    @Column(name = "harga_beli", nullable = false)
    private BigDecimal hargaBeli;

    @Column(name = "jumlah", nullable = false)
    private Integer jumlah;

    @Column(name = "subtotal", nullable = false)
    private BigDecimal subtotal;

    @Column(name = "tgl_kadaluarsa", nullable = false)
    private LocalDate tglKadaluarsa;

    // Getter dan Setter manual
    public String getIdDetailBeli() {
        return idDetailBeli;
    }

    public void setIdDetailBeli(String idDetailBeli) {
        this.idDetailBeli = idDetailBeli;
    }

    public Pembelian getPembelian() {
        return pembelian;
    }

    public void setPembelian(Pembelian pembelian) {
        this.pembelian = pembelian;
    }

    public Obat getObat() {
        return obat;
    }

    public void setObat(Obat obat) {
        this.obat = obat;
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

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public LocalDate getTglKadaluarsa() {
        return tglKadaluarsa;
    }

    public void setTglKadaluarsa(LocalDate tglKadaluarsa) {
        this.tglKadaluarsa = tglKadaluarsa;
    }
}
