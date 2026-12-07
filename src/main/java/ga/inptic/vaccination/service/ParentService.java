package ga.inptic.vaccination.service;

import ga.inptic.vaccination.entity.Parent;
import ga.inptic.vaccination.exception.RegleMetierException;
import ga.inptic.vaccination.exception.RessourceIntrouvableException;
import ga.inptic.vaccination.repository.EnfantRepository;
import ga.inptic.vaccination.repository.ParentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParentService {

    private final ParentRepository repo;
    private final EnfantRepository enfantRepo;
    private final JournalService journal;

    public Page<Parent> lister(String q, Pageable pageable) {
        return repo.rechercher(q, pageable);
    }

    public List<Parent> tous() {
        return repo.findAllByOrderByNomAsc();
    }

    public Parent trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Parent introuvable (n°" + id + ")"));
    }

    @Transactional
    public Parent enregistrer(Parent saisie) {
        boolean nouveau = saisie.getId() == null;
        Parent cible = nouveau ? saisie : trouver(saisie.getId());
        if (!nouveau) {
            cible.setNom(saisie.getNom());
            cible.setPrenom(saisie.getPrenom());
            cible.setTelephone(saisie.getTelephone());
            cible.setEmail(saisie.getEmail());
            cible.setAdresse(saisie.getAdresse());
        }
        Parent enregistre = repo.save(cible);
        journal.enregistrer(nouveau ? "CREATION_PARENT" : "MODIFICATION_PARENT", enregistre.getNomComplet());
        return enregistre;
    }

    @Transactional
    public void supprimer(Long id) {
        Parent p = trouver(id);
        if (enfantRepo.existsByParentId(id)) {
            throw new RegleMetierException("Impossible de supprimer ce parent : des enfants lui sont rattachés.");
        }
        repo.delete(p);
        journal.enregistrer("SUPPRESSION_PARENT", p.getNomComplet());
    }
}
