package ga.inptic.vaccination.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Journalisation : qui, quoi, quand (exigence S8) */
@Entity
@Table(name = "journal_action")
@Getter @Setter @NoArgsConstructor
public class JournalAction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    @Column(nullable = false, length = 80)
    private String utilisateur;

    @Column(nullable = false, length = 60)
    private String action;

    @Column(length = 500)
    private String details;

    public JournalAction(String utilisateur, String action, String details) {
        this.dateHeure = LocalDateTime.now();
        this.utilisateur = utilisateur;
        this.action = action;
        this.details = details != null && details.length() > 500 ? details.substring(0, 500) : details;
    }
}
