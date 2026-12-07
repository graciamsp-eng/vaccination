package ga.inptic.vaccination.service;

import ga.inptic.vaccination.dto.StockForm;
import ga.inptic.vaccination.entity.CentreSante;
import ga.inptic.vaccination.entity.StockVaccin;
import ga.inptic.vaccination.entity.Vaccin;
import ga.inptic.vaccination.exception.RessourceIntrouvableException;
import ga.inptic.vaccination.repository.StockVaccinRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockVaccinRepository repo;
    private final CentreService centreService;
    private final VaccinService vaccinService;
    private final JournalService journal;

    public List<StockVaccin> lister() {
        return repo.findAllByOrderByCentreNomAscVaccinNomAsc();
    }

    public List<StockVaccin> alertes() {
        return repo.alertes();
    }

    public StockVaccin trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Stock introuvable (n°" + id + ")"));
    }

    public StockForm versFormulaire(StockVaccin s) {
        StockForm f = new StockForm();
        f.setId(s.getId());
        f.setCentreId(s.getCentre().getId());
        f.setVaccinId(s.getVaccin().getId());
        f.setQuantite(s.getQuantite());
        f.setSeuilAlerte(s.getSeuilAlerte());
        return f;
    }

    /**
     * Création : approvisionnement (la quantité saisie s'ajoute au stock existant).
     * Modification : correction d'inventaire (la quantité saisie remplace l'ancienne).
     */
    @Transactional
    public StockVaccin enregistrer(StockForm f) {
        StockVaccin s;
        String action;
        if (f.getId() != null) {
            s = trouver(f.getId());
            s.setQuantite(f.getQuantite());
            action = "CORRECTION_STOCK";
        } else {
            CentreSante centre = centreService.trouver(f.getCentreId());
            Vaccin vaccin = vaccinService.trouver(f.getVaccinId());
            s = repo.findByCentreIdAndVaccinId(centre.getId(), vaccin.getId()).orElseGet(() -> {
                StockVaccin neuf = new StockVaccin();
                neuf.setCentre(centre);
                neuf.setVaccin(vaccin);
                neuf.setQuantite(0);
                return neuf;
            });
            s.setQuantite(s.getQuantite() + f.getQuantite());
            action = "APPROVISIONNEMENT";
        }
        s.setSeuilAlerte(f.getSeuilAlerte());
        StockVaccin enregistre = repo.save(s);
        journal.enregistrer(action, enregistre.getVaccin().getNom() + " @ " + enregistre.getCentre().getNom()
                + " -> " + enregistre.getQuantite() + " doses");
        return enregistre;
    }

    @Transactional
    public void supprimer(Long id) {
        StockVaccin s = trouver(id);
        repo.delete(s);
        journal.enregistrer("SUPPRESSION_STOCK", s.getVaccin().getNom() + " @ " + s.getCentre().getNom());
    }
}
