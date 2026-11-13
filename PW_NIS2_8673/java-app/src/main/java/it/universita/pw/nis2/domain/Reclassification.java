package it.universita.pw.nis2.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.*;

@Entity
@Table(name = "reclassifications")
@Getter @Setter @NoArgsConstructor
public class Reclassification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="incident_id") private Incident incident;
    @Column(name="previous_code", nullable=false, length=20) private String previousCode;
    @Column(name="new_code", nullable=false, length=20) private String newCode;
    @Column(name="reason", nullable=false, columnDefinition="TEXT") private String reason;
    @Column(name="changed_at", nullable=false) private LocalDateTime changedAt;
}
