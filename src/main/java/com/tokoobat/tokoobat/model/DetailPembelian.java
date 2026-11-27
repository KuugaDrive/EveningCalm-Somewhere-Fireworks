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
@Table(name = "detail_pembelian")
public class DetailPembelian {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detail_beli")
    private Integer idDetailBeli;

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

    // Getter dan Setter manual
    public Integer getIdDetailBeli() {
        return idDetailBeli;
    }

    public void setIdDetailBeli(Integer idDetailBeli) {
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
}
