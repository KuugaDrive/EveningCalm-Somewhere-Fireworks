package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.model.Pelanggan;
import com.tokoobat.tokoobat.repository.PelangganRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PelangganService {

    private final PelangganRepository pelangganRepository;

    // Constructor injection
    public PelangganService(PelangganRepository pelangganRepository) {
        this.pelangganRepository = pelangganRepository;
    }

    // Mengambil semua data pelanggan atau memfilter berdasarkan nama jika keyword diberikan
    @Transactional(readOnly = true)
    public List<Pelanggan> cariSemua(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return pelangganRepository.cariBerdasarkanNama(keyword.trim());
        }
        return pelangganRepository.findAllByOrderByNamaPelangganAsc();
    }

    // Mencari pelanggan berdasarkan ID
    @Transactional(readOnly = true)
    public Optional<Pelanggan> cariBerdasarkanId(String idPelanggan) {
        return pelangganRepository.findById(idPelanggan);
    }

    // Memeriksa apakah ID pelanggan sudah terdaftar
    @Transactional(readOnly = true)
    public boolean adaBerdasarkanId(String idPelanggan) {
        return pelangganRepository.existsById(idPelanggan);
    }

    // Menyimpan data pelanggan baru
    public Pelanggan simpanBaru(Pelanggan pelanggan) {
        return pelangganRepository.save(pelanggan);
    }

    // Mengubah data pelanggan yang sudah ada (ID tidak diubah)
    public Pelanggan ubah(String idPelanggan, Pelanggan pelangganBaru) {
        Pelanggan pelangganLama = pelangganRepository.findById(idPelanggan)
                .orElseThrow(() -> new IllegalArgumentException("Pelanggan dengan ID " + idPelanggan + " tidak ditemukan"));

        pelangganLama.setNamaPelanggan(pelangganBaru.getNamaPelanggan());
        pelangganLama.setNoTelp(pelangganBaru.getNoTelp());
        pelangganLama.setAlamat(pelangganBaru.getAlamat());

        return pelangganRepository.save(pelangganLama);
    }

    // Menghapus data pelanggan berdasarkan ID
    // flush() dipanggil untuk langsung memicu verifikasi foreign key di database
    public void hapus(String idPelanggan) {
        pelangganRepository.deleteById(idPelanggan);
        pelangganRepository.flush();
    }
}
