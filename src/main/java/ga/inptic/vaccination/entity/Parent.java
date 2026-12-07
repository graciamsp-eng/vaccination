package ga.inptic.vaccination.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "parent")
@Getter @Setter @NoArgsConstructor
public class Parent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    @Column(nullable = false, length = 80)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 80, message = "80 caractères maximum")
    @Column(nullable = false, length = 80)
    private String prenom;

    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "^[0-9+ ]{8,15}$", message = "Téléphone invalide (8 à 15 chiffres)")
    @Column(nullable = false, length = 20)
    private String telephone;

    @Email(message = "Adresse e-mail invalide")
    @Size(max = 120, message = "120 caractères maximum")
    @Column(length = 120)
    private String email;

    @Size(max = 200, message = "200 caractères maximum")
    @Column(length = 200)
    private String adresse;

    @OneToMany(mappedBy = "parent")
    private List<Enfant> enfants = new ArrayList<>();

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
