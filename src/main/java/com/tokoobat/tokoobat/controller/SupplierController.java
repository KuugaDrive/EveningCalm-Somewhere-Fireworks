package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.dto.PasokanForm;
import com.tokoobat.tokoobat.model.Supplier;
import com.tokoobat.tokoobat.service.ObatService;
import com.tokoobat.tokoobat.service.PasokanSupplierService;
import com.tokoobat.tokoobat.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequestMapping("/supplier")
public class SupplierController {

    private final SupplierService supplierService;
    private final PasokanSupplierService pasokanSupplierService;
    private final ObatService obatService;

    // Constructor injection
    public SupplierController(SupplierService supplierService,
                              PasokanSupplierService pasokanSupplierService,
                              ObatService obatService) {
        this.supplierService = supplierService;
        this.pasokanSupplierService = pasokanSupplierService;
        this.obatService = obatService;
    }

    // Menampilkan daftar supplier beserta ringkasan batch kadaluarsa per supplier
    @GetMapping
    public String daftar(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("daftarSupplier", supplierService.cariSemua(keyword));
        model.addAttribute("ringkasanBatchMap", pasokanSupplierService.ambilRingkasanPerSupplier());
        model.addAttribute("keyword", keyword);
        return "supplier/list";
    }

    // Menampilkan form tambah supplier baru dengan ID otomatis read-only (SUPxxx)
    @GetMapping("/tambah")
    public String formTambah(Model model) {
        Supplier supplier = new Supplier();
        supplier.setIdSupplier(supplierService.generateNextId());
        model.addAttribute("supplier", supplier);
        model.addAttribute("isEdit", false);
        return "supplier/form";
    }

    // Memproses simpan supplier baru (ID otomatis dibuat sistem)
    @PostMapping("/tambah")
    public String simpanTambah(@Valid @ModelAttribute("supplier") Supplier supplier,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            supplier.setIdSupplier(supplierService.generateNextId());
            model.addAttribute("isEdit", false);
            return "supplier/form";
        }

        Supplier tersimpan = supplierService.simpanBaru(supplier);
        redirectAttributes.addFlashAttribute("successMessage",
                "Data supplier '" + tersimpan.getNamaSupplier() + "' (" + tersimpan.getIdSupplier() + ") berhasil ditambahkan.");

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

    // Menghapus supplier via POST
    @PostMapping("/hapus/{id}")
    public String hapus(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
        try {
            supplierService.hapus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Data supplier dengan ID '" + id + "' berhasil dihapus.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Supplier dengan ID '" + id + "' tidak dapat dihapus karena sudah memiliki riwayat pembelian, pasokan, atau retur.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Gagal menghapus supplier: " + e.getMessage());
        }
        return "redirect:/supplier";
    }

    // Menampilkan daftar batch pasokan & kedaluwarsa milik supplier tertentu + form tambah batch pasokan
    @GetMapping("/{id}/pasokan")
    public String daftarPasokan(@PathVariable("id") String id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Supplier> supplierOpt = supplierService.cariBerdasarkanId(id);
        if (supplierOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Supplier dengan ID '" + id + "' tidak ditemukan.");
            return "redirect:/supplier";
        }

        PasokanForm form = new PasokanForm();
        form.setIdPasokan(pasokanSupplierService.generateNextId());
        form.setIdSupplier(id);
        form.setTglMasuk(LocalDate.now());
        form.setTglKadaluarsa(LocalDate.now().plusYears(1));
        form.setJumlah(10);

        model.addAttribute("supplier", supplierOpt.get());
        model.addAttribute("daftarPasokan", pasokanSupplierService.cariBerdasarkanSupplier(id));
        model.addAttribute("daftarObat", obatService.cariSemua(null));
        model.addAttribute("pasokanForm", form);
        return "supplier/pasokan";
    }

    // Menambahkan batch pasokan supplier beserta tanggal kadaluarsa
    @PostMapping("/{id}/pasokan")
    public String simpanPasokan(@PathVariable("id") String id,
                                @Valid @ModelAttribute("pasokanForm") PasokanForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Optional<Supplier> supplierOpt = supplierService.cariBerdasarkanId(id);
        if (supplierOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Supplier tidak ditemukan.");
            return "redirect:/supplier";
        }

        form.setIdSupplier(id);
        if (bindingResult.hasErrors()) {
            form.setIdPasokan(pasokanSupplierService.generateNextId());
            model.addAttribute("supplier", supplierOpt.get());
            model.addAttribute("daftarPasokan", pasokanSupplierService.cariBerdasarkanSupplier(id));
            model.addAttribute("daftarObat", obatService.cariSemua(null));
            return "supplier/pasokan";
        }

        var tersimpan = pasokanSupplierService.simpanPasokanBaru(form);
        redirectAttributes.addFlashAttribute("successMessage",
                "Batch pasokan '" + tersimpan.getIdPasokan() + "' berhasil dicatat dan stok obat bertambah.");
        return "redirect:/supplier/" + id + "/pasokan";
    }
}
