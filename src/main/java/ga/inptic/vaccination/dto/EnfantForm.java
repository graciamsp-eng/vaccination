package ga.inptic.vaccination.dto;

import ga.inptic.vaccination.entity.Sexe;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter @Setter
public class EnfantForm {
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    private String prenom;

    @NotNull(message = "La date de naissance est obligatoire")
    @PastOrPresent(message = "La date de naissance ne peut pas être dans le futur")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateNaissance;

    @NotNull(message = "Choisissez le sexe")
    private Sexe sexe;

    @NotNull(message = "Choisissez un parent")
    private Long parentId;
}
