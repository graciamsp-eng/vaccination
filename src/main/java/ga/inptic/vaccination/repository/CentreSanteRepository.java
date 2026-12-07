package ga.inptic.vaccination.repository;

import ga.inptic.vaccination.entity.CentreSante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CentreSanteRepository extends JpaRepository<CentreSante, Long> {
    List<CentreSante> findAllByOrderByNomAsc();
}
