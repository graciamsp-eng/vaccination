package ga.inptic.vaccination.service;

import ga.inptic.vaccination.dto.EnfantForm;
import ga.inptic.vaccination.entity.Enfant;
import ga.inptic.vaccination.entity.Parent;
import ga.inptic.vaccination.exception.RessourceIntrouvableException;
import ga.inptic.vaccination.repository.EnfantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnfantService {

    private final EnfantRepository repo;
    private final ParentService parentService;
    private final JournalService journal;

    public Page<Enfant> lister(String q, Pageable pageable) {
        return repo.rechercher(q, pageable);
    }

    public List<Enfant> tous() {
        return repo.findAll(Sort.by("nom", "prenom"));
    }

    public Enfant trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Enfant introuvable (n°" + id + ")"));
    }

    public EnfantForm versFormulaire(Enfant e) {
        EnfantForm f = new EnfantForm();
        f.setId(e.getId());
        f.setNom(e.getNom());
        f.setPrenom(e.getPrenom());
        f.setDateNaissance(e.getDateNaissance());
        f.setSexe(e.getSexe());
        f.setParentId(e.getParent().getId());
        return f;
    }

    @Transactional
    public Enfant enregistrer(EnfantForm f) {
        Parent parent = parentService.trouver(f.getParentId());
        boolean nouveau = f.getId() == null;
        Enfant e = nouveau ? new Enfant() : trouver(f.getId());
        e.setNom(f.getNom());
        e.setPrenom(f.getPrenom());
        e.setDateNaissance(f.getDateNaissance());
        e.setSexe(f.getSexe());
        e.setParent(parent);
        Enfant enregistre = repo.save(e);
        journal.enregistrer(nouveau ? "CREATION_ENFANT" : "MODIFICATION_ENFANT", enregistre.getNomComplet());
        return enregistre;
    }

    @Transactional
    public void supprimer(Long id) {
        Enfant e = trouver(id);
        repo.delete(e);   // les doses de l'enfant sont supprimées avec lui (cascade)
        journal.enregistrer("SUPPRESSION_ENFANT", e.getNomComplet());
    }
}
