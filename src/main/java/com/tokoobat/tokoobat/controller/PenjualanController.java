package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.dto.DetailPenjualanItem;
import com.tokoobat.tokoobat.dto.PenjualanForm;
import com.tokoobat.tokoobat.model.Penjualan;
import com.tokoobat.tokoobat.service.ObatService;
import com.tokoobat.tokoobat.service.PelangganService;
import com.tokoobat.tokoobat.service.PenjualanService;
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
@RequestMapping("/penjualan")
public class PenjualanController {

    private final PenjualanService penjualanService;
    private final PelangganService pelangganService;
    private final ObatService obatService;

    // Constructor injection
    public PenjualanController(PenjualanService penjualanService,
                               PelangganService pelangganService,
                               ObatService obatService) {
        this.penjualanService = penjualanService;
        this.pelangganService = pelangganService;
        this.obatService = obatService;
    }

    // Menampilkan daftar riwayat penjualan dengan filter rentang tanggal opsional
    @GetMapping
    public String daftar(@RequestParam(value = "tglMulai", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglMulai,
                         @RequestParam(value = "tglSelesai", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglSelesai,
                         Model model) {
        model.addAttribute("daftarPenjualan", penjualanService.cariSemua(tglMulai, tglSelesai));
        model.addAttribute("tglMulai", tglMulai);
        model.addAttribute("tglSelesai", tglSelesai);
        return "penjualan/list";
    }

    // Menampilkan form transaksi penjualan baru
    @GetMapping("/baru")
    public String formBaru(Model model) {
        PenjualanForm form = new PenjualanForm();
        form.setTglPenjualan(LocalDate.now());
        form.setNoFakturJual(penjualanService.generateNoFaktur(LocalDate.now()));

        // Inisialisasi 1 baris kosong pertama
        form.getItems().add(new DetailPenjualanItem());

        model.addAttribute("penjualanForm", form);
        model.addAttribute("daftarPelanggan", pelangganService.cariSemua(null));
        model.addAttribute("daftarObat", obatService.cariSemua(null));
        return "penjualan/form";
    }

    // Memproses penyimpanan transaksi penjualan
    @PostMapping("/baru")
    public String simpan(@Valid @ModelAttribute("penjualanForm") PenjualanForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("daftarPelanggan", pelangganService.cariSemua(null));
            model.addAttribute("daftarObat", obatService.cariSemua(null));
            return "penjualan/form";
        }

        try {
            Penjualan penjualan = penjualanService.simpan(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Transaksi penjualan faktur '" + penjualan.getNoFakturJual() + "' berhasil disimpan dan stok obat telah dikurangi.");
            return "redirect:/penjualan/" + penjualan.getNoFakturJual();
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("daftarPelanggan", pelangganService.cariSemua(null));
            model.addAttribute("daftarObat", obatService.cariSemua(null));
            return "penjualan/form";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Gagal menyimpan transaksi penjualan: " + e.getMessage());
            model.addAttribute("daftarPelanggan", pelangganService.cariSemua(null));
            model.addAttribute("daftarObat", obatService.cariSemua(null));
            return "penjualan/form";
        }
    }

    // Menampilkan detail lengkap transaksi penjualan
    @GetMapping("/{noFaktur}")
    public String detail(@PathVariable("noFaktur") String noFaktur,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        Optional<Penjualan> opt = penjualanService.cariBerdasarkanNoFaktur(noFaktur);
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Faktur penjualan '" + noFaktur + "' tidak ditemukan.");
            return "redirect:/penjualan";
        }

        model.addAttribute("penjualan", opt.get());
        return "penjualan/detail";
    }

    // Halaman cetak nota kasir untuk pelanggan (tanpa navbar, tanpa menampilkan laba)
    @GetMapping("/{noFaktur}/nota")
    public String cetakNota(@PathVariable("noFaktur") String noFaktur,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        Optional<Penjualan> opt = penjualanService.cariBerdasarkanNoFaktur(noFaktur);
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Faktur penjualan '" + noFaktur + "' tidak ditemukan.");
            return "redirect:/penjualan";
        }

        model.addAttribute("penjualan", opt.get());
        return "penjualan/nota";
    }
}
