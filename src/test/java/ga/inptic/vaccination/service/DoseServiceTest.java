package ga.inptic.vaccination.service;

import ga.inptic.vaccination.dto.DoseForm;
import ga.inptic.vaccination.entity.*;
import ga.inptic.vaccination.exception.RegleMetierException;
import ga.inptic.vaccination.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests unitaires de la couche service : règles R1 (âge), R2 (intervalle) et R3 (stock). */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DoseServiceTest {

    @Mock DoseRepository doseRepo;
    @Mock EnfantRepository enfantRepo;
    @Mock CalendrierVaccinalRepository calendrierRepo;
    @Mock CentreSanteRepository centreRepo;
    @Mock StockVaccinRepository stockRepo;
    @Mock JournalService journal;
    @InjectMocks DoseService service;

    private Vaccin vaccin;
    private StockVaccin stock;

    @BeforeEach
    void preparer() {
        Enfant enfant = new Enfant();
        enfant.setId(1L);
        enfant.setNom("Mba");
        enfant.setPrenom("Léa");
        enfant.setDateNaissance(LocalDate.of(2026, 1, 1));

        vaccin = new Vaccin();
        vaccin.setId(1L);
        vaccin.setNom("Pentavalent");

        CentreSante centre = new CentreSante();
        centre.setId(1L);
        centre.setNom("Centre test");

        stock = new StockVaccin();
        stock.setCentre(centre);
        stock.setVaccin(vaccin);
        stock.setQuantite(5);

        when(enfantRepo.findById(1L)).thenReturn(Optional.of(enfant));
        when(centreRepo.findById(1L)).thenReturn(Optional.of(centre));
        when(stockRepo.findByCentreIdAndVaccinId(1L, 1L)).thenReturn(Optional.of(stock));
    }

    private CalendrierVaccinal calendrier(int dose, int ageMin, int intervalle) {
        CalendrierVaccinal c = new CalendrierVaccinal();
        c.setId(10L);
        c.setVaccin(vaccin);
        c.setNumeroDose(dose);
        c.setAgeMinimumJours(ageMin);
        c.setAgeRecommandeJours(ageMin);
        c.setIntervalleMinJours(intervalle);
        when(calendrierRepo.findById(10L)).thenReturn(Optional.of(c));
        return c;
    }

    private DoseForm formulaire(LocalDate date) {
        DoseForm f = new DoseForm();
        f.setEnfantId(1L);
        f.setCalendrierId(10L);
        f.setCentreId(1L);
        f.setDateAdministration(date);
        f.setNumeroLot("LOT-001");
        return f;
    }

    @Test
    void enregistrerUneDoseValideDecrementeLeStock() {
        calendrier(1, 42, 0);
        service.enregistrer(formulaire(LocalDate.of(2026, 3, 1)));   // enfant de 59 jours
        assertEquals(4, stock.getQuantite());
        verify(doseRepo).save(any(Dose.class));
    }

    @Test
    void refuseSiEnfantTropJeune_R1() {
        calendrier(1, 42, 0);
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> service.enregistrer(formulaire(LocalDate.of(2026, 1, 10))));   // 9 jours
        assertTrue(e.getMessage().contains("trop jeune"));
        verify(doseRepo, never()).save(any(Dose.class));
        assertEquals(5, stock.getQuantite());
    }

    @Test
    void refuseSiIntervalleNonRespecte_R2() {
        calendrier(2, 70, 28);
        Dose precedente = new Dose();
        precedente.setDateAdministration(LocalDate.of(2026, 3, 20));
        when(doseRepo.findByEnfantIdAndVaccinIdAndNumeroDose(1L, 1L, 1)).thenReturn(Optional.of(precedente));

        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> service.enregistrer(formulaire(LocalDate.of(2026, 4, 1))));   // 12 jours après la dose 1
        assertTrue(e.getMessage().contains("intervalle minimal"));
        verify(doseRepo, never()).save(any(Dose.class));
    }

    @Test
    void refuseSiDosePrecedenteManquante() {
        calendrier(2, 70, 28);
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> service.enregistrer(formulaire(LocalDate.of(2026, 4, 1))));
        assertTrue(e.getMessage().contains("doit être administrée avant"));
    }

    @Test
    void refuseSiStockInsuffisant_R3() {
        calendrier(1, 42, 0);
        stock.setQuantite(0);
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> service.enregistrer(formulaire(LocalDate.of(2026, 3, 1))));
        assertTrue(e.getMessage().contains("Stock insuffisant"));
        verify(doseRepo, never()).save(any(Dose.class));
    }

    @Test
    void refuseUneDoseDejaEnregistree() {
        calendrier(1, 42, 0);
        when(doseRepo.findByEnfantIdAndVaccinIdAndNumeroDose(1L, 1L, 1)).thenReturn(Optional.of(new Dose()));
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> service.enregistrer(formulaire(LocalDate.of(2026, 3, 1))));
        assertTrue(e.getMessage().contains("déjà été enregistrée"));
        assertEquals(5, stock.getQuantite());
    }

    @Test
    void refuseUneDateAvantLaNaissance() {
        calendrier(1, 0, 0);
        assertThrows(RegleMetierException.class, () -> service.enregistrer(formulaire(LocalDate.of(2025, 12, 31))));
    }
}
