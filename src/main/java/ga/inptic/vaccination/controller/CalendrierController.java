package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.dto.CalendrierForm;
import ga.inptic.vaccination.service.CalendrierService;
import ga.inptic.vaccination.service.VaccinService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/calendrier")
@RequiredArgsConstructor
public class CalendrierController {

    private final CalendrierService service;
    private final VaccinService vaccinService;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("lignes", service.lister());
        return "calendrier/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("calendrierForm", new CalendrierForm());
        model.addAttribute("vaccins", vaccinService.tous());
        return "calendrier/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("calendrierForm", service.versFormulaire(service.trouver(id)));
        model.addAttribute("vaccins", vaccinService.tous());
        return "calendrier/form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute("calendrierForm") CalendrierForm form, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("vaccins", vaccinService.tous());
            return "calendrier/form";
        }
        service.enregistrer(form);
        ra.addFlashAttribute("succes", "Ligne du calendrier enregistrée.");
        return "redirect:/calendrier";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        service.supprimer(id);
        ra.addFlashAttribute("succes", "Ligne du calendrier supprimée.");
        return "redirect:/calendrier";
    }
}
