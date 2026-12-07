package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.dto.Carnet;
import ga.inptic.vaccination.entity.Parent;
import ga.inptic.vaccination.exception.AccesInterditException;
import ga.inptic.vaccination.repository.EnfantRepository;
import ga.inptic.vaccination.repository.UtilisateurRepository;
import ga.inptic.vaccination.service.CarnetService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/** Espace du parent : lecture seule, uniquement les carnets de ses propres enfants. */
@Controller
@RequestMapping("/espace-parent")
@RequiredArgsConstructor
public class EspaceParentController {

    private final UtilisateurRepository utilisateurRepo;
    private final EnfantRepository enfantRepo;
    private final CarnetService carnetService;

    @GetMapping
    public String accueil(Authentication auth, Model model) {
        Parent parent = parentConnecte(auth);
        model.addAttribute("parent", parent);
        model.addAttribute("enfants", parent == null ? List.of() : enfantRepo.findByParentIdOrderByDateNaissanceDesc(parent.getId()));
        return "espace-parent/accueil";
    }

    @GetMapping("/carnet/{enfantId}")
    public String carnet(@PathVariable Long enfantId, Authentication auth, Model model) {
        Parent parent = parentConnecte(auth);
        Carnet carnet = carnetService.construire(enfantId);
        if (parent == null || !carnet.getEnfant().getParent().getId().equals(parent.getId())) {
            throw new AccesInterditException();
        }
        model.addAttribute("carnet", carnet);
        model.addAttribute("retour", "/espace-parent");
        model.addAttribute("personnel", false);
        return "carnet/carnet";
    }

    private Parent parentConnecte(Authentication auth) {
        return utilisateurRepo.findByUsername(auth.getName()).map(u -> u.getParent()).orElse(null);
    }
}
