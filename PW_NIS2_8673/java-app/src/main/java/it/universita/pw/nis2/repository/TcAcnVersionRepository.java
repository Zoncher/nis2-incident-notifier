package it.universita.pw.nis2.repository;
import it.universita.pw.nis2.domain.TcAcnVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface TcAcnVersionRepository extends JpaRepository<TcAcnVersion,Long> {
  Optional<TcAcnVersion> findByVersionLabel(String label);
  Optional<TcAcnVersion> findFirstByOrderByIdDesc();
}
