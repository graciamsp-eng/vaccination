package ga.inptic.vaccination.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "enfant")
@Getter @Setter @NoArgsConstructor
public class Enfant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(nullable = false)
    private LocalDate dateNaissance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Sexe sexe;

    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_id")
    private Parent parent;

    @OneToMany(mappedBy = "enfant", cascade = CascadeType.REMOVE)
    private List<Dose> doses = new ArrayList<>();

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
