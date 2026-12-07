package ga.inptic.vaccination.dto;

import ga.inptic.vaccination.entity.Enfant;
import ga.inptic.vaccination.entity.StatutVaccinal;
import ga.inptic.vaccination.util.FormatAge;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter @AllArgsConstructor
public class Carnet {
    private Enfant enfant;
    private List<CarnetLigne> lignes;
    private long ageJours;

    public String getAgeLibelle() {
        return FormatAge.jours(ageJours);
    }

    public long getNbRetards() {
        return lignes.stream().filter(l -> l.getStatut() == StatutVaccinal.EN_RETARD).count();
    }

    public long getNbFaites() {
        return lignes.stream().filter(l -> l.getStatut() == StatutVaccinal.FAIT).count();
    }
}
