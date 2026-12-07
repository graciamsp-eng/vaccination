package ga.inptic.vaccination.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class CouvertureLigne {
    private String libelle;
    private long eligibles;
    private long vaccines;
    private long taux;   // en pourcentage, 0 à 100
}
