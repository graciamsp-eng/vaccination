package ga.inptic.vaccination.service;

import ga.inptic.vaccination.dto.Carnet;
import ga.inptic.vaccination.dto.CarnetLigne;
import ga.inptic.vaccination.entity.CalendrierVaccinal;
import ga.inptic.vaccination.entity.Dose;
import ga.inptic.vaccination.entity.Enfant;
import ga.inptic.vaccination.entity.StatutVaccinal;
import ga.inptic.vaccination.exception.RessourceIntrouvableException;
import ga.inptic.vaccination.repository.CalendrierVaccinalRepository;
import ga.inptic.vaccination.repository.DoseRepository;
import ga.inptic.vaccination.repository.EnfantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Construit le carnet : pour chaque dose du calendrier, dit si elle est faite, en retard ou à venir. */
@Service
@RequiredArgsConstructor
public class CarnetService {

    private final EnfantRepository enfantRepo;
    private final DoseRepository doseRepo;
    private final CalendrierVaccinalRepository calendrierRepo;

    public Carnet construire(Long enfantId) {
        Enfant e = enfantRepo.findById(enfantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Enfant introuvable (n°" + enfantId + ")"));
        return construire(e, calendrierRepo.findAllByOrderByAgeRecommandeJoursAscVaccinNomAsc());
    }

    public Carnet construire(Enfant enfant, List<CalendrierVaccinal> calendrier) {
        long age = ChronoUnit.DAYS.between(enfant.getDateNaissance(), LocalDate.now());
        List<Dose> doses = doseRepo.findByEnfantIdOrderByDateAdministrationAsc(enfant.getId());
        List<CarnetLigne> lignes = new ArrayList<>();
        for (CalendrierVaccinal c : calendrier) {
            Dose dose = doses.stream()
                    .filter(d -> d.getVaccin().getId().equals(c.getVaccin().getId()) && d.getNumeroDose() == c.getNumeroDose())
                    .findFirst().orElse(null);
            StatutVaccinal statut;
            long retard = 0;
            if (dose != null) {
                statut = StatutVaccinal.FAIT;
            } else if (age > c.getAgeRecommandeJours()) {
                statut = StatutVaccinal.EN_RETARD;
                retard = age - c.getAgeRecommandeJours();
            } else {
                statut = StatutVaccinal.A_VENIR;
            }
            lignes.add(new CarnetLigne(c, dose, statut, retard));
        }
        return new Carnet(enfant, lignes, age);
    }
}
