package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.service.CarnetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/carnet")
@RequiredArgsConstructor
public class CarnetController {

    private final CarnetService carnetService;

    @GetMapping("/{enfantId}")
    public String carnet(@PathVariable Long enfantId, Model model) {
        model.addAttribute("carnet", carnetService.construire(enfantId));
        model.addAttribute("retour", "/enfants");
        model.addAttribute("personnel", true);
        return "carnet/carnet";
    }
}
