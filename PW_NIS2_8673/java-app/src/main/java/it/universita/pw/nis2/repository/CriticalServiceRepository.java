package it.universita.pw.nis2.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import it.universita.pw.nis2.domain.CriticalService;
public interface CriticalServiceRepository extends JpaRepository<CriticalService, Long> {
}
