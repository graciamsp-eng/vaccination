package ga.inptic.vaccination.dto;

import ga.inptic.vaccination.entity.CalendrierVaccinal;
import ga.inptic.vaccination.entity.Enfant;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class Retard {
    private Enfant enfant;
    private CalendrierVaccinal calendrier;
    private long joursRetard;
}
