package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.service.StatistiqueService;
import ga.inptic.vaccination.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class AccueilController {

    private final StatistiqueService statistiqueService;
    private final StockService stockService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String accueil(Authentication auth, Model model) {
        boolean parent = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PARENT"));
        if (parent) {
            return "redirect:/espace-parent";
        }
        model.addAttribute("ind", statistiqueService.indicateurs());
        model.addAttribute("alertes", stockService.alertes());
        return "dashboard";
    }
}
