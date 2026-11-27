package com.tokoobat.tokoobat.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "detail_penjualan")
public class DetailPenjualan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detail_jual")
    private Integer idDetailJual;

    // Relasi ke induk Penjualan (LAZY)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "no_faktur_jual", nullable = false)
    private Penjualan penjualan;

    // Relasi ke Obat (LAZY)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_obat", nullable = false)
    private Obat obat;

    // Snapshot harga saat transaksi
    @Column(name = "harga_beli", nullable = false)
    private BigDecimal hargaBeli;

    @Column(name = "harga_jual", nullable = false)
    private BigDecimal hargaJual;

    @Column(name = "jumlah", nullable = false)
    private Integer jumlah;

    @Column(name = "subtotal", nullable = false)
    private BigDecimal subtotal;

    @Column(name = "laba", nullable = false)
    private BigDecimal laba;

    // Getter dan Setter manual
    public Integer getIdDetailJual() {
        return idDetailJual;
    }

    public void setIdDetailJual(Integer idDetailJual) {
        this.idDetailJual = idDetailJual;
    }

    public Penjualan getPembelian() {
        return penjualan;
    }

    public void setPenjualan(Penjualan penjualan) {
        this.penjualan = penjualan;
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

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public void setHargaJual(BigDecimal hargaJual) {
        this.hargaJual = hargaJual;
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

    public BigDecimal getLaba() {
        return laba;
    }

    public void setLaba(BigDecimal laba) {
        this.laba = laba;
    }
}
