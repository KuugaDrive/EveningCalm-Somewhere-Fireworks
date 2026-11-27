package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.service.ObatService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/obat")
public class ObatController {

    private final ObatService obatService;

    // Constructor injection
    public ObatController(ObatService obatService) {
        this.obatService = obatService;
    }

    // Menampilkan daftar obat dengan dukungan pencarian
    @GetMapping
    public String daftar(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("daftarObat", obatService.cariSemua(keyword));
        model.addAttribute("keyword", keyword);
        return "obat/list";
    }

    // Menampilkan form tambah obat baru
    @GetMapping("/tambah")
    public String formTambah(Model model) {
        model.addAttribute("obat", new Obat());
        model.addAttribute("isEdit", false);
        return "obat/form";
    }

    // Memproses penyimpanan obat baru
    @PostMapping("/tambah")
    public String simpanTambah(@Valid @ModelAttribute("obat") Obat obat,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        // Validasi keunikan ID Obat saat tambah baru
        if (obat.getIdObat() != null && !obat.getIdObat().trim().isEmpty()) {
            String trimmedId = obat.getIdObat().trim();
            if (obatService.adaBerdasarkanId(trimmedId)) {
                bindingResult.rejectValue("idObat", "duplicate", "ID obat '" + trimmedId + "' sudah digunakan. Silakan gunakan ID lain.");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "obat/form";
        }

        // Simpan data obat baru
        obatService.simpanBaru(obat);

        // Peringatan jika harga jual lebih rendah dari harga beli (bukan error, tetap tersimpan)
        if (obat.getHargaJual() != null && obat.getHargaBeli() != null && obat.getHargaJual().compareTo(obat.getHargaBeli()) < 0) {
            redirectAttributes.addFlashAttribute("warningMessage",
                    "Data obat '" + obat.getNamaObat() + "' berhasil disimpan. PERHATIAN: Harga jual lebih rendah dari harga beli!");
        } else {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Data obat '" + obat.getNamaObat() + "' berhasil ditambahkan.");
        }

        return "redirect:/obat";
    }

    // Menampilkan form edit obat
    @GetMapping("/ubah/{id}")
    public String formUbah(@PathVariable("id") String id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Obat> obatOptional = obatService.cariBerdasarkanId(id);
        if (obatOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Obat dengan ID '" + id + "' tidak ditemukan.");
            return "redirect:/obat";
        }

        model.addAttribute("obat", obatOptional.get());
        model.addAttribute("isEdit", true);
        return "obat/form";
    }

    // Memproses perubahan data obat
    @PostMapping("/ubah/{id}")
    public String simpanUbah(@PathVariable("id") String id,
                             @Valid @ModelAttribute("obat") Obat obat,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        // Pastikan ID obat tidak berubah sesuai URL path
        obat.setIdObat(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "obat/form";
        }

        obatService.ubah(id, obat);

        // Peringatan jika harga jual lebih rendah dari harga beli
        if (obat.getHargaJual() != null && obat.getHargaBeli() != null && obat.getHargaJual().compareTo(obat.getHargaBeli()) < 0) {
            redirectAttributes.addFlashAttribute("warningMessage",
                    "Data obat '" + obat.getNamaObat() + "' berhasil diperbarui. PERHATIAN: Harga jual lebih rendah dari harga beli!");
        } else {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Data obat '" + obat.getNamaObat() + "' berhasil diperbarui.");
        }

        return "redirect:/obat";
    }

    // Memproses penghapusan obat via POST dengan penanganan foreign key violation
    @PostMapping("/hapus/{id}")
    public String hapus(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
        try {
            obatService.hapus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Data obat dengan ID '" + id + "' berhasil dihapus.");
        } catch (DataIntegrityViolationException e) {
            // Ditampilkan ramah jika obat sudah tercatat dalam transaksi pembelian/penjualan/retur
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Obat dengan ID '" + id + "' tidak dapat dihapus karena sudah memiliki riwayat transaksi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Gagal menghapus obat: " + e.getMessage());
        }
        return "redirect:/obat";
    }
}
