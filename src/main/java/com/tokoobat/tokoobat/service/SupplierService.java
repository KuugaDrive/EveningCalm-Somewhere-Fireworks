package com.tokoobat.tokoobat.service;

import com.tokoobat.tokoobat.model.Supplier;
import com.tokoobat.tokoobat.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SupplierService {

    private final SupplierRepository supplierRepository;

    // Constructor injection
    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    // Mengambil semua data supplier atau memfilter berdasarkan nama jika keyword diberikan
    @Transactional(readOnly = true)
    public List<Supplier> cariSemua(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return supplierRepository.cariBerdasarkanNama(keyword.trim());
        }
        return supplierRepository.findAllByOrderByNamaSupplierAsc();
    }

    // Mencari supplier berdasarkan ID
    @Transactional(readOnly = true)
    public Optional<Supplier> cariBerdasarkanId(String idSupplier) {
        return supplierRepository.findById(idSupplier);
    }

    // Memeriksa apakah ID supplier sudah terdaftar
    @Transactional(readOnly = true)
    public boolean adaBerdasarkanId(String idSupplier) {
        return supplierRepository.existsById(idSupplier);
    }

    // Menyimpan data supplier baru
    public Supplier simpanBaru(Supplier supplier) {
        return supplierRepository.save(supplier);
    }

    // Mengubah data supplier yang sudah ada (ID tidak diubah)
    public Supplier ubah(String idSupplier, Supplier supplierBaru) {
        Supplier supplierLama = supplierRepository.findById(idSupplier)
                .orElseThrow(() -> new IllegalArgumentException("Supplier dengan ID " + idSupplier + " tidak ditemukan"));

        supplierLama.setNamaSupplier(supplierBaru.getNamaSupplier());
        supplierLama.setNoTelp(supplierBaru.getNoTelp());
        supplierLama.setAlamat(supplierBaru.getAlamat());

        return supplierRepository.save(supplierLama);
    }

    // Menghapus data supplier berdasarkan ID
    // flush() dipanggil untuk langsung memicu verifikasi foreign key di database
    public void hapus(String idSupplier) {
        supplierRepository.deleteById(idSupplier);
        supplierRepository.flush();
    }
}
