package ga.inptic.vaccination.dto;

import ga.inptic.vaccination.entity.CalendrierVaccinal;
import ga.inptic.vaccination.entity.Dose;
import ga.inptic.vaccination.entity.StatutVaccinal;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Une ligne du carnet : une dose du calendrier, faite ou non. */
@Getter @AllArgsConstructor
public class CarnetLigne {
    private CalendrierVaccinal calendrier;
    private Dose dose;               // null si la dose n'a pas encore été administrée
    private StatutVaccinal statut;
    private long joursRetard;
}
