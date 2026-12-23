package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.model.Obat;
import com.tokoobat.tokoobat.service.ObatService;
import com.tokoobat.tokoobat.service.PasokanSupplierService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/obat")
public class ObatController {

    private final ObatService obatService;
    private final PasokanSupplierService pasokanSupplierService;

    // Constructor injection
    public ObatController(ObatService obatService, PasokanSupplierService pasokanSupplierService) {
        this.obatService = obatService;
        this.pasokanSupplierService = pasokanSupplierService;
    }

    // Menampilkan daftar obat; tanggal kadaluarsa terdekat diambil dari tabel pasokan_supplier
    @GetMapping
    public String daftar(@RequestParam(value = "keyword", required = false) String keyword,
                         @RequestParam(value = "kategori", required = false) String kategori,
                         @RequestParam(value = "status", required = false, defaultValue = "semua") String status,
                         Model model) {
        List<Obat> semuaObat = obatService.cariSemua(null);
        Map<String, LocalDate> petaKadaluarsa = pasokanSupplierService.ambilPetaKadaluarsaTerdekat();
        LocalDate hariIni = LocalDate.now();

        long totalSemua = semuaObat.size();
        long totalMenipis = semuaObat.stream().filter(o -> o.getStok() <= 10).count();
        long totalKadaluarsa = semuaObat.stream()
                .filter(o -> {
                    LocalDate exp = petaKadaluarsa.get(o.getIdObat());
                    return exp != null && !exp.isAfter(hariIni);
                })
                .count();
        long totalAman = semuaObat.stream()
                .filter(o -> {
                    LocalDate exp = petaKadaluarsa.get(o.getIdObat());
                    return o.getStok() > 10 && (exp == null || exp.isAfter(hariIni));
                })
                .count();

        List<String> daftarKategori = semuaObat.stream()
                .map(Obat::getKategori)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(k -> !k.isEmpty())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        List<Obat> hasilFilter = obatService.cariSemua(keyword).stream()
                .filter(o -> kategori == null || kategori.isBlank()
                        || (o.getKategori() != null && o.getKategori().equalsIgnoreCase(kategori.trim())))
                .filter(o -> {
                    if ("menipis".equalsIgnoreCase(status)) {
                        return o.getStok() <= 10;
                    }
                    if ("kadaluarsa".equalsIgnoreCase(status)) {
                        LocalDate exp = petaKadaluarsa.get(o.getIdObat());
                        return exp != null && !exp.isAfter(hariIni);
                    }
                    return true;
                })
                .collect(Collectors.toList());

        model.addAttribute("daftarObat", hasilFilter);
        model.addAttribute("petaKadaluarsa", petaKadaluarsa);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedKategori", kategori);
        model.addAttribute("currentStatus", status);
        model.addAttribute("daftarKategori", daftarKategori);
        model.addAttribute("totalSemuaObat", totalSemua);
        model.addAttribute("totalStokAman", totalAman);
        model.addAttribute("totalStokMenipis", totalMenipis);
        model.addAttribute("totalKadaluarsa", totalKadaluarsa);
        return "obat/list";
    }

    // Menampilkan form tambah obat baru dengan ID otomatis read-only (OBTxxx)
    @GetMapping("/tambah")
    public String formTambah(Model model) {
        Obat obat = new Obat();
        obat.setIdObat(obatService.generateNextId());
        model.addAttribute("obat", obat);
        model.addAttribute("isEdit", false);
        return "obat/form";
    }

    // Memproses penyimpanan obat baru (ID tetap dibuat otomatis oleh service)
    @PostMapping("/tambah")
    public String simpanTambah(@Valid @ModelAttribute("obat") Obat obat,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            obat.setIdObat(obatService.generateNextId());
            model.addAttribute("isEdit", false);
            return "obat/form";
        }

        Obat tersimpan = obatService.simpanBaru(obat);

        if (tersimpan.getHargaJual() != null && tersimpan.getHargaBeli() != null
                && tersimpan.getHargaJual().compareTo(tersimpan.getHargaBeli()) < 0) {
            redirectAttributes.addFlashAttribute("warningMessage",
                    "Data obat '" + tersimpan.getNamaObat() + "' (" + tersimpan.getIdObat() + ") berhasil disimpan. PERHATIAN: Harga jual lebih rendah dari harga beli!");
        } else {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Data obat '" + tersimpan.getNamaObat() + "' (" + tersimpan.getIdObat() + ") berhasil ditambahkan.");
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
        model.addAttribute("daftarPasokanObat", pasokanSupplierService.cariBerdasarkanObat(id));
        return "obat/form";
    }

    // Memproses perubahan data obat
    @PostMapping("/ubah/{id}")
    public String simpanUbah(@PathVariable("id") String id,
                             @Valid @ModelAttribute("obat") Obat obat,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        obat.setIdObat(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("daftarPasokanObat", pasokanSupplierService.cariBerdasarkanObat(id));
            return "obat/form";
        }

        obatService.ubah(id, obat);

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
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Obat dengan ID '" + id + "' tidak dapat dihapus karena sudah memiliki riwayat transaksi atau pasokan.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Gagal menghapus obat: " + e.getMessage());
        }
        return "redirect:/obat";
    }
}
