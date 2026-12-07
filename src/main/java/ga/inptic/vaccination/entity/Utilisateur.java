package ga.inptic.vaccination.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "utilisateur")
@Getter @Setter @NoArgsConstructor
public class Utilisateur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** Mot de passe chiffré avec BCrypt */
    @Column(nullable = false, length = 100)
    private String password;

    @Column(length = 120)
    private String nomComplet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    /** Renseigné uniquement pour les comptes PARENT */
    @ManyToOne
    @JoinColumn(name = "parent_id")
    private Parent parent;
}
