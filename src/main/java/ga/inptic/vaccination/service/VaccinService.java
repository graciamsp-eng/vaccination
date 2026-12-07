package ga.inptic.vaccination.service;

import ga.inptic.vaccination.entity.Vaccin;
import ga.inptic.vaccination.exception.RegleMetierException;
import ga.inptic.vaccination.exception.RessourceIntrouvableException;
import ga.inptic.vaccination.repository.CalendrierVaccinalRepository;
import ga.inptic.vaccination.repository.StockVaccinRepository;
import ga.inptic.vaccination.repository.VaccinRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VaccinService {

    private final VaccinRepository repo;
    private final CalendrierVaccinalRepository calendrierRepo;
    private final StockVaccinRepository stockRepo;
    private final JournalService journal;

    public List<Vaccin> tous() {
        return repo.findAllByOrderByNomAsc();
    }

    public Vaccin trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Vaccin introuvable (n°" + id + ")"));
    }

    @Transactional
    public Vaccin enregistrer(Vaccin saisie) {
        boolean nouveau = saisie.getId() == null;
        repo.findByNomIgnoreCase(saisie.getNom().trim()).ifPresent(existant -> {
            if (nouveau || !existant.getId().equals(saisie.getId())) {
                throw new RegleMetierException("Un vaccin portant ce nom existe déjà.");
            }
        });
        Vaccin cible = nouveau ? saisie : trouver(saisie.getId());
        cible.setNom(saisie.getNom().trim());
        cible.setDescription(saisie.getDescription());
        Vaccin enregistre = repo.save(cible);
        journal.enregistrer(nouveau ? "CREATION_VACCIN" : "MODIFICATION_VACCIN", enregistre.getNom());
        return enregistre;
    }

    @Transactional
    public void supprimer(Long id) {
        Vaccin v = trouver(id);
        if (calendrierRepo.existsByVaccinId(id) || stockRepo.existsByVaccinId(id)) {
            throw new RegleMetierException("Impossible de supprimer ce vaccin : il est utilisé dans le calendrier ou le stock.");
        }
        repo.delete(v);
        journal.enregistrer("SUPPRESSION_VACCIN", v.getNom());
    }
}
