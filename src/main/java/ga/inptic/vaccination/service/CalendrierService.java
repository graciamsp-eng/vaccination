package ga.inptic.vaccination.service;

import ga.inptic.vaccination.dto.CalendrierForm;
import ga.inptic.vaccination.entity.CalendrierVaccinal;
import ga.inptic.vaccination.exception.RegleMetierException;
import ga.inptic.vaccination.exception.RessourceIntrouvableException;
import ga.inptic.vaccination.repository.CalendrierVaccinalRepository;
import ga.inptic.vaccination.repository.DoseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CalendrierService {

    private final CalendrierVaccinalRepository repo;
    private final VaccinService vaccinService;
    private final DoseRepository doseRepo;
    private final JournalService journal;

    public List<CalendrierVaccinal> lister() {
        return repo.findAllByOrderByVaccinNomAscNumeroDoseAsc();
    }

    public CalendrierVaccinal trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Ligne de calendrier introuvable (n°" + id + ")"));
    }

    public CalendrierForm versFormulaire(CalendrierVaccinal c) {
        CalendrierForm f = new CalendrierForm();
        f.setId(c.getId());
        f.setVaccinId(c.getVaccin().getId());
        f.setNumeroDose(c.getNumeroDose());
        f.setAgeMinimumJours(c.getAgeMinimumJours());
        f.setAgeRecommandeJours(c.getAgeRecommandeJours());
        f.setIntervalleMinJours(c.getIntervalleMinJours());
        return f;
    }

    @Transactional
    public CalendrierVaccinal enregistrer(CalendrierForm f) {
        if (f.getAgeRecommandeJours() < f.getAgeMinimumJours()) {
            throw new RegleMetierException("L'âge recommandé ne peut pas être inférieur à l'âge minimum.");
        }
        boolean nouveau = f.getId() == null;
        repo.findByVaccinIdAndNumeroDose(f.getVaccinId(), f.getNumeroDose()).ifPresent(existant -> {
            if (nouveau || !existant.getId().equals(f.getId())) {
                throw new RegleMetierException("Cette dose existe déjà dans le calendrier pour ce vaccin.");
            }
        });
        CalendrierVaccinal c = nouveau ? new CalendrierVaccinal() : trouver(f.getId());
        c.setVaccin(vaccinService.trouver(f.getVaccinId()));
        c.setNumeroDose(f.getNumeroDose());
        c.setAgeMinimumJours(f.getAgeMinimumJours());
        c.setAgeRecommandeJours(f.getAgeRecommandeJours());
        c.setIntervalleMinJours(f.getIntervalleMinJours());
        CalendrierVaccinal enregistre = repo.save(c);
        journal.enregistrer(nouveau ? "CREATION_CALENDRIER" : "MODIFICATION_CALENDRIER", enregistre.getLibelle());
        return enregistre;
    }

    @Transactional
    public void supprimer(Long id) {
        CalendrierVaccinal c = trouver(id);
        if (doseRepo.existsByVaccinIdAndNumeroDose(c.getVaccin().getId(), c.getNumeroDose())) {
            throw new RegleMetierException("Impossible de supprimer : des doses ont déjà été administrées pour cette ligne.");
        }
        repo.delete(c);
        journal.enregistrer("SUPPRESSION_CALENDRIER", c.getLibelle());
    }
}
