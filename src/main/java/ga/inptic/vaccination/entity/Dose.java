package ga.inptic.vaccination.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "dose")
@Getter @Setter @NoArgsConstructor
public class Dose {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "enfant_id")
    private Enfant enfant;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vaccin_id")
    private Vaccin vaccin;

    @Column(nullable = false)
    private int numeroDose;

    @Column(nullable = false)
    private LocalDate dateAdministration;

    @Column(nullable = false, length = 50)
    private String numeroLot;

    @ManyToOne(optional = false)
    @JoinColumn(name = "centre_id")
    private CentreSante centre;

    /** Nom de l'utilisateur qui a enregistré la dose */
    @Column(length = 80)
    private String agent;
}
