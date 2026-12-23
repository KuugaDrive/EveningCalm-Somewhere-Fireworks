package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Menyediakan atribut global untuk layout sidebar (rute aktif, breadcrumb, & indikator notifikasi stok/kadaluarsa).
 */
@ControllerAdvice
public class GlobalModelAdvice {

    private final DashboardService dashboardService;

    public GlobalModelAdvice(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request != null ? request.getRequestURI() : "/";
    }

    @ModelAttribute("breadcrumbTitle")
    public String breadcrumbTitle(HttpServletRequest request) {
        String path = request != null ? request.getRequestURI() : "/";
        if (path == null || "/".equals(path)) return "Dashboard";
        if (path.startsWith("/obat/tambah")) return "Tambah Obat";
        if (path.startsWith("/obat/ubah")) return "Ubah Obat";
        if (path.startsWith("/obat")) return "Master Obat";
        if (path.contains("/pasokan")) return "Pasokan Supplier";
        if (path.startsWith("/supplier")) return "Supplier";
        if (path.startsWith("/pelanggan")) return "Pelanggan";
        if (path.startsWith("/penjualan/baru")) return "Kasir Penjualan";
        if (path.startsWith("/penjualan")) return "Penjualan";
        if (path.startsWith("/pembelian/baru")) return "Pembelian Baru";
        if (path.startsWith("/pembelian")) return "Pembelian";
        if (path.startsWith("/retur/baru")) return "Retur Baru";
        if (path.startsWith("/retur")) return "Retur Obat";
        if ("/laporan/penjualan".equals(path)) return "Laporan Penjualan";
        if ("/laporan/pembelian".equals(path)) return "Laporan Pembelian";
        if ("/laporan/stok".equals(path)) return "Laporan Stok & Kadaluarsa";
        if ("/laporan/laba".equals(path)) return "Laporan Laba Bersih";
        return "Halaman";
    }

    @ModelAttribute("globalStokMenipis")
    public long globalStokMenipis() {
        return dashboardService.hitungObatStokMenipis();
    }

    @ModelAttribute("globalKadaluarsa")
    public long globalKadaluarsa() {
        return dashboardService.hitungBatchKadaluarsa();
    }

    @ModelAttribute("globalHampirKadaluarsa")
    public long globalHampirKadaluarsa() {
        return dashboardService.hitungBatchHampirKadaluarsa();
    }
}
