package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.dto.EnfantForm;
import ga.inptic.vaccination.service.EnfantService;
import ga.inptic.vaccination.service.ParentService;
import ga.inptic.vaccination.util.Pagination;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Set;

@Controller
@RequestMapping("/enfants")
@RequiredArgsConstructor
public class EnfantController {

    private static final Set<String> TRIS = Set.of("nom", "prenom", "dateNaissance");
    private final EnfantService service;
    private final ParentService parentService;

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "nom") String tri,
                        @RequestParam(defaultValue = "asc") String sens,
                        Model model) {
        model.addAttribute("pg", service.lister(q.trim(), Pagination.demande(page, tri, sens, TRIS, "nom")));
        model.addAttribute("q", q);
        model.addAttribute("tri", tri);
        model.addAttribute("sens", sens);
        return "enfants/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("enfantForm", new EnfantForm());
        model.addAttribute("parents", parentService.tous());
        return "enfants/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("enfantForm", service.versFormulaire(service.trouver(id)));
        model.addAttribute("parents", parentService.tous());
        return "enfants/form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute("enfantForm") EnfantForm form, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("parents", parentService.tous());
            return "enfants/form";
        }
        service.enregistrer(form);
        ra.addFlashAttribute("succes", "Enfant enregistré.");
        return "redirect:/enfants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        service.supprimer(id);
        ra.addFlashAttribute("succes", "Enfant supprimé (ainsi que ses doses).");
        return "redirect:/enfants";
    }
}
