package ga.inptic.vaccination.service;

import ga.inptic.vaccination.dto.CouvertureLigne;
import ga.inptic.vaccination.dto.Indicateurs;
import ga.inptic.vaccination.entity.CalendrierVaccinal;
import ga.inptic.vaccination.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatistiqueService {

    private final EnfantRepository enfantRepo;
    private final ParentRepository parentRepo;
    private final DoseRepository doseRepo;
    private final StockVaccinRepository stockRepo;
    private final CalendrierVaccinalRepository calendrierRepo;
    private final RetardService retardService;

    /** Indicateurs du tableau de bord (exigence S7). */
    public Indicateurs indicateurs() {
        long enfantsEnRetard = retardService.lister().stream().map(r -> r.getEnfant().getId()).distinct().count();
        return new Indicateurs(enfantRepo.count(), parentRepo.count(), doseRepo.count(),
                enfantsEnRetard, stockRepo.alertes().size());
    }

    /** Couverture vaccinale (F7) : parmi les enfants assez âgés pour une dose, quelle part l'a reçue ? */
    public List<CouvertureLigne> couverture() {
        LocalDate aujourdhui = LocalDate.now();
        List<CouvertureLigne> lignes = new ArrayList<>();
        for (CalendrierVaccinal c : calendrierRepo.findAllByOrderByVaccinNomAscNumeroDoseAsc()) {
            LocalDate limite = aujourdhui.minusDays(c.getAgeRecommandeJours());
            long eligibles = enfantRepo.countByDateNaissanceLessThan(limite);
            long vaccines = doseRepo.compterVaccines(c.getVaccin().getId(), c.getNumeroDose(), limite);
            long taux = eligibles == 0 ? 0 : Math.min(100, vaccines * 100 / eligibles);
            lignes.add(new CouvertureLigne(c.getLibelle(), eligibles, vaccines, taux));
        }
        return lignes;
    }
}
