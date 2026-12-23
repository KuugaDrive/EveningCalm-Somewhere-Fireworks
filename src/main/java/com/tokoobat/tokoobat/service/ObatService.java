package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.repository.ObatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ObatService {

    private static final String PREFIX_OBAT = "OBT";
    private final ObatRepository obatRepository;

    // Constructor injection
    public ObatService(ObatRepository obatRepository) {
        this.obatRepository = obatRepository;
    }

    // Menghasilkan ID otomatis berikutnya dengan format OBT001 .. OBT1000
    @Transactional(readOnly = true)
    public String generateNextId() {
        return IdGeneratorHelper.generateNextId(PREFIX_OBAT, obatRepository.findAllIds());
    }

    // Mengambil semua data obat, atau berdasarkan pencarian nama/kategori
    @Transactional(readOnly = true)
    public List<Obat> cariSemua(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return obatRepository.cariBerdasarkanKeyword(keyword.trim());
        }
        return obatRepository.findAllByOrderByNamaObatAsc();
    }

    // Mencari data obat berdasarkan ID
    @Transactional(readOnly = true)
    public Optional<Obat> cariBerdasarkanId(String idObat) {
        return obatRepository.findById(idObat);
    }

    // Memeriksa apakah ID obat sudah digunakan
    @Transactional(readOnly = true)
    public boolean adaBerdasarkanId(String idObat) {
        return obatRepository.existsById(idObat);
    }

    // Menyimpan data obat baru dengan ID yang dibuat otomatis oleh sistem
    public Obat simpanBaru(Obat obat) {
        obat.setIdObat(generateNextId());
        return obatRepository.save(obat);
    }

    // Mengubah data obat yang sudah ada (ID tidak diubah; tanggal kadaluarsa dikelola di pasokan supplier)
    public Obat ubah(String idObat, Obat obatBaru) {
        Obat obatLama = obatRepository.findById(idObat)
                .orElseThrow(() -> new IllegalArgumentException("Obat dengan ID " + idObat + " tidak ditemukan"));

        obatLama.setNamaObat(obatBaru.getNamaObat());
        obatLama.setKategori(obatBaru.getKategori());
        obatLama.setSatuan(obatBaru.getSatuan());
        obatLama.setHargaBeli(obatBaru.getHargaBeli());
        obatLama.setHargaJual(obatBaru.getHargaJual());
        obatLama.setStok(obatBaru.getStok());

        return obatRepository.save(obatLama);
    }

    // Menghapus data obat berdasarkan ID
    public void hapus(String idObat) {
        obatRepository.deleteById(idObat);
        obatRepository.flush();
    }
}
