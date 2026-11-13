package it.universita.pw.nis2.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import it.universita.pw.nis2.domain.Reclassification;
public interface ReclassificationRepository extends JpaRepository<Reclassification, Long> {
    java.util.List<Reclassification> findByIncidentIdOrderByChangedAtAsc(Long incidentId);
}
