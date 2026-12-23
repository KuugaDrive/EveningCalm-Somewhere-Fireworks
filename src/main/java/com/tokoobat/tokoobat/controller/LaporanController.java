package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.dto.LaporanLabaDto;
import com.tokoobat.tokoobat.dto.LaporanPembelianDto;
import com.tokoobat.tokoobat.dto.LaporanPenjualanDto;
import com.tokoobat.tokoobat.dto.LaporanStokDto;
import com.tokoobat.tokoobat.service.LaporanService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/laporan")
public class LaporanController {

    private final LaporanService laporanService;

    // Injeksi dependensi via constructor
    public LaporanController(LaporanService laporanService) {
        this.laporanService = laporanService;
    }

    // =========================================================================
    // 1. LAPORAN PENJUALAN
    // =========================================================================

    @GetMapping("/penjualan")
    public String indexPenjualan(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglMulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglSelesai,
            Model model) {

        List<LaporanPenjualanDto> data = laporanService.getLaporanPenjualan(tglMulai, tglSelesai);

        // Hitung total nilai penjualan dan jumlah item
        BigDecimal grandTotal = data.stream()
                .map(d -> d.getSubtotal() != null ? d.getSubtotal() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalJumlah = data.stream().mapToInt(LaporanPenjualanDto::getJumlah).sum();
        long jumlahFaktur = data.stream().map(LaporanPenjualanDto::getNoFaktur).distinct().count();

        model.addAttribute("dataList", data);
        model.addAttribute("tglMulai", tglMulai);
        model.addAttribute("tglSelesai", tglSelesai);
        model.addAttribute("grandTotal", grandTotal);
        model.addAttribute("totalJumlah", totalJumlah);
        model.addAttribute("jumlahFaktur", jumlahFaktur);

        return "laporan/penjualan";
    }

    @GetMapping("/penjualan/csv")
    public void downloadCsvPenjualan(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglMulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglSelesai,
            HttpServletResponse response) throws IOException {

        List<LaporanPenjualanDto> data = laporanService.getLaporanPenjualan(tglMulai, tglSelesai);

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"laporan-penjualan.csv\"");

        PrintWriter writer = response.getWriter();
        // Tulis BOM UTF-8 agar Excel mengenali UTF-8 tanpa teks berantakan
        writer.write('\uFEFF');

        // Header CSV
        writer.println(String.join(",",
                escapeCsv("No. Faktur"),
                escapeCsv("Tanggal Jual"),
                escapeCsv("Nama Pelanggan"),
                escapeCsv("Nama Obat"),
                escapeCsv("Harga Satuan"),
                escapeCsv("Jumlah"),
                escapeCsv("Subtotal")
        ));

        // Data baris
        for (LaporanPenjualanDto row : data) {
            writer.println(String.join(",",
                    escapeCsv(row.getNoFaktur()),
                    escapeCsv(row.getTanggalJual() != null ? row.getTanggalJual().toString() : ""),
                    escapeCsv(row.getNamaPelanggan()),
                    escapeCsv(row.getNamaObat()),
                    escapeCsv(row.getHargaSatuan() != null ? row.getHargaSatuan().toString() : "0"),
                    escapeCsv(String.valueOf(row.getJumlah())),
                    escapeCsv(row.getSubtotal() != null ? row.getSubtotal().toString() : "0")
            ));
        }
        writer.flush();
    }

    // =========================================================================
    // 2. LAPORAN PEMBELIAN
    // =========================================================================

    @GetMapping("/pembelian")
    public String indexPembelian(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglMulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglSelesai,
            Model model) {

        List<LaporanPembelianDto> data = laporanService.getLaporanPembelian(tglMulai, tglSelesai);

        // Hitung total nilai pembelian dan jumlah unit
        BigDecimal grandTotal = data.stream()
                .map(d -> d.getSubtotal() != null ? d.getSubtotal() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalJumlah = data.stream().mapToInt(LaporanPembelianDto::getJumlah).sum();
        long jumlahFaktur = data.stream().map(LaporanPembelianDto::getNoFakturBeli).distinct().count();

        model.addAttribute("dataList", data);
        model.addAttribute("tglMulai", tglMulai);
        model.addAttribute("tglSelesai", tglSelesai);
        model.addAttribute("grandTotal", grandTotal);
        model.addAttribute("totalJumlah", totalJumlah);
        model.addAttribute("jumlahFaktur", jumlahFaktur);

        return "laporan/pembelian";
    }

    @GetMapping("/pembelian/csv")
    public void downloadCsvPembelian(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglMulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglSelesai,
            HttpServletResponse response) throws IOException {

        List<LaporanPembelianDto> data = laporanService.getLaporanPembelian(tglMulai, tglSelesai);

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"laporan-pembelian.csv\"");

        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF'); // BOM UTF-8

        // Header CSV
        writer.println(String.join(",",
                escapeCsv("No. Faktur Beli"),
                escapeCsv("Tanggal Beli"),
                escapeCsv("Nama Supplier"),
                escapeCsv("Nama Obat"),
                escapeCsv("Harga Beli"),
                escapeCsv("Jumlah"),
                escapeCsv("Subtotal")
        ));

        // Data baris
        for (LaporanPembelianDto row : data) {
            writer.println(String.join(",",
                    escapeCsv(row.getNoFakturBeli()),
                    escapeCsv(row.getTanggalBeli() != null ? row.getTanggalBeli().toString() : ""),
                    escapeCsv(row.getNamaSupplier()),
                    escapeCsv(row.getNamaObat()),
                    escapeCsv(row.getHargaBeli() != null ? row.getHargaBeli().toString() : "0"),
                    escapeCsv(String.valueOf(row.getJumlah())),
                    escapeCsv(row.getSubtotal() != null ? row.getSubtotal().toString() : "0")
            ));
        }
        writer.flush();
    }

    // =========================================================================
    // 3. LAPORAN STOK & KADALUARSA
    // =========================================================================

    @GetMapping("/stok")
    public String indexStok(
            @RequestParam(required = false, defaultValue = "semua") String filter,
            Model model) {

        List<LaporanStokDto> data = laporanService.getLaporanStok(filter);

        model.addAttribute("dataList", data);
        model.addAttribute("currentFilter", filter);

        return "laporan/stok";
    }

    @GetMapping("/stok/csv")
    public void downloadCsvStok(
            @RequestParam(required = false, defaultValue = "semua") String filter,
            HttpServletResponse response) throws IOException {

        List<LaporanStokDto> data = laporanService.getLaporanStok(filter);

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"laporan-stok-kadaluarsa.csv\"");

        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF'); // BOM UTF-8

        // Header CSV
        writer.println(String.join(",",
                escapeCsv("ID Pasokan"),
                escapeCsv("ID Obat"),
                escapeCsv("Nama Obat"),
                escapeCsv("Kategori"),
                escapeCsv("Supplier"),
                escapeCsv("No. Batch"),
                escapeCsv("Stok Tersedia"),
                escapeCsv("Tgl Kadaluarsa"),
                escapeCsv("Status Kadaluarsa")
        ));

        // Data baris
        for (LaporanStokDto row : data) {
            writer.println(String.join(",",
                    escapeCsv(row.getIdPasokan()),
                    escapeCsv(row.getIdObat()),
                    escapeCsv(row.getNamaObat()),
                    escapeCsv(row.getKategori()),
                    escapeCsv(row.getNamaSupplier()),
                    escapeCsv(row.getNoBatch()),
                    escapeCsv(String.valueOf(row.getStokTersedia())),
                    escapeCsv(row.getTglKadaluarsa() != null ? row.getTglKadaluarsa().toString() : ""),
                    escapeCsv(row.getStatusKadaluarsa())
            ));
        }
        writer.flush();
    }

    // =========================================================================
    // 4. LAPORAN LABA
    // =========================================================================

    @GetMapping("/laba")
    public String indexLaba(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglMulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglSelesai,
            Model model) {

        List<LaporanLabaDto> data = laporanService.getLaporanLaba(tglMulai, tglSelesai);

        // Hitung total akumulasi
        BigDecimal totalPendapatan = data.stream()
                .map(d -> d.getTotalPendapatan() != null ? d.getTotalPendapatan() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalModal = data.stream()
                .map(d -> d.getTotalModalHpp() != null ? d.getTotalModalHpp() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalLaba = data.stream()
                .map(d -> d.getLabaBersih() != null ? d.getLabaBersih() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalJumlah = data.stream().mapToInt(LaporanLabaDto::getJumlahTerjual).sum();
        long jumlahFaktur = data.stream().map(LaporanLabaDto::getNoFaktur).distinct().count();
        BigDecimal marginPersen = BigDecimal.ZERO;
        if (totalPendapatan.compareTo(BigDecimal.ZERO) > 0) {
            marginPersen = totalLaba.multiply(BigDecimal.valueOf(100))
                    .divide(totalPendapatan, 2, java.math.RoundingMode.HALF_UP);
        }

        model.addAttribute("dataList", data);
        model.addAttribute("tglMulai", tglMulai);
        model.addAttribute("tglSelesai", tglSelesai);
        model.addAttribute("totalPendapatan", totalPendapatan);
        model.addAttribute("totalModal", totalModal);
        model.addAttribute("totalLaba", totalLaba);
        model.addAttribute("totalJumlah", totalJumlah);
        model.addAttribute("jumlahFaktur", jumlahFaktur);
        model.addAttribute("marginPersen", marginPersen);

        return "laporan/laba";
    }

    @GetMapping("/laba/csv")
    public void downloadCsvLaba(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglMulai,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tglSelesai,
            HttpServletResponse response) throws IOException {

        List<LaporanLabaDto> data = laporanService.getLaporanLaba(tglMulai, tglSelesai);

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"laporan-laba.csv\"");

        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF'); // BOM UTF-8

        // Header CSV
        writer.println(String.join(",",
                escapeCsv("No. Faktur"),
                escapeCsv("Tanggal"),
                escapeCsv("Nama Obat"),
                escapeCsv("Jumlah Terjual"),
                escapeCsv("Total Pendapatan"),
                escapeCsv("Total Modal (HPP)"),
                escapeCsv("Laba Bersih")
        ));

        // Data baris
        for (LaporanLabaDto row : data) {
            writer.println(String.join(",",
                    escapeCsv(row.getNoFaktur()),
                    escapeCsv(row.getTanggal() != null ? row.getTanggal().toString() : ""),
                    escapeCsv(row.getNamaObat()),
                    escapeCsv(String.valueOf(row.getJumlahTerjual())),
                    escapeCsv(row.getTotalPendapatan() != null ? row.getTotalPendapatan().toString() : "0"),
                    escapeCsv(row.getTotalModalHpp() != null ? row.getTotalModalHpp().toString() : "0"),
                    escapeCsv(row.getLabaBersih() != null ? row.getLabaBersih().toString() : "0")
            ));
        }
        writer.flush();
    }

    // Helper untuk escape format CSV: membungkus kutip ganda dan menggandakan kutip jika ada
    private String escapeCsv(String value) {
        if (value == null) {
            return "\"\"";
        }
        // Jika mengandung koma, kutip ganda, atau baris baru, bungkus dengan tanda kutip ganda
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return "\"" + value + "\"";
    }
}
