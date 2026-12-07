package ga.inptic.vaccination.repository;

import ga.inptic.vaccination.entity.Parent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ParentRepository extends JpaRepository<Parent, Long> {

    @Query("select p from Parent p where lower(p.nom) like lower(concat('%', :q, '%')) "
            + "or lower(p.prenom) like lower(concat('%', :q, '%')) or p.telephone like concat('%', :q, '%')")
    Page<Parent> rechercher(@Param("q") String q, Pageable pageable);

    List<Parent> findAllByOrderByNomAsc();
}
