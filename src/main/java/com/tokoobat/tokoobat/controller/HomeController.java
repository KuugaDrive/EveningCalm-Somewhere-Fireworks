package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final DashboardService dashboardService;

    // Constructor injection
    public HomeController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // Menampilkan halaman utama (dashboard) dengan 4 metrik ringkasan
    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("totalJenisObat", dashboardService.hitungTotalJenisObat());
        model.addAttribute("obatStokMenipis", dashboardService.hitungObatStokMenipis());
        model.addAttribute("obatKadaluarsa", dashboardService.hitungObatKadaluarsa());
        model.addAttribute("penjualanHariIni", dashboardService.hitungPenjualanHariIni());
        return "index"; // Mengarah ke templates/index.html
    }
}
