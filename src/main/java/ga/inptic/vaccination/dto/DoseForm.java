package ga.inptic.vaccination.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter @Setter
public class DoseForm {
    @NotNull(message = "Choisissez un enfant")
    private Long enfantId;

    @NotNull(message = "Choisissez le vaccin et la dose")
    private Long calendrierId;

    @NotNull(message = "Choisissez le centre de santé")
    private Long centreId;

    @NotNull(message = "La date d'administration est obligatoire")
    @PastOrPresent(message = "La date ne peut pas être dans le futur")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateAdministration;

    @NotBlank(message = "Le numéro de lot est obligatoire")
    @Size(max = 50, message = "50 caractères maximum")
    private String numeroLot;
}
