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
@Table(name = "pembelian")
public class Pembelian {

    @Id
    @Column(name = "no_faktur_beli", length = 20)
    private String noFakturBeli;

    @Column(name = "tgl_pembelian", nullable = false)
    private LocalDate tglPembelian;

    // Relasi ke Supplier
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_supplier", nullable = false)
    private Supplier supplier;

    @Column(name = "total_bayar", nullable = false)
    private BigDecimal totalBayar;

    // Relasi satu pembelian memiliki banyak detail pembelian
    @OneToMany(mappedBy = "pembelian", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetailPembelian> daftarDetail = new ArrayList<>();

    // Helper untuk menjaga konsistensi dua arah
    public void tambahDetail(DetailPembelian detail) {
        daftarDetail.add(detail);
        detail.setPembelian(this);
    }

    // Getter dan Setter manual
    public String getNoFakturBeli() {
        return noFakturBeli;
    }

    public void setNoFakturBeli(String noFakturBeli) {
        this.noFakturBeli = noFakturBeli;
    }

    public LocalDate getTglPembelian() {
        return tglPembelian;
    }

    public void setTglPembelian(LocalDate tglPembelian) {
        this.tglPembelian = tglPembelian;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public BigDecimal getTotalBayar() {
        return totalBayar;
    }

    public void setTotalBayar(BigDecimal totalBayar) {
        this.totalBayar = totalBayar;
    }

    public List<DetailPembelian> getDaftarDetail() {
        return daftarDetail;
    }

    public void setDaftarDetail(List<DetailPembelian> daftarDetail) {
        this.daftarDetail = daftarDetail;
    }
}
