package it.universita.pw.nis2.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import it.universita.pw.nis2.domain.DocumentVersion;
public interface DocumentVersionRepository extends JpaRepository<DocumentVersion, Long> {
    java.util.List<DocumentVersion> findByIncidentIdOrderByCreatedAtAsc(Long incidentId);
    java.util.List<DocumentVersion> findByIncidentIdAndPhaseOrderByVersionNoAsc(Long incidentId, String phase);
    boolean existsByIncidentIdAndPhaseAndDocumentStatus(Long incidentId, String phase, String status);
    long countByIncidentIdAndPhase(Long incidentId, String phase);
}
