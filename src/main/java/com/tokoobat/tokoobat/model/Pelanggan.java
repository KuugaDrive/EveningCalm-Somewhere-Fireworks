package com.tokoobat.tokoobat.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "pelanggan")
public class Pelanggan {

    @Id
    @Column(name = "id_pelanggan", length = 10)
    @NotBlank(message = "ID pelanggan tidak boleh kosong")
    @Size(max = 10, message = "ID pelanggan maksimal 10 karakter")
    private String idPelanggan;

    @Column(name = "nama_pelanggan", length = 100, nullable = false)
    @NotBlank(message = "Nama pelanggan tidak boleh kosong")
    @Size(max = 100, message = "Nama pelanggan maksimal 100 karakter")
    private String namaPelanggan;

    @Column(name = "no_telp", length = 15)
    @Size(max = 15, message = "Nomor telepon maksimal 15 karakter")
    @Pattern(regexp = "^[0-9+\\s-]*$", message = "Nomor telepon hanya boleh berisi angka, tanda +, spasi, atau tanda hubung (-)")
    private String noTelp;

    @Column(name = "alamat", columnDefinition = "text")
    private String alamat;

    // Getter dan Setter manual tanpa Lombok
    public String getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(String idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getNoTelp() {
        return noTelp;
    }

    public void setNoTelp(String noTelp) {
        this.noTelp = noTelp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}
