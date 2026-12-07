package ga.inptic.vaccination.repository;

import ga.inptic.vaccination.entity.CalendrierVaccinal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CalendrierVaccinalRepository extends JpaRepository<CalendrierVaccinal, Long> {
    List<CalendrierVaccinal> findAllByOrderByVaccinNomAscNumeroDoseAsc();

    List<CalendrierVaccinal> findAllByOrderByAgeRecommandeJoursAscVaccinNomAsc();

    Optional<CalendrierVaccinal> findByVaccinIdAndNumeroDose(Long vaccinId, int numeroDose);

    boolean existsByVaccinId(Long vaccinId);
}
