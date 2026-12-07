package ga.inptic.vaccination.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class StockForm {
    private Long id;

    @NotNull(message = "Choisissez un centre")
    private Long centreId;

    @NotNull(message = "Choisissez un vaccin")
    private Long vaccinId;

    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 0, message = "La quantité ne peut pas être négative")
    private Integer quantite;

    @NotNull(message = "Le seuil d'alerte est obligatoire")
    @Min(value = 0, message = "Le seuil ne peut pas être négatif")
    private Integer seuilAlerte;
}
