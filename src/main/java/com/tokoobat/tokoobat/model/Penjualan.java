package com.tokoobat.tokoobat.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "penjualan")
public class Penjualan {

    @Id
    @Column(name = "no_faktur_jual", length = 20)
    private String noFakturJual;

    @Column(name = "tgl_penjualan", nullable = false)
    private LocalDate tglPenjualan;

    // Relasi ke Pelanggan (LAZY)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pelanggan", nullable = false)
    private Pelanggan pelanggan;

    @Column(name = "total_bayar", nullable = false)
    private BigDecimal totalBayar;

    @Column(name = "total_laba", nullable = false)
    private BigDecimal totalLaba;

    // Relasi satu penjualan memiliki banyak detail penjualan
    @OneToMany(mappedBy = "penjualan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetailPenjualan> daftarDetail = new ArrayList<>();

    // Helper untuk menjaga konsistensi dua arah
    public void tambahDetail(DetailPenjualan detail) {
        daftarDetail.add(detail);
        detail.setPenjualan(this);
    }

    // Getter dan Setter manual
    public String getNoFakturJual() {
        return noFakturJual;
    }

    public void setNoFakturJual(String noFakturJual) {
        this.noFakturJual = noFakturJual;
    }

    public LocalDate getTglPenjualan() {
        return tglPenjualan;
    }

    public void setTglPenjualan(LocalDate tglPenjualan) {
        this.tglPenjualan = tglPenjualan;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public BigDecimal getTotalBayar() {
        return totalBayar;
    }

    public void setTotalBayar(BigDecimal totalBayar) {
        this.totalBayar = totalBayar;
    }

    public BigDecimal getTotalLaba() {
        return totalLaba;
    }

    public void setTotalLaba(BigDecimal totalLaba) {
        this.totalLaba = totalLaba;
    }

    public List<DetailPenjualan> getDaftarDetail() {
        return daftarDetail;
    }

    public void setDaftarDetail(List<DetailPenjualan> daftarDetail) {
        this.daftarDetail = daftarDetail;
    }
}
