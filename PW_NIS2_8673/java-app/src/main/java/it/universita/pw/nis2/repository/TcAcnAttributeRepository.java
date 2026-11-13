package it.universita.pw.nis2.repository;
import it.universita.pw.nis2.domain.TcAcnAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TcAcnAttributeRepository extends JpaRepository<TcAcnAttribute,Long> {
  long countByTaxonomyVersionId(Long id);
  List<TcAcnAttribute> findByTaxonomyVersionIdOrderByPredicateAscValueCodeAsc(Long id);
  boolean existsByTaxonomyVersionIdAndPredicateAndValueCode(Long id,String predicate,String valueCode);
}
