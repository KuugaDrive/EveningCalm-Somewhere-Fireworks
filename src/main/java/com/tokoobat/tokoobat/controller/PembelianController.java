package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.dto.DetailPembelianItem;
import com.tokoobat.tokoobat.dto.PembelianForm;
import com.tokoobat.tokoobat.model.Pembelian;
import com.tokoobat.tokoobat.service.ObatService;
import com.tokoobat.tokoobat.service.PembelianService;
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
@RequestMapping("/pembelian")
public class PembelianController {

    private final PembelianService pembelianService;
    private final SupplierService supplierService;
    private final ObatService obatService;

    // Constructor injection
    public PembelianController(PembelianService pembelianService,
                               SupplierService supplierService,
                               ObatService obatService) {
        this.pembelianService = pembelianService;
        this.supplierService = supplierService;
        this.obatService = obatService;
    }

    // Menampilkan daftar riwayat pembelian dengan filter tanggal opsional
    @GetMapping
    public String daftar(@RequestParam(value = "tglMulai", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglMulai,
                         @RequestParam(value = "tglSelesai", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglSelesai,
                         Model model) {
        model.addAttribute("daftarPembelian", pembelianService.cariSemua(tglMulai, tglSelesai));
        model.addAttribute("tglMulai", tglMulai);
        model.addAttribute("tglSelesai", tglSelesai);
        return "pembelian/list";
    }

    // Menampilkan form transaksi pembelian baru dengan nomor faktur otomatis (BLIxxx)
    @GetMapping("/baru")
    public String formBaru(Model model) {
        PembelianForm form = new PembelianForm();
        form.setTglPembelian(LocalDate.now());
        form.setNoFakturBeli(pembelianService.generateNoFaktur());

        DetailPembelianItem itemAwal = new DetailPembelianItem();
        itemAwal.setTglKadaluarsa(LocalDate.now().plusYears(1));
        form.getItems().add(itemAwal);

        model.addAttribute("pembelianForm", form);
        model.addAttribute("daftarSupplier", supplierService.cariSemua(null));
        model.addAttribute("daftarObat", obatService.cariSemua(null));
        return "pembelian/form";
    }

    // Memproses penyimpanan transaksi pembelian
    @PostMapping("/baru")
    public String simpan(@Valid @ModelAttribute("pembelianForm") PembelianForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            form.setNoFakturBeli(pembelianService.generateNoFaktur());
            model.addAttribute("daftarSupplier", supplierService.cariSemua(null));
            model.addAttribute("daftarObat", obatService.cariSemua(null));
            return "pembelian/form";
        }

        try {
            Pembelian pembelian = pembelianService.simpan(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Transaksi pembelian '" + pembelian.getNoFakturBeli() + "' berhasil disimpan, stok obat bertambah, dan batch kadaluarsa tercatat.");
            return "redirect:/pembelian/" + pembelian.getNoFakturBeli();
        } catch (IllegalArgumentException e) {
            form.setNoFakturBeli(pembelianService.generateNoFaktur());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("daftarSupplier", supplierService.cariSemua(null));
            model.addAttribute("daftarObat", obatService.cariSemua(null));
            return "pembelian/form";
        } catch (Exception e) {
            form.setNoFakturBeli(pembelianService.generateNoFaktur());
            model.addAttribute("errorMessage", "Gagal menyimpan transaksi pembelian: " + e.getMessage());
            model.addAttribute("daftarSupplier", supplierService.cariSemua(null));
            model.addAttribute("daftarObat", obatService.cariSemua(null));
            return "pembelian/form";
        }
    }

    // Menampilkan detail lengkap suatu transaksi pembelian
    @GetMapping("/{noFaktur}")
    public String detail(@PathVariable("noFaktur") String noFaktur,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        Optional<Pembelian> pembelianOptional = pembelianService.cariBerdasarkanNoFaktur(noFaktur);
        if (pembelianOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Faktur pembelian '" + noFaktur + "' tidak ditemukan.");
            return "redirect:/pembelian";
        }

        model.addAttribute("pembelian", pembelianOptional.get());
        return "pembelian/detail";
    }
}
