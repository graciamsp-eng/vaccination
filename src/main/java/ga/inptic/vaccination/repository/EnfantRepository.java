package ga.inptic.vaccination.repository;

import ga.inptic.vaccination.entity.Enfant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface EnfantRepository extends JpaRepository<Enfant, Long> {

    @Query("select e from Enfant e where lower(e.nom) like lower(concat('%', :q, '%')) "
            + "or lower(e.prenom) like lower(concat('%', :q, '%'))")
    Page<Enfant> rechercher(@Param("q") String q, Pageable pageable);

    List<Enfant> findByParentIdOrderByDateNaissanceDesc(Long parentId);

    boolean existsByParentId(Long parentId);

    /** Nombre d'enfants nés strictement avant la date donnée */
    long countByDateNaissanceLessThan(LocalDate date);
}
