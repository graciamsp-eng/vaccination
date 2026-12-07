package ga.inptic.vaccination.repository;

import ga.inptic.vaccination.entity.Vaccin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VaccinRepository extends JpaRepository<Vaccin, Long> {
    List<Vaccin> findAllByOrderByNomAsc();

    Optional<Vaccin> findByNomIgnoreCase(String nom);
}
