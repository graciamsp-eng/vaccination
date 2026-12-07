package ga.inptic.vaccination.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Gestion centralisée des erreurs (exigence S5). */
@ControllerAdvice
@Slf4j
public class GestionnaireErreurs {

    /** Règle de gestion violée : on revient sur la page précédente avec un message d'erreur. */
    @ExceptionHandler(RegleMetierException.class)
    public String regleMetier(RegleMetierException e, HttpServletRequest req, RedirectAttributes ra) {
        ra.addFlashAttribute("erreur", e.getMessage());
        String precedente = req.getHeader("Referer");
        return "redirect:" + (precedente != null ? precedente : "/");
    }

    @ExceptionHandler({RessourceIntrouvableException.class, NoResourceFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable(Exception e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/404";
    }

    @ExceptionHandler(AccesInterditException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String interdit() {
        return "error/403";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String erreurInattendue(Exception e) {
        log.error("Erreur inattendue", e);
        return "error/5xx";
    }
}
