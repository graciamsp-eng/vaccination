package ga.inptic.vaccination.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Sexe {
    M("Masculin"), F("Féminin");
    private final String libelle;
}
