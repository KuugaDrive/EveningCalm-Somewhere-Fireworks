package com.tokoobat.tokoobat.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PenjualanForm {

    private String noFakturJual;

    @NotNull(message = "Tanggal penjualan tidak boleh kosong")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglPenjualan = LocalDate.now();

    @NotBlank(message = "Silakan pilih pelanggan")
    private String idPelanggan;

    @NotEmpty(message = "Penjualan minimal harus berisi 1 baris obat")
    @Valid
    private List<DetailPenjualanItem> items = new ArrayList<>();

    // Getter dan Setter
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

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(String idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public List<DetailPenjualanItem> getItems() {
        return items;
    }

    public void setItems(List<DetailPenjualanItem> items) {
        this.items = items;
    }
}
