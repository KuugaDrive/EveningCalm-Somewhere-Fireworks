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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "retur_obat")
public class ReturObat {

    @Id
    @Column(name = "no_retur", length = 20)
    private String noRetur;

    @Column(name = "tgl_retur", nullable = false)
    private LocalDate tglRetur;

    // Relasi ke Supplier tujuan pengembalian obat
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_supplier", nullable = false)
    private Supplier supplier;

    @Column(name = "keterangan", length = 255)
    private String keterangan;

    // Relasi satu retur memiliki banyak detail retur
    @OneToMany(mappedBy = "returObat", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetailRetur> daftarDetail = new ArrayList<>();

    // Helper method
    public void tambahDetail(DetailRetur detail) {
        daftarDetail.add(detail);
        detail.setReturObat(this);
    }

    // Getter dan Setter manual
    public String getNoRetur() {
        return noRetur;
    }

    public void setNoRetur(String noRetur) {
        this.noRetur = noRetur;
    }

    public LocalDate getTglRetur() {
        return tglRetur;
    }

    public void setTglRetur(LocalDate tglRetur) {
        this.tglRetur = tglRetur;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public List<DetailRetur> getDaftarDetail() {
        return daftarDetail;
    }

    public void setDaftarDetail(List<DetailRetur> daftarDetail) {
        this.daftarDetail = daftarDetail;
    }
}
