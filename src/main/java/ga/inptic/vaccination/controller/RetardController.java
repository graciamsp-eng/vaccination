package ga.inptic.vaccination.controller;

import ga.inptic.vaccination.service.RetardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/retards")
@RequiredArgsConstructor
public class RetardController {

    private final RetardService service;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("retards", service.lister());
        return "retards/liste";
    }
}
