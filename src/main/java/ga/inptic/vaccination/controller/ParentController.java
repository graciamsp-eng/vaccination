package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.entity.Parent;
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
@RequestMapping("/parents")
@RequiredArgsConstructor
public class ParentController {

    private static final Set<String> TRIS = Set.of("nom", "prenom", "telephone");
    private final ParentService service;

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
        return "parents/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("parent", new Parent());
        return "parents/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("parent", service.trouver(id));
        return "parents/form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute("parent") Parent parent, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "parents/form";
        }
        service.enregistrer(parent);
        ra.addFlashAttribute("succes", "Parent enregistré.");
        return "redirect:/parents";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        service.supprimer(id);
        ra.addFlashAttribute("succes", "Parent supprimé.");
        return "redirect:/parents";
    }
}
