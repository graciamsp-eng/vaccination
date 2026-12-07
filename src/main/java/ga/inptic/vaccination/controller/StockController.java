package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.dto.StockForm;
import ga.inptic.vaccination.service.CentreService;
import ga.inptic.vaccination.service.StockService;
import ga.inptic.vaccination.service.VaccinService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService service;
    private final CentreService centreService;
    private final VaccinService vaccinService;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("stocks", service.lister());
        return "stocks/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        StockForm form = new StockForm();
        form.setSeuilAlerte(10);
        model.addAttribute("stockForm", form);
        listes(model);
        return "stocks/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("stockForm", service.versFormulaire(service.trouver(id)));
        listes(model);
        return "stocks/form";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(@Valid @ModelAttribute("stockForm") StockForm form, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            listes(model);
            return "stocks/form";
        }
        service.enregistrer(form);
        ra.addFlashAttribute("succes", "Stock enregistré.");
        return "redirect:/stocks";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        service.supprimer(id);
        ra.addFlashAttribute("succes", "Ligne de stock supprimée.");
        return "redirect:/stocks";
    }

    private void listes(Model model) {
        model.addAttribute("centres", centreService.tous());
        model.addAttribute("vaccins", vaccinService.tous());
    }
}
