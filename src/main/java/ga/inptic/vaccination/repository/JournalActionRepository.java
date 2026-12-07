package ga.inptic.vaccination.repository;

import ga.inptic.vaccination.entity.JournalAction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalActionRepository extends JpaRepository<JournalAction, Long> {
}
