package ga.inptic.vaccination.service;

import ga.inptic.vaccination.dto.DoseForm;
import ga.inptic.vaccination.entity.*;
import ga.inptic.vaccination.exception.RegleMetierException;
import ga.inptic.vaccination.exception.RessourceIntrouvableException;
import ga.inptic.vaccination.repository.*;
import ga.inptic.vaccination.util.FormatAge;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Enregistrement des doses : c'est ici que vivent les règles R1, R2 et R3. */
@Service
@RequiredArgsConstructor
public class DoseService {

    private final DoseRepository doseRepo;
    private final EnfantRepository enfantRepo;
    private final CalendrierVaccinalRepository calendrierRepo;
    private final CentreSanteRepository centreRepo;
    private final StockVaccinRepository stockRepo;
    private final JournalService journal;

    public Page<Dose> lister(String q, Pageable pageable) {
        return doseRepo.rechercher(q, pageable);
    }

    @Transactional
    public Dose enregistrer(DoseForm f) {
        Enfant enfant = enfantRepo.findById(f.getEnfantId())
                .orElseThrow(() -> new RessourceIntrouvableException("Enfant introuvable"));
        CalendrierVaccinal cal = calendrierRepo.findById(f.getCalendrierId())
                .orElseThrow(() -> new RessourceIntrouvableException("Ligne de calendrier introuvable"));
        CentreSante centre = centreRepo.findById(f.getCentreId())
                .orElseThrow(() -> new RessourceIntrouvableException("Centre de santé introuvable"));
        Vaccin vaccin = cal.getVaccin();
        LocalDate date = f.getDateAdministration();

        if (date.isBefore(enfant.getDateNaissance())) {
            throw new RegleMetierException("La date d'administration est antérieure à la naissance de l'enfant.");
        }
        if (doseRepo.findByEnfantIdAndVaccinIdAndNumeroDose(enfant.getId(), vaccin.getId(), cal.getNumeroDose()).isPresent()) {
            throw new RegleMetierException("Cette dose a déjà été enregistrée pour cet enfant.");
        }

        // R1 : l'âge minimum doit être atteint
        long ageJours = ChronoUnit.DAYS.between(enfant.getDateNaissance(), date);
        if (ageJours < cal.getAgeMinimumJours()) {
            throw new RegleMetierException("R1 : l'enfant est trop jeune pour cette dose (âge minimum : "
                    + FormatAge.jours(cal.getAgeMinimumJours()) + ", âge à la date saisie : " + FormatAge.jours(ageJours) + ").");
        }

        // R2 : la dose précédente doit exister et l'intervalle minimal doit être respecté
        if (cal.getNumeroDose() > 1) {
            int numeroPrecedent = cal.getNumeroDose() - 1;
            Dose precedente = doseRepo.findByEnfantIdAndVaccinIdAndNumeroDose(enfant.getId(), vaccin.getId(), numeroPrecedent)
                    .orElseThrow(() -> new RegleMetierException("La dose n°" + numeroPrecedent + " de " + vaccin.getNom()
                            + " doit être administrée avant celle-ci."));
            long ecart = ChronoUnit.DAYS.between(precedente.getDateAdministration(), date);
            if (ecart < cal.getIntervalleMinJours()) {
                throw new RegleMetierException("R2 : l'intervalle minimal de " + cal.getIntervalleMinJours()
                        + " jours avec la dose précédente n'est pas respecté (écart actuel : " + ecart + " jours).");
            }
        }

        // R3 : le stock du centre est décrémenté (dans la même transaction que l'enregistrement de la dose)
        StockVaccin stock = stockRepo.findByCentreIdAndVaccinId(centre.getId(), vaccin.getId())
                .orElseThrow(() -> new RegleMetierException("Stock insuffisant : aucun stock de " + vaccin.getNom()
                        + " dans ce centre."));
        if (stock.getQuantite() <= 0) {
            throw new RegleMetierException("Stock insuffisant : plus de dose de " + vaccin.getNom() + " dans ce centre.");
        }
        stock.setQuantite(stock.getQuantite() - 1);
        stockRepo.save(stock);

        Dose dose = new Dose();
        dose.setEnfant(enfant);
        dose.setVaccin(vaccin);
        dose.setNumeroDose(cal.getNumeroDose());
        dose.setDateAdministration(date);
        dose.setNumeroLot(f.getNumeroLot().trim());
        dose.setCentre(centre);
        dose.setAgent(journal.utilisateurCourant());
        Dose enregistree = doseRepo.save(dose);

        journal.enregistrer("ENREGISTREMENT_DOSE", enfant.getNomComplet() + " : " + cal.getLibelle()
                + " (lot " + dose.getNumeroLot() + ")");
        return enregistree;
    }

    /** Annulation d'une dose saisie par erreur : le stock est remis. */
    @Transactional
    public void annuler(Long id) {
        Dose d = doseRepo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Dose introuvable (n°" + id + ")"));
        if (doseRepo.findByEnfantIdAndVaccinIdAndNumeroDose(d.getEnfant().getId(), d.getVaccin().getId(), d.getNumeroDose() + 1).isPresent()) {
            throw new RegleMetierException("Impossible d'annuler : une dose suivante a déjà été enregistrée.");
        }
        stockRepo.findByCentreIdAndVaccinId(d.getCentre().getId(), d.getVaccin().getId()).ifPresent(s -> {
            s.setQuantite(s.getQuantite() + 1);
            stockRepo.save(s);
        });
        doseRepo.delete(d);
        journal.enregistrer("ANNULATION_DOSE", d.getEnfant().getNomComplet() + " : " + d.getVaccin().getNom()
                + " dose " + d.getNumeroDose());
    }
}
