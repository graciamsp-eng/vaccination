package ga.inptic.vaccination.service;

import ga.inptic.vaccination.dto.CarnetLigne;
import ga.inptic.vaccination.dto.Retard;
import ga.inptic.vaccination.entity.CalendrierVaccinal;
import ga.inptic.vaccination.entity.Enfant;
import ga.inptic.vaccination.entity.StatutVaccinal;
import ga.inptic.vaccination.repository.CalendrierVaccinalRepository;
import ga.inptic.vaccination.repository.EnfantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RetardService {

    private final EnfantRepository enfantRepo;
    private final CalendrierVaccinalRepository calendrierRepo;
    private final CarnetService carnetService;

    /** Liste de tous les enfants ayant au moins une dose en retard (F5), les plus en retard d'abord. */
    public List<Retard> lister() {
        List<CalendrierVaccinal> calendrier = calendrierRepo.findAllByOrderByAgeRecommandeJoursAscVaccinNomAsc();
        List<Retard> resultat = new ArrayList<>();
        for (Enfant e : enfantRepo.findAll(Sort.by("nom", "prenom"))) {
            for (CarnetLigne l : carnetService.construire(e, calendrier).getLignes()) {
                if (l.getStatut() == StatutVaccinal.EN_RETARD) {
                    resultat.add(new Retard(e, l.getCalendrier(), l.getJoursRetard()));
                }
            }
        }
        resultat.sort(Comparator.comparingLong(Retard::getJoursRetard).reversed());
        return resultat;
    }
}
