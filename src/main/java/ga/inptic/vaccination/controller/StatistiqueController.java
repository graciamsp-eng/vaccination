package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.dto.CouvertureLigne;
import ga.inptic.vaccination.service.StatistiqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/statistiques")
@RequiredArgsConstructor
public class StatistiqueController {

    private final StatistiqueService service;

    @GetMapping
    public String couverture(Model model) {
        model.addAttribute("lignes", service.couverture());
        return "statistiques/couverture";
    }

    /** Extension E2 : export CSV des statistiques (séparateur ; pour Excel). */
    @GetMapping("/export.csv")
    public ResponseEntity<String> exporter() {
        StringBuilder sb = new StringBuilder("\uFEFFVaccin;Enfants éligibles;Enfants vaccinés;Couverture (%)\n");
        for (CouvertureLigne c : service.couverture()) {
            sb.append(c.getLibelle()).append(';').append(c.getEligibles()).append(';')
              .append(c.getVaccines()).append(';').append(c.getTaux()).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=couverture-vaccinale.csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(sb.toString());
    }
}
