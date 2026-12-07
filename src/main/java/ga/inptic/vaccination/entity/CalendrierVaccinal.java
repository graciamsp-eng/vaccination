package ga.inptic.vaccination.entity;

import ga.inptic.vaccination.util.FormatAge;
import jakarta.persistence.*;
import lombok.*;

/** Une ligne du calendrier : quelle dose de quel vaccin, à quel âge, avec quel intervalle. */
@Entity
@Table(name = "calendrier_vaccinal")
@Getter @Setter @NoArgsConstructor
public class CalendrierVaccinal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vaccin_id")
    private Vaccin vaccin;

    @Column(nullable = false)
    private int numeroDose;

    /** Âge minimum (en jours) pour pouvoir administrer la dose - règle R1 */
    @Column(nullable = false)
    private int ageMinimumJours;

    /** Âge recommandé (en jours) : au-delà, la dose est en retard */
    @Column(nullable = false)
    private int ageRecommandeJours;

    /** Intervalle minimal (en jours) avec la dose précédente - règle R2 */
    @Column(nullable = false)
    private int intervalleMinJours;

    public String getLibelle() {
        return vaccin.getNom() + " - dose " + numeroDose;
    }

    public String getAgeRecommandeLibelle() {
        return FormatAge.jours(ageRecommandeJours);
    }

    public String getAgeMinimumLibelle() {
        return FormatAge.jours(ageMinimumJours);
    }
}
