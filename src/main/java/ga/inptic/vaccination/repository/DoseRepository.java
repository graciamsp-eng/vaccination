package ga.inptic.vaccination.repository;

import ga.inptic.vaccination.entity.Dose;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DoseRepository extends JpaRepository<Dose, Long> {

    Optional<Dose> findByEnfantIdAndVaccinIdAndNumeroDose(Long enfantId, Long vaccinId, int numeroDose);

    List<Dose> findByEnfantIdOrderByDateAdministrationAsc(Long enfantId);

    @Query("select d from Dose d where lower(d.enfant.nom) like lower(concat('%', :q, '%')) "
            + "or lower(d.enfant.prenom) like lower(concat('%', :q, '%')) "
            + "or lower(d.vaccin.nom) like lower(concat('%', :q, '%'))")
    Page<Dose> rechercher(@Param("q") String q, Pageable pageable);

    /** Nombre de doses données à des enfants nés strictement avant la date limite (pour la couverture). */
    @Query("select count(d) from Dose d where d.vaccin.id = :vaccinId and d.numeroDose = :numero "
            + "and d.enfant.dateNaissance < :limite")
    long compterVaccines(@Param("vaccinId") Long vaccinId, @Param("numero") int numero, @Param("limite") LocalDate limite);

    boolean existsByVaccinIdAndNumeroDose(Long vaccinId, int numeroDose);

    boolean existsByCentreId(Long centreId);
}
