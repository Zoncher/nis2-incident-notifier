package it.universita.pw.nis2.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import it.universita.pw.nis2.domain.Incident;
public interface IncidentRepository extends JpaRepository<Incident, Long> {
}
