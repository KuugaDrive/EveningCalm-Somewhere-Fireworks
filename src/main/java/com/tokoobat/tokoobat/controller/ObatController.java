package com.tokoobat.tokoobat.controller;

import com.tokoobat.tokoobat.repository.ObatRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/obat")
public class ObatController {

    private final ObatRepository obatRepository;

    public ObatController(ObatRepository obatRepository) {
        this.obatRepository = obatRepository;
    }

    @GetMapping
    public String daftar(Model model) {
        model.addAttribute("daftarObat", obatRepository.findAll());
        return "obat/list";   // → templates/obat/list.html
    }
}