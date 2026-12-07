package ga.inptic.vaccination.repository;

import ga.inptic.vaccination.entity.StockVaccin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StockVaccinRepository extends JpaRepository<StockVaccin, Long> {
    Optional<StockVaccin> findByCentreIdAndVaccinId(Long centreId, Long vaccinId);

    List<StockVaccin> findAllByOrderByCentreNomAscVaccinNomAsc();

    @Query("select s from StockVaccin s where s.quantite <= s.seuilAlerte order by s.quantite")
    List<StockVaccin> alertes();

    boolean existsByCentreId(Long centreId);

    boolean existsByVaccinId(Long vaccinId);
}
