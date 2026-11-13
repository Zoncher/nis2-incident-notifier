package it.universita.pw.nis2.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import it.universita.pw.nis2.domain.TaxonomyCategory;
public interface TaxonomyCategoryRepository extends JpaRepository<TaxonomyCategory, Long> {
    long countByTaxonomyVersionId(Long taxonomyVersionId);
    long countByTaxonomyVersionIdAndParentCodeIsNotNull(Long taxonomyVersionId);
    boolean existsByCodeAndTaxonomyVersionId(String code, Long versionId);
}
