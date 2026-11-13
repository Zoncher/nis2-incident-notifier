package it.universita.pw.nis2.domain;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Entity @Table(name="tc_acn_versions")
@Getter @Setter @NoArgsConstructor
public class TcAcnVersion {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(name="version_label",nullable=false,unique=true,length=120) private String versionLabel;
  @Column(name="source_url",nullable=false,length=500) private String sourceUrl;
  @Column(name="acquired_on",nullable=false) private LocalDate acquiredOn;
  @Column(name="dataset_mode",nullable=false,length=30) private String datasetMode;
  @Column(name="expected_predicates",nullable=false) private Integer expectedPredicates;
  @Column(name="expected_values",nullable=false) private Integer expectedValues;
}
