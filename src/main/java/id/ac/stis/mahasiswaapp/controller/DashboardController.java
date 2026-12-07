package id.ac.stis.mahasiswaapp.controller;

import id.ac.stis.mahasiswaapp.service.MahasiswaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final MahasiswaService service;

    public DashboardController(MahasiswaService service) {
        this.service = service;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        var data = service.jumlahPerJurusan();
        model.addAttribute("data", data);
        model.addAttribute("total", data.stream().mapToLong(d -> d.getJumlah()).sum());
        return "dashboard";
    }
}
