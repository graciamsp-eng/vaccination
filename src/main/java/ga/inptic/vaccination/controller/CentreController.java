package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.entity.CentreSante;
import ga.inptic.vaccination.service.CentreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/centres")
@RequiredArgsConstructor
public class CentreController {

    private final CentreService service;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("centres", service.tous());
        return "centres/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("centre", new CentreSante());
        return "centres/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("centre", service.trouver(id));
        return "centres/form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute("centre") CentreSante centre, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "centres/form";
        }
        service.enregistrer(centre);
        ra.addFlashAttribute("succes", "Centre enregistré.");
        return "redirect:/centres";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        service.supprimer(id);
        ra.addFlashAttribute("succes", "Centre supprimé.");
        return "redirect:/centres";
    }
}
