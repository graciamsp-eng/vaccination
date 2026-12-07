package ga.inptic.vaccination.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class Indicateurs {
    private long nbEnfants;
    private long nbParents;
    private long nbDoses;
    private long nbEnfantsEnRetard;
    private long nbAlertesStock;
}
