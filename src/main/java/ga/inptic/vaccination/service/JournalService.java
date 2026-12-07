package ga.inptic.vaccination.service;

import ga.inptic.vaccination.entity.JournalAction;
import ga.inptic.vaccination.repository.JournalActionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/** Journalisation des actions importantes : qui, quoi, quand (exigence S8). */
@Service
@RequiredArgsConstructor
@Slf4j
public class JournalService {

    private final JournalActionRepository repo;

    public String utilisateurCourant() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a == null ? "système" : a.getName();
    }

    public void enregistrer(String action, String details) {
        String utilisateur = utilisateurCourant();
        log.info("[{}] {} - {}", utilisateur, action, details);
        repo.save(new JournalAction(utilisateur, action, details));
    }

    public Page<JournalAction> lister(Pageable pageable) {
        return repo.findAll(pageable);
    }
}
