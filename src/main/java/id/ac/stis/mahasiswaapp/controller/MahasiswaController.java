package id.ac.stis.mahasiswaapp.controller;

import id.ac.stis.mahasiswaapp.entity.Mahasiswa;
import id.ac.stis.mahasiswaapp.service.MahasiswaService;
import id.ac.stis.mahasiswaapp.service.NimException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mahasiswa")
public class MahasiswaController {

    private final MahasiswaService service;

    public MahasiswaController(MahasiswaService service) {
        this.service = service;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "5") int size,
                       @RequestParam(name = "sort", defaultValue = "nim") String sortBy,
                       @RequestParam(defaultValue = "asc") String dir,
                       Model model) {
        Page<Mahasiswa> hasil = service.findPage(keyword, page, size, sortBy, dir);
        model.addAttribute("page", hasil);
        model.addAttribute("mahasiswaList", hasil.getContent());
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("dir", dir);
        return "mahasiswa/list";
    }

    @GetMapping("/baru")
    public String createForm(Model model) {
        model.addAttribute("mahasiswa", new Mahasiswa());
        siapkanForm(model, false);
        return "mahasiswa/form";
    }
    @PostMapping
    public String save(@Valid @ModelAttribute("mahasiswa") Mahasiswa mahasiswa,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                service.create(mahasiswa);
            } catch (NimException e) {
                result.rejectValue("nim", "nim.duplikat", e.getMessage());
            }
        }
        if (result.hasErrors()) {
            siapkanForm(model, false);
            return "mahasiswa/form";
        }
        redirect.addFlashAttribute("success", "Data mahasiswa berhasil disimpan.");
        return "redirect:/mahasiswa";
    }

    @GetMapping("/{nim}")
    public String detail(@PathVariable String nim, Model model) {
        model.addAttribute("mahasiswa", service.findByNim(nim));
        return "mahasiswa/detail";
    }

    @GetMapping("/{nim}/edit")
    public String editForm(@PathVariable String nim, Model model) {
        model.addAttribute("mahasiswa", service.findByNim(nim));
        siapkanForm(model, true);
        return "mahasiswa/form";
    }
    @PostMapping("/{nim}/update")
    public String update(@PathVariable String nim,
                         @Valid @ModelAttribute("mahasiswa") Mahasiswa mahasiswa,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirect) {
        mahasiswa.setNim(nim);
        if (result.hasErrors()) {
            siapkanForm(model, true);
            return "mahasiswa/form";
        }
        service.update(nim, mahasiswa);
        redirect.addFlashAttribute("success", "Data mahasiswa berhasil diperbarui.");
        return "redirect:/mahasiswa";
    }

    @PostMapping("/{nim}/hapus")
    public String delete(@PathVariable String nim, RedirectAttributes redirect) {
        service.deleteByNim(nim);
        redirect.addFlashAttribute("success", "Data mahasiswa berhasil dihapus.");
        return "redirect:/mahasiswa";
    }

    private void siapkanForm(Model model, boolean editMode) {
        model.addAttribute("editMode", editMode);
        model.addAttribute("formTitle", editMode ? "Edit Mahasiswa" : "Tambah Mahasiswa");
    }
}