package ga.inptic.vaccination.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StatutVaccinal {
    FAIT("Fait", "success"),
    EN_RETARD("En retard", "danger"),
    A_VENIR("À venir", "secondary");

    private final String libelle;
    private final String couleur;
}
