package it.universita.pw.nis2.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.*;

@Entity
@Table(name = "document_versions")
@Getter @Setter @NoArgsConstructor
public class DocumentVersion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="incident_id") private Incident incident;
    @ManyToOne(optional=false) @JoinColumn(name="taxonomy_version_id") private TaxonomyVersion taxonomyVersion;
    @Column(name="phase", nullable=false, length=20) private String phase;
    @Column(name="version_no", nullable=false) private Integer versionNo;
    @Column(name="document_status", nullable=false, length=20) private String documentStatus;
    @Column(name="json_payload", nullable=false, columnDefinition="TEXT") private String jsonPayload;
    @Column(name="sha256", nullable=false, length=64) private String sha256;
    @Column(name="created_at", nullable=false) private LocalDateTime createdAt;
    @Column(name="transmitted_at") private LocalDateTime transmittedAt;
}
