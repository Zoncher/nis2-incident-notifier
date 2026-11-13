package it.universita.pw.nis2.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.*;

@Entity
@Table(name = "taxonomy_categories")
@Getter @Setter @NoArgsConstructor
public class TaxonomyCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="taxonomy_version_id") private TaxonomyVersion taxonomyVersion;
    @Column(name="code", nullable=false, length=20) private String code;
    @Column(name="description", nullable=false, length=700) private String description;
    @Column(name="parent_code", length=20) private String parentCode;
}
