package it.universita.pw.nis2.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.*;

@Entity
@Table(name = "critical_services")
@Getter @Setter @NoArgsConstructor
public class CriticalService {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="service_name", nullable=false, unique=true, length=150) private String serviceName;
    @Column(name="expected_service_minutes", nullable=false) private Integer expectedServiceMinutes;
    @Column(name="total_users", nullable=false) private Integer totalUsers;
}
