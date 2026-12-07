package ga.inptic.vaccination.service;

import ga.inptic.vaccination.entity.CentreSante;
import ga.inptic.vaccination.exception.RegleMetierException;
import ga.inptic.vaccination.exception.RessourceIntrouvableException;
import ga.inptic.vaccination.repository.CentreSanteRepository;
import ga.inptic.vaccination.repository.DoseRepository;
import ga.inptic.vaccination.repository.StockVaccinRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CentreService {

    private final CentreSanteRepository repo;
    private final StockVaccinRepository stockRepo;
    private final DoseRepository doseRepo;
    private final JournalService journal;

    public List<CentreSante> tous() {
        return repo.findAllByOrderByNomAsc();
    }

    public CentreSante trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Centre introuvable (n°" + id + ")"));
    }

    @Transactional
    public CentreSante enregistrer(CentreSante saisie) {
        boolean nouveau = saisie.getId() == null;
        CentreSante cible = nouveau ? saisie : trouver(saisie.getId());
        cible.setNom(saisie.getNom());
        cible.setVille(saisie.getVille());
        cible.setAdresse(saisie.getAdresse());
        CentreSante enregistre = repo.save(cible);
        journal.enregistrer(nouveau ? "CREATION_CENTRE" : "MODIFICATION_CENTRE", enregistre.getNom());
        return enregistre;
    }

    @Transactional
    public void supprimer(Long id) {
        CentreSante c = trouver(id);
        if (stockRepo.existsByCentreId(id) || doseRepo.existsByCentreId(id)) {
            throw new RegleMetierException("Impossible de supprimer ce centre : il possède du stock ou des doses enregistrées.");
        }
        repo.delete(c);
        journal.enregistrer("SUPPRESSION_CENTRE", c.getNom());
    }
}
