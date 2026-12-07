package ga.inptic.vaccination.config;

import ga.inptic.vaccination.entity.Parent;
import ga.inptic.vaccination.entity.Role;
import ga.inptic.vaccination.entity.Utilisateur;
import ga.inptic.vaccination.repository.ParentRepository;
import ga.inptic.vaccination.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Crée les comptes de test au démarrage s'ils n'existent pas (mots de passe chiffrés avec BCrypt).
 * Comptes : agent/agent123, responsable/resp123, parent/parent123.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DonneesInitiales implements ApplicationRunner {

    private final UtilisateurRepository utilisateurRepo;
    private final ParentRepository parentRepo;
    private final PasswordEncoder encoder;

    @Override
    public void run(ApplicationArguments args) {
        Parent premierParent = parentRepo.findAll(PageRequest.of(0, 1, Sort.by("id")))
                .stream().findFirst().orElse(null);
        creerSiAbsent("agent", "agent123", "Agent de santé (démo)", Role.AGENT_SANTE, null);
        creerSiAbsent("responsable", "resp123", "Responsable de centre (démo)", Role.RESPONSABLE_CENTRE, null);
        creerSiAbsent("parent", "parent123", "Parent (démo)", Role.PARENT, premierParent);
    }

    private void creerSiAbsent(String username, String motDePasse, String nom, Role role, Parent parent) {
        Optional<Utilisateur> existant = utilisateurRepo.findByUsername(username);
        if (existant.isEmpty()) {
            Utilisateur u = new Utilisateur();
            u.setUsername(username);
            u.setPassword(encoder.encode(motDePasse));
            u.setNomComplet(nom);
            u.setRole(role);
            u.setParent(parent);
            utilisateurRepo.save(u);
            log.info("Compte de test créé : {}", username);
        } else if (role == Role.PARENT && existant.get().getParent() == null && parent != null) {
            existant.get().setParent(parent);
            utilisateurRepo.save(existant.get());
        }
    }
}
