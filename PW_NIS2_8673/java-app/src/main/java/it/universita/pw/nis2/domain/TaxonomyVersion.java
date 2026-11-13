package it.universita.pw.nis2.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.*;

@Entity
@Table(name = "taxonomy_versions")
@Getter @Setter @NoArgsConstructor
public class TaxonomyVersion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="version_label", nullable=false, unique=true, length=120) private String versionLabel;
    @Column(name="source_url", nullable=false, length=500) private String sourceUrl;
    @Column(name="acquired_on", nullable=false) private LocalDate acquiredOn;
    @Column(name="subject_scope", nullable=false, length=30) private String subjectScope;
}
