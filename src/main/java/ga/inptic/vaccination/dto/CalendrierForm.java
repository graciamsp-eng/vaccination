package ga.inptic.vaccination.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CalendrierForm {
    private Long id;

    @NotNull(message = "Choisissez un vaccin")
    private Long vaccinId;

    @NotNull(message = "Le numéro de dose est obligatoire")
    @Min(value = 1, message = "Le numéro de dose doit être au moins 1")
    private Integer numeroDose;

    @NotNull(message = "L'âge minimum est obligatoire")
    @Min(value = 0, message = "Valeur positive ou nulle attendue")
    private Integer ageMinimumJours;

    @NotNull(message = "L'âge recommandé est obligatoire")
    @Min(value = 0, message = "Valeur positive ou nulle attendue")
    private Integer ageRecommandeJours;

    @NotNull(message = "L'intervalle est obligatoire (0 pour la première dose)")
    @Min(value = 0, message = "Valeur positive ou nulle attendue")
    private Integer intervalleMinJours;
}
