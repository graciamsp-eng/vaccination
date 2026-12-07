package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.dto.DoseForm;
import ga.inptic.vaccination.exception.RegleMetierException;
import ga.inptic.vaccination.service.CalendrierService;
import ga.inptic.vaccination.service.CentreService;
import ga.inptic.vaccination.service.DoseService;
import ga.inptic.vaccination.service.EnfantService;
import ga.inptic.vaccination.util.Pagination;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Set;

@Controller
@RequestMapping("/doses")
@RequiredArgsConstructor
public class DoseController {

    private static final Set<String> TRIS = Set.of("dateAdministration", "enfant.nom", "numeroLot");
    private final DoseService service;
    private final EnfantService enfantService;
    private final CalendrierService calendrierService;
    private final CentreService centreService;

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "dateAdministration") String tri,
                        @RequestParam(defaultValue = "desc") String sens,
                        Model model) {
        model.addAttribute("pg", service.lister(q.trim(), Pagination.demande(page, tri, sens, TRIS, "dateAdministration")));
        model.addAttribute("q", q);
        model.addAttribute("tri", tri);
        model.addAttribute("sens", sens);
        return "doses/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(@RequestParam(required = false) Long enfantId,
                          @RequestParam(required = false) Long calendrierId, Model model) {
        DoseForm form = new DoseForm();
        form.setEnfantId(enfantId);
        form.setCalendrierId(calendrierId);
        form.setDateAdministration(LocalDate.now());
        model.addAttribute("doseForm", form);
        listes(model);
        return "doses/form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute("doseForm") DoseForm form, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                service.enregistrer(form);
                ra.addFlashAttribute("succes", "Dose enregistrée, stock mis à jour.");
                return "redirect:/carnet/" + form.getEnfantId();
            } catch (RegleMetierException e) {
                // on reste sur le formulaire pour ne pas perdre la saisie
                model.addAttribute("erreur", e.getMessage());
            }
        }
        listes(model);
        return "doses/form";
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id, RedirectAttributes ra) {
        service.annuler(id);
        ra.addFlashAttribute("succes", "Dose annulée, stock remis.");
        return "redirect:/doses";
    }

    private void listes(Model model) {
        model.addAttribute("enfants", enfantService.tous());
        model.addAttribute("calendrier", calendrierService.lister());
        model.addAttribute("centres", centreService.tous());
    }
}
