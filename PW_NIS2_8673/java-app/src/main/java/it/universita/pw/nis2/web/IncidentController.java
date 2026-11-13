package it.universita.pw.nis2.web;

import it.universita.pw.nis2.domain.*;
import it.universita.pw.nis2.dto.*;
import it.universita.pw.nis2.repository.*;
import it.universita.pw.nis2.service.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class IncidentController {
    private final IncidentService incidents;
    private final SignificanceService significance;
    private final NotificationService notifications;
    private final CriticalServiceRepository services;
    private final TaxonomyVersionRepository versions;
    private final TaxonomyCategoryRepository categories;
    private final PdfExportService pdf;
    private final TcAcnVersionRepository tcVersions;
    private final TcAcnAttributeRepository tcAttrs;
    public IncidentController(IncidentService incidents,SignificanceService significance,NotificationService notifications,
        CriticalServiceRepository services,TaxonomyVersionRepository versions,TaxonomyCategoryRepository categories,PdfExportService pdf,TcAcnVersionRepository tcVersions,TcAcnAttributeRepository tcAttrs) {
        this.incidents=incidents;this.significance=significance;this.notifications=notifications;
        this.services=services;this.versions=versions;this.categories=categories;this.pdf=pdf;
        this.tcVersions=tcVersions; this.tcAttrs=tcAttrs;
    }
    @GetMapping("/services") public List<CriticalService> services(){return services.findAll();}
    @GetMapping("/taxonomy") public List<TaxonomyCategory> taxonomy(){return categories.findAll();}
    @GetMapping("/taxonomy/count") public Map<String,Object> taxonomyCount(){
        var version=versions.findFirstBySubjectScopeOrderByAcquiredOnDescIdDesc("IMPORTANT").orElseThrow();
        return Map.of("version",version.getVersionLabel(),"categories",categories.countByTaxonomyVersionId(version.getId()),
          "subcategories",categories.countByTaxonomyVersionIdAndParentCodeIsNotNull(version.getId()),
          "acquiredOn",version.getAcquiredOn(),"source",version.getSourceUrl());
    }
    @GetMapping("/tc-acn/attributes") public List<TcAcnAttribute> tcAcnAttributes() {
        return tcAttrs.findByTaxonomyVersionIdOrderByPredicateAscValueCodeAsc(tcVersions.findFirstByOrderByIdDesc().orElseThrow().getId());
    }
    @GetMapping("/tc-acn/count") public Map<String,Object> tcAcnCount() {
        var v=tcVersions.findFirstByOrderByIdDesc().orElseThrow();
        var all=tcAttrs.findByTaxonomyVersionIdOrderByPredicateAscValueCodeAsc(v.getId());
        long predicates=all.stream().map(TcAcnAttribute::getPredicate).distinct().count();
        return Map.of("version",v.getVersionLabel(),"mode",v.getDatasetMode(),"predicatesLoaded",predicates,
            "valuesLoaded",all.size(),"predicatesExpected",v.getExpectedPredicates(),"valuesExpected",v.getExpectedValues(),
            "source",v.getSourceUrl(),"acquiredOn",v.getAcquiredOn());
    }
    @GetMapping("/validation-matrix") public Map<String,List<String>> validationMatrix(){return notifications.matrix();}
    @GetMapping(value="/validation-matrix.csv",produces="text/csv; charset=UTF-8")
    public String validationMatrixCsv(){return notifications.matrixCsv();}
    @GetMapping("/incidents") public List<Incident> all(){return incidents.all();}
    @GetMapping("/incidents/{id}") public Incident get(@PathVariable Long id){return incidents.get(id);}
    @PostMapping("/incidents") public Incident create(@Valid @RequestBody IncidentInput input){return incidents.save(input,null);}
    @PutMapping("/incidents/{id}") public Incident update(@PathVariable Long id,@Valid @RequestBody IncidentInput input){return incidents.save(input,id);}
    @GetMapping("/incidents/{id}/eligibility") public SignificanceService.Evaluation eligibility(@PathVariable Long id){return significance.assess(incidents.get(id));}
    @GetMapping("/incidents/{id}/deadlines") public Map<String,Object> deadlines(@PathVariable Long id){
        Incident i=incidents.get(id); LocalDateTime known=i.getDetectedAt();
        // Il termine finale reale decorre dalla notifica 72h effettivamente inviata;
        // qui viene offerta una PROIEZIONE ipotizzando l'invio esatto a 72h.
        return Map.of("awareness",known,"pre24",known.plusHours(24),"n72",known.plusHours(72),
            "hypotheticalFinalIfN72AtDeadline",known.plusHours(72).plusMonths(1),
            "warning","Scadenze informative; trasmissione ufficiale e calendario legale da verificare");
    }
    @PostMapping("/incidents/{id}/documents") public DocumentVersion issueDocument(@PathVariable Long id,
        @RequestParam String phase,@RequestParam(defaultValue="DRAFT") String mode){
        return notifications.createDocument(id,phase,mode);
    }
    @GetMapping("/incidents/{id}/documents") public List<DocumentVersion> documents(@PathVariable Long id){return notifications.allDocuments(id);}
    @GetMapping("/incidents/{id}/reclassifications") public List<Reclassification> changes(@PathVariable Long id){return notifications.allChanges(id);}
    @PostMapping("/incidents/{id}/reclassifications") public Reclassification reclassify(@PathVariable Long id,
        @Valid @RequestBody ReclassificationInput input){return notifications.reclassify(id,input);}
    @GetMapping(value="/documents/{docId}/json",produces="application/json")
    public ResponseEntity<String> jsonExport(@PathVariable Long docId){return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=notifica-"+docId+".json")
        .body(notifications.document(docId).getJsonPayload());}
    @GetMapping(value="/documents/{docId}/pdf",produces=MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdfExport(@PathVariable Long docId){var d=notifications.document(docId);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=notifica-"+docId+".pdf")
            .body(pdf.generate(d));}
}
