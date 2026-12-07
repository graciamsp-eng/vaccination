package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.service.JournalService;
import ga.inptic.vaccination.util.Pagination;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Set;

@Controller
@RequestMapping("/journal")
@RequiredArgsConstructor
public class JournalController {

    private final JournalService service;

    @GetMapping
    public String liste(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("pg", service.lister(Pagination.demande(page, "dateHeure", "desc", Set.of("dateHeure"), "dateHeure")));
        model.addAttribute("q", "");
        model.addAttribute("tri", "dateHeure");
        model.addAttribute("sens", "desc");
        return "journal/liste";
    }
}
