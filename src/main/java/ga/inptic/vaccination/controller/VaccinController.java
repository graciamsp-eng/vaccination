package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.entity.Vaccin;
import ga.inptic.vaccination.service.VaccinService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vaccins")
@RequiredArgsConstructor
public class VaccinController {

    private final VaccinService service;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("vaccins", service.tous());
        return "vaccins/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("vaccin", new Vaccin());
        return "vaccins/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("vaccin", service.trouver(id));
        return "vaccins/form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute("vaccin") Vaccin vaccin, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "vaccins/form";
        }
        service.enregistrer(vaccin);
        ra.addFlashAttribute("succes", "Vaccin enregistré.");
        return "redirect:/vaccins";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        service.supprimer(id);
        ra.addFlashAttribute("succes", "Vaccin supprimé.");
        return "redirect:/vaccins";
    }
}
