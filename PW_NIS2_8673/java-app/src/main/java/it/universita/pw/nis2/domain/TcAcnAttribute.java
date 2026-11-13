package it.universita.pw.nis2.domain;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="tc_acn_attributes")
@Getter @Setter @NoArgsConstructor
public class TcAcnAttribute {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional=false) @JoinColumn(name="taxonomy_version_id") private TcAcnVersion taxonomyVersion;
  @Column(name="macrocategory",nullable=false,length=40) private String macrocategory;
  @Column(name="predicate",nullable=false,length=80) private String predicate;
  @Column(name="value_code",nullable=false,length=120) private String valueCode;
  @Column(name="expanded",nullable=false,length=160) private String expanded;
  @Column(name="description",columnDefinition="TEXT") private String description;
}
