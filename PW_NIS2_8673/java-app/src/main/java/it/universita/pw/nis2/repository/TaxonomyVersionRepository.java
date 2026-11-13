package it.universita.pw.nis2.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import it.universita.pw.nis2.domain.TaxonomyVersion;
public interface TaxonomyVersionRepository extends JpaRepository<TaxonomyVersion, Long> {
    java.util.Optional<TaxonomyVersion> findByVersionLabel(String versionLabel);
    java.util.Optional<TaxonomyVersion> findFirstBySubjectScopeOrderByAcquiredOnDescIdDesc(String subjectScope);
}
