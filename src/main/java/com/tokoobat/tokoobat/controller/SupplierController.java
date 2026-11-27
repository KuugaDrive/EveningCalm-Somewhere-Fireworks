package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.model.Supplier;
import com.tokoobat.tokoobat.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/supplier")
public class SupplierController {

    private final SupplierService supplierService;

    // Constructor injection
    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    // Menampilkan daftar supplier dengan dukungan pencarian nama
    @GetMapping
    public String daftar(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("daftarSupplier", supplierService.cariSemua(keyword));
        model.addAttribute("keyword", keyword);
        return "supplier/list";
    }

    // Menampilkan form tambah supplier baru
    @GetMapping("/tambah")
    public String formTambah(Model model) {
        model.addAttribute("supplier", new Supplier());
        model.addAttribute("isEdit", false);
        return "supplier/form";
    }

    // Memproses simpan supplier baru
    @PostMapping("/tambah")
    public String simpanTambah(@Valid @ModelAttribute("supplier") Supplier supplier,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        // Validasi keunikan ID Supplier saat tambah baru
        if (supplier.getIdSupplier() != null && !supplier.getIdSupplier().trim().isEmpty()) {
            String trimmedId = supplier.getIdSupplier().trim();
            if (supplierService.adaBerdasarkanId(trimmedId)) {
                bindingResult.rejectValue("idSupplier", "duplicate", "ID supplier '" + trimmedId + "' sudah digunakan. Silakan gunakan ID lain.");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "supplier/form";
        }

        supplierService.simpanBaru(supplier);
        redirectAttributes.addFlashAttribute("successMessage",
                "Data supplier '" + supplier.getNamaSupplier() + "' berhasil ditambahkan.");

        return "redirect:/supplier";
    }

    // Menampilkan form ubah supplier
    @GetMapping("/ubah/{id}")
    public String formUbah(@PathVariable("id") String id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Supplier> supplierOptional = supplierService.cariBerdasarkanId(id);
        if (supplierOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Supplier dengan ID '" + id + "' tidak ditemukan.");
            return "redirect:/supplier";
        }

        model.addAttribute("supplier", supplierOptional.get());
        model.addAttribute("isEdit", true);
        return "supplier/form";
    }

    // Memproses perubahan data supplier
    @PostMapping("/ubah/{id}")
    public String simpanUbah(@PathVariable("id") String id,
                             @Valid @ModelAttribute("supplier") Supplier supplier,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        supplier.setIdSupplier(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "supplier/form";
        }

        supplierService.ubah(id, supplier);
        redirectAttributes.addFlashAttribute("successMessage",
                "Data supplier '" + supplier.getNamaSupplier() + "' berhasil diperbarui.");

        return "redirect:/supplier";
    }

    // Memproses penghapusan supplier via POST
    @PostMapping("/hapus/{id}")
    public String hapus(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
        try {
            supplierService.hapus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Data supplier dengan ID '" + id + "' berhasil dihapus.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Supplier dengan ID '" + id + "' tidak dapat dihapus karena sudah memiliki riwayat transaksi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Gagal menghapus supplier: " + e.getMessage());
        }
        return "redirect:/supplier";
    }
}
