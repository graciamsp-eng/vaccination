package ga.inptic.vaccination.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "centre_sante")
@Getter @Setter @NoArgsConstructor
public class CentreSante {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom du centre est obligatoire")
    @Size(max = 120, message = "120 caractères maximum")
    @Column(nullable = false, length = 120)
    private String nom;

    @NotBlank(message = "La ville est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    @Column(nullable = false, length = 80)
    private String ville;

    @Size(max = 200, message = "200 caractères maximum")
    private String adresse;
}
