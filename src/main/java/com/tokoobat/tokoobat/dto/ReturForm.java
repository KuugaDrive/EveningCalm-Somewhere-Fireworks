package com.tokoobat.tokoobat.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReturForm {

    private String noRetur;

    @NotNull(message = "Tanggal retur tidak boleh kosong")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglRetur = LocalDate.now();

    @NotBlank(message = "Silakan pilih supplier")
    private String idSupplier;

    @NotBlank(message = "Keterangan retur wajib diisi")
    @Size(max = 255, message = "Keterangan maksimal 255 karakter")
    private String keterangan;

    @NotEmpty(message = "Retur minimal harus berisi 1 baris obat")
    @Valid
    private List<DetailReturItem> items = new ArrayList<>();

    // Getter dan Setter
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

    public String getIdSupplier() {
        return idSupplier;
    }

    public void setIdSupplier(String idSupplier) {
        this.idSupplier = idSupplier;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public List<DetailReturItem> getItems() {
        return items;
    }

    public void setItems(List<DetailReturItem> items) {
        this.items = items;
    }
}
