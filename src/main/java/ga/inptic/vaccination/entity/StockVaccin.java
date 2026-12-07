package ga.inptic.vaccination.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "stock_vaccin")
@Getter @Setter @NoArgsConstructor
public class StockVaccin {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "centre_id")
    private CentreSante centre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vaccin_id")
    private Vaccin vaccin;

    @Column(nullable = false)
    private int quantite;

    @Column(nullable = false)
    private int seuilAlerte;

    public boolean isEnAlerte() {
        return quantite <= seuilAlerte;
    }
}
