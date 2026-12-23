package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.dto.DetailReturItem;
import com.tokoobat.tokoobat.dto.ReturForm;
import com.tokoobat.tokoobat.model.ReturObat;
import com.tokoobat.tokoobat.service.ObatService;
import com.tokoobat.tokoobat.service.ReturService;
import com.tokoobat.tokoobat.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequestMapping("/retur")
public class ReturController {

    private final ReturService returService;
    private final SupplierService supplierService;
    private final ObatService obatService;

    // Constructor injection
    public ReturController(ReturService returService,
                           SupplierService supplierService,
                           ObatService obatService) {
        this.returService = returService;
        this.supplierService = supplierService;
        this.obatService = obatService;
    }

    // Menampilkan daftar riwayat retur obat ke supplier dengan filter tanggal opsional
    @GetMapping
    public String daftar(@RequestParam(value = "tglMulai", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglMulai,
                         @RequestParam(value = "tglSelesai", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglSelesai,
                         Model model) {
        model.addAttribute("daftarRetur", returService.cariSemua(tglMulai, tglSelesai));
        model.addAttribute("tglMulai", tglMulai);
        model.addAttribute("tglSelesai", tglSelesai);
        return "retur/list";
    }

    // Menampilkan form input retur obat baru dengan nomor retur otomatis (RTRxxx)
    @GetMapping("/baru")
    public String formBaru(Model model) {
        ReturForm form = new ReturForm();
        form.setTglRetur(LocalDate.now());
        form.setNoRetur(returService.generateNoRetur());

        // Inisialisasi 1 baris kosong pertama
        form.getItems().add(new DetailReturItem());

        model.addAttribute("returForm", form);
        model.addAttribute("daftarSupplier", supplierService.cariSemua(null));
        model.addAttribute("daftarObat", obatService.cariSemua(null));
        return "retur/form";
    }

    // Memproses penyimpanan transaksi retur obat
    @PostMapping("/baru")
    public String simpan(@Valid @ModelAttribute("returForm") ReturForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("daftarSupplier", supplierService.cariSemua(null));
            model.addAttribute("daftarObat", obatService.cariSemua(null));
            return "retur/form";
        }

        try {
            ReturObat retur = returService.simpan(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Transaksi retur '" + retur.getNoRetur() + "' berhasil disimpan dan stok obat telah dikurangi.");
            return "redirect:/retur/" + retur.getNoRetur();
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("daftarSupplier", supplierService.cariSemua(null));
            model.addAttribute("daftarObat", obatService.cariSemua(null));
            return "retur/form";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Gagal menyimpan transaksi retur: " + e.getMessage());
            model.addAttribute("daftarSupplier", supplierService.cariSemua(null));
            model.addAttribute("daftarObat", obatService.cariSemua(null));
            return "retur/form";
        }
    }

    // Menampilkan detail lengkap transaksi retur obat
    @GetMapping("/{noRetur}")
    public String detail(@PathVariable("noRetur") String noRetur,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        Optional<ReturObat> opt = returService.cariBerdasarkanNoRetur(noRetur);
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Faktur retur '" + noRetur + "' tidak ditemukan.");
            return "redirect:/retur";
        }

        model.addAttribute("retur", opt.get());
        return "retur/detail";
    }
}
