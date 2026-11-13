package it.universita.pw.nis2.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.*;

@Entity
@Table(name = "incidents")
@Getter @Setter @NoArgsConstructor
public class Incident {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="incident_code", nullable=false, unique=true, length=80) private String incidentCode;
    @Column(name="occurred_at", nullable=false) private LocalDateTime occurredAt;
    @Column(name="detected_at", nullable=false) private LocalDateTime detectedAt;
    @ManyToOne(optional=false) @JoinColumn(name="affected_service_id") private CriticalService affectedService;
    @Column(name="contact_role", nullable=false, length=120) private String contactRole;
    @Column(name="description", nullable=false, columnDefinition="TEXT") private String description;
    @Column(name="users_impacted", nullable=false) private Integer usersImpacted;
    @Column(name="observed_outage_minutes", nullable=false) private Integer observedOutageMinutes;
    @Column(name="confirmed_disclosure", nullable=false) private boolean confirmedDisclosure;
    @Column(name="confirmed_integrity_loss", nullable=false) private boolean confirmedIntegrityLoss;
    @Column(name="potential_exfiltration", nullable=false) private boolean potentialExfiltration;
    @Column(name="current_classification", nullable=false, length=20) private String currentClassification;
    @Column(name="impact_description", columnDefinition="TEXT") private String impactDescription;
    @Column(name="mitigation_actions", columnDefinition="TEXT") private String mitigationActions;
    @Column(name="root_cause", columnDefinition="TEXT") private String rootCause;
    @Column(name="recovery_actions", columnDefinition="TEXT") private String recoveryActions;
    @Column(name="cross_border_impact", columnDefinition="TEXT") private String crossBorderImpact;
    @Column(name="tc_acn_tags",nullable=false,columnDefinition="TEXT") private String tcAcnTags = "[]";
    @Column(name="created_at", nullable=false) private LocalDateTime createdAt;
}
