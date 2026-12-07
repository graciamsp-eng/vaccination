package ga.inptic.vaccination.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "vaccin")
@Getter @Setter @NoArgsConstructor
public class Vaccin {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom du vaccin est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    @Column(nullable = false, length = 80)
    private String nom;

    @Size(max = 255, message = "255 caractères maximum")
    private String description;
}
