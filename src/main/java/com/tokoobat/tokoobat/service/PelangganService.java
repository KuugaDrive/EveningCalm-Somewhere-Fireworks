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

    private static final String PREFIX_PELANGGAN = "PLG";
    private final PelangganRepository pelangganRepository;

    // Constructor injection
    public PelangganService(PelangganRepository pelangganRepository) {
        this.pelangganRepository = pelangganRepository;
    }

    // Menghasilkan ID pelanggan otomatis dengan format PLG001 .. PLG1000
    @Transactional(readOnly = true)
    public String generateNextId() {
        return IdGeneratorHelper.generateNextId(PREFIX_PELANGGAN, pelangganRepository.findAllIds());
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

    // Menyimpan data pelanggan baru dengan ID otomatis dari sistem
    public Pelanggan simpanBaru(Pelanggan pelanggan) {
        pelanggan.setIdPelanggan(generateNextId());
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
    public void hapus(String idPelanggan) {
        pelangganRepository.deleteById(idPelanggan);
        pelangganRepository.flush();
    }
}
