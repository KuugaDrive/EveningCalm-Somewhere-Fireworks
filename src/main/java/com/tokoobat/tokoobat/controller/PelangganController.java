package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.model.Pelanggan;
import com.tokoobat.tokoobat.service.PelangganService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/pelanggan")
public class PelangganController {

    private final PelangganService pelangganService;

    // Constructor injection
    public PelangganController(PelangganService pelangganService) {
        this.pelangganService = pelangganService;
    }

    // Menampilkan daftar pelanggan dengan dukungan pencarian nama
    @GetMapping
    public String daftar(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("daftarPelanggan", pelangganService.cariSemua(keyword));
        model.addAttribute("keyword", keyword);
        return "pelanggan/list";
    }

    // Menampilkan form tambah pelanggan baru
    @GetMapping("/tambah")
    public String formTambah(Model model) {
        model.addAttribute("pelanggan", new Pelanggan());
        model.addAttribute("isEdit", false);
        return "pelanggan/form";
    }

    // Memproses simpan pelanggan baru
    @PostMapping("/tambah")
    public String simpanTambah(@Valid @ModelAttribute("pelanggan") Pelanggan pelanggan,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        // Validasi keunikan ID Pelanggan saat tambah baru
        if (pelanggan.getIdPelanggan() != null && !pelanggan.getIdPelanggan().trim().isEmpty()) {
            String trimmedId = pelanggan.getIdPelanggan().trim();
            if (pelangganService.adaBerdasarkanId(trimmedId)) {
                bindingResult.rejectValue("idPelanggan", "duplicate", "ID pelanggan '" + trimmedId + "' sudah digunakan. Silakan gunakan ID lain.");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "pelanggan/form";
        }

        pelangganService.simpanBaru(pelanggan);
        redirectAttributes.addFlashAttribute("successMessage",
                "Data pelanggan '" + pelanggan.getNamaPelanggan() + "' berhasil ditambahkan.");

        return "redirect:/pelanggan";
    }

    // Menampilkan form ubah pelanggan
    @GetMapping("/ubah/{id}")
    public String formUbah(@PathVariable("id") String id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Pelanggan> pelangganOptional = pelangganService.cariBerdasarkanId(id);
        if (pelangganOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Pelanggan dengan ID '" + id + "' tidak ditemukan.");
            return "redirect:/pelanggan";
        }

        model.addAttribute("pelanggan", pelangganOptional.get());
        model.addAttribute("isEdit", true);
        return "pelanggan/form";
    }

    // Memproses perubahan data pelanggan
    @PostMapping("/ubah/{id}")
    public String simpanUbah(@PathVariable("id") String id,
                             @Valid @ModelAttribute("pelanggan") Pelanggan pelanggan,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        pelanggan.setIdPelanggan(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "pelanggan/form";
        }

        pelangganService.ubah(id, pelanggan);
        redirectAttributes.addFlashAttribute("successMessage",
                "Data pelanggan '" + pelanggan.getNamaPelanggan() + "' berhasil diperbarui.");

        return "redirect:/pelanggan";
    }

    // Memproses penghapusan pelanggan via POST
    @PostMapping("/hapus/{id}")
    public String hapus(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
        try {
            pelangganService.hapus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Data pelanggan dengan ID '" + id + "' berhasil dihapus.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Pelanggan dengan ID '" + id + "' tidak dapat dihapus karena sudah memiliki riwayat transaksi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Gagal menghapus pelanggan: " + e.getMessage());
        }
        return "redirect:/pelanggan";
    }
}
