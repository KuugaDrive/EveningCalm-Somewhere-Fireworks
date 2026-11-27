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

@Entity
@Table(name = "detail_retur")
public class DetailRetur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detail_retur")
    private Integer idDetailRetur;

    // Relasi ke induk ReturObat (LAZY)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "no_retur", nullable = false)
    private ReturObat returObat;

    // Relasi ke Obat yang diretur (LAZY)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_obat", nullable = false)
    private Obat obat;

    @Column(name = "jumlah", nullable = false)
    private Integer jumlah;

    // Getter dan Setter manual
    public Integer getIdDetailRetur() {
        return idDetailRetur;
    }

    public void setIdDetailRetur(Integer idDetailRetur) {
        this.idDetailRetur = idDetailRetur;
    }

    public ReturObat getReturObat() {
        return returObat;
    }

    public void setReturObat(ReturObat returObat) {
        this.returObat = returObat;
    }

    public Obat getObat() {
        return obat;
    }

    public void setObat(Obat obat) {
        this.obat = obat;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }
}
