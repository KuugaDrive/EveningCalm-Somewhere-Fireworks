package com.tokoobat.tokoobat.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PembelianForm {

    private String noFakturBeli;

    @NotNull(message = "Tanggal pembelian tidak boleh kosong")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglPembelian = LocalDate.now();

    @NotBlank(message = "Silakan pilih supplier")
    private String idSupplier;

    @NotEmpty(message = "Pembelian minimal harus berisi 1 baris obat")
    @Valid
    private List<DetailPembelianItem> items = new ArrayList<>();

    // Getter dan Setter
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

    public String getIdSupplier() {
        return idSupplier;
    }

    public void setIdSupplier(String idSupplier) {
        this.idSupplier = idSupplier;
    }

    public List<DetailPembelianItem> getItems() {
        return items;
    }

    public void setItems(List<DetailPembelianItem> items) {
        this.items = items;
    }
}
