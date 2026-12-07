package id.ac.stis.mahasiswaapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Endpoint uji dari modul (bagian 5.2)
    @GetMapping("/hello")
    public String hello(Model model) {
        model.addAttribute("message", "Spring Boot berjalan!");
        return "hello";
    }

    // Halaman utama: menampilkan templates/home.html
    @GetMapping("/")
    public String home() {
        return "home";
    }
}