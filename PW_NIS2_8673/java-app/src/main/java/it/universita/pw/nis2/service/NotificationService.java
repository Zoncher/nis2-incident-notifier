package it.universita.pw.nis2.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.universita.pw.nis2.domain.*;
import it.universita.pw.nis2.dto.ReclassificationInput;
import it.universita.pw.nis2.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class NotificationService {
    public static final String PRE = "PRE";
    public static final String N72 = "N72";
    public static final String FINAL = "FINAL";
    public static final String SENT = "SIMULATED_SENT";
    private final IncidentService incidentService;
    private final IncidentRepository incidents;
    private final DocumentVersionRepository documents;
    private final ReclassificationRepository changes;
    private final TaxonomyCategoryRepository categories;
    private final TaxonomyVersionRepository versions;
    private final SignificanceService significance;
    private final ObjectMapper json;
    private final TcAcnVersionRepository tcVersions;

    // Una sola fonte applicativa per matrice pubblicata e validazione effettiva.
    private static final LinkedHashMap<String,List<String>> REQUIRED = new LinkedHashMap<>();
    static {
        REQUIRED.put(PRE,List.of("incidentCode","occurredAt","detectedAt","description","contactRole","currentClassification"));
        REQUIRED.put(N72,List.of("incidentCode","occurredAt","detectedAt","description","contactRole","currentClassification","impactDescription","mitigationActions"));
        REQUIRED.put(FINAL,List.of("incidentCode","occurredAt","detectedAt","description","contactRole","currentClassification","impactDescription","mitigationActions","rootCause","recoveryActions","crossBorderImpact"));
    }
    public NotificationService(IncidentService incidentService, IncidentRepository incidents,
        DocumentVersionRepository documents, ReclassificationRepository changes,
        TaxonomyCategoryRepository categories, TaxonomyVersionRepository versions,
        SignificanceService significance, ObjectMapper json,TcAcnVersionRepository tcVersions) {
        this.incidentService=incidentService; this.incidents=incidents; this.documents=documents;
        this.changes=changes; this.categories=categories; this.versions=versions;
        this.significance=significance; this.json=json; this.tcVersions=tcVersions;
    }
    public Map<String,List<String>> matrix() { return Collections.unmodifiableMap(REQUIRED); }
    public String matrixCsv() {
        StringBuilder csv = new StringBuilder("field;PRE;N72;FINAL\n");
        var unique = new LinkedHashSet<String>();
        REQUIRED.values().forEach(unique::addAll);
        for (String field : unique) {
            csv.append(field);
            for (String phase : REQUIRED.keySet()) csv.append(';').append(REQUIRED.get(phase).contains(field)?"SI":"NO");
            csv.append('\n');
        }
        return csv.toString();
    }
    private String value(Incident i, String key) {
        return switch (key) {
            case "incidentCode" -> i.getIncidentCode();
            case "occurredAt" -> i.getOccurredAt()==null?null:i.getOccurredAt().toString();
            case "detectedAt" -> i.getDetectedAt()==null?null:i.getDetectedAt().toString();
            case "description" -> i.getDescription();
            case "contactRole" -> i.getContactRole();
            case "currentClassification" -> i.getCurrentClassification();
            case "impactDescription" -> i.getImpactDescription();
            case "mitigationActions" -> i.getMitigationActions();
            case "rootCause" -> i.getRootCause();
            case "recoveryActions" -> i.getRecoveryActions();
            case "crossBorderImpact" -> i.getCrossBorderImpact();
            default -> throw new IllegalArgumentException("Campo non riconosciuto: " + key);
        };
    }
    public List<String> missing(Incident i, String phase) {
        var fields = REQUIRED.get(phase);
        if (fields==null) throw new IllegalArgumentException("Fase non prevista: " + phase);
        return fields.stream().filter(f -> value(i,f)==null || value(i,f).isBlank()).toList();
    }
    @Transactional
    public DocumentVersion createDocument(Long incidentId,String phase,String mode) {
        Incident i=incidentService.get(incidentId);
        if (!REQUIRED.containsKey(phase)) throw new IllegalArgumentException("Fase non valida");
        if (!"DRAFT".equals(mode) && !SENT.equals(mode)) throw new IllegalArgumentException("Stato richiesto non valido");
        var evaluated=significance.assess(i);
        if (!evaluated.significant()) throw new IllegalArgumentException("Incidente sotto soglia: flusso NIS non attivato");
        if (SENT.equals(mode)) {
            var absent=missing(i,phase);
            if (!absent.isEmpty()) throw new IllegalArgumentException("Campi obbligatori mancanti: " + absent);
            if (N72.equals(phase) && !documents.existsByIncidentIdAndPhaseAndDocumentStatus(incidentId,PRE,SENT))
                throw new IllegalArgumentException("Prima simulare invio PRE");
            if (FINAL.equals(phase) && !documents.existsByIncidentIdAndPhaseAndDocumentStatus(incidentId,N72,SENT))
                throw new IllegalArgumentException("Prima simulare invio N72");
        }
        var now = LocalDateTime.now();
        var version = (int)documents.countByIncidentIdAndPhase(incidentId,phase)+1;
        var snapshot=new LinkedHashMap<String,Object>();
        snapshot.put("demoOnly",true);
        snapshot.put("officialSubmission",false);
        snapshot.put("incidentId",i.getId()); snapshot.put("incidentCode",i.getIncidentCode());
        snapshot.put("phase",phase); snapshot.put("phaseVersion",version); snapshot.put("status",mode);
        var taxonomyVersion=versions.findFirstBySubjectScopeOrderByAcquiredOnDescIdDesc("IMPORTANT").orElseThrow();
        snapshot.put("taxonomyVersionLabel",taxonomyVersion.getVersionLabel());
        snapshot.put("taxonomySourceUrl",taxonomyVersion.getSourceUrl());
        snapshot.put("classification",i.getCurrentClassification());
        var tcVersion=tcVersions.findFirstByOrderByIdDesc().orElseThrow();
        snapshot.put("tcAcnVersionLabel",tcVersion.getVersionLabel());
        snapshot.put("tcAcnDatasetMode",tcVersion.getDatasetMode());
        snapshot.put("tcAcnTags",parseTcTags(i.getTcAcnTags()));
        snapshot.put("service",i.getAffectedService().getServiceName());
        snapshot.put("serviceLevelMinutes",i.getAffectedService().getExpectedServiceMinutes());
        snapshot.put("observedOutageMinutes",i.getObservedOutageMinutes());
        snapshot.put("usersImpacted",i.getUsersImpacted());
        snapshot.put("confirmedExternalDisclosure",i.isConfirmedDisclosure());
        snapshot.put("possibleExfiltration",i.isPotentialExfiltration());
        for (String field : REQUIRED.get(phase)) snapshot.put(field,value(i,field));
        if (FINAL.equals(phase)) {
            var history=changes.findByIncidentIdOrderByChangedAtAsc(incidentId).stream().map(c -> {
                var obj = new LinkedHashMap<String,Object>();
                obj.put("previous",c.getPreviousCode()); obj.put("next",c.getNewCode());
                obj.put("reason",c.getReason()); obj.put("changedAt",c.getChangedAt().toString()); return obj;
            }).toList();
            snapshot.put("reclassificationHistory",history);
        }
        snapshot.put("generatedAt",now.toString());
        try {
            String content=json.writerWithDefaultPrettyPrinter().writeValueAsString(snapshot);
            DocumentVersion doc=new DocumentVersion(); doc.setIncident(i); doc.setPhase(phase);
            doc.setVersionNo(version); doc.setDocumentStatus(mode); doc.setTaxonomyVersion(taxonomyVersion); doc.setJsonPayload(content);
            doc.setSha256(sha256(content)); doc.setCreatedAt(now);
            if(SENT.equals(mode)) doc.setTransmittedAt(now); // SOLO simulazione locale, NON invio CSIRT
            return documents.save(doc);
        } catch (JsonProcessingException e) {throw new IllegalStateException("Errore nella serializzazione",e);}
    }
    @Transactional
    public Reclassification reclassify(Long incidentId, ReclassificationInput form) {
        Incident i=incidentService.get(incidentId);
        if (!documents.existsByIncidentIdAndPhaseAndDocumentStatus(incidentId,N72,SENT))
            throw new IllegalArgumentException("Scenario tardivo richiede una N72 simulata precedente");
        var tax=versions.findFirstBySubjectScopeOrderByAcquiredOnDescIdDesc("IMPORTANT").orElseThrow();
        if(!categories.existsByCodeAndTaxonomyVersionId(form.newCode(),tax.getId()))
            throw new IllegalArgumentException("Codice non presente nella tassonomia attiva");
        if(form.newCode().equals(i.getCurrentClassification())) throw new IllegalArgumentException("Nuova categoria identica alla precedente");
        if("IS-1".equals(form.newCode()) && !i.isConfirmedDisclosure())
            throw new IllegalArgumentException("IS-1 richiede evidenza di perdita di riservatezza esterna, non un semplice sospetto");
        if("IS-2".equals(form.newCode()) && !i.isConfirmedIntegrityLoss())
            throw new IllegalArgumentException("IS-2 richiede evidenza di perdita di integrita esterna");
        if("IS-3".equals(form.newCode()) && i.getObservedOutageMinutes()<=i.getAffectedService().getExpectedServiceMinutes())
            throw new IllegalArgumentException("IS-3 richiede violazione del livello di servizio dichiarato");
        Reclassification c=new Reclassification(); c.setIncident(i);
        c.setPreviousCode(i.getCurrentClassification()); c.setNewCode(form.newCode());
        c.setReason(form.reason()); c.setChangedAt(LocalDateTime.now());
        i.setCurrentClassification(form.newCode()); incidents.save(i);
        return changes.save(c);
    }
    @Transactional(readOnly=true)
    public List<DocumentVersion> allDocuments(Long incidentId) {
        return documents.findByIncidentIdOrderByCreatedAtAsc(incidentId);
    }
    @Transactional(readOnly=true)
    public List<Reclassification> allChanges(Long incidentId) {
        return changes.findByIncidentIdOrderByChangedAtAsc(incidentId);
    }
    @Transactional(readOnly=true)
    public DocumentVersion document(Long id) {
        DocumentVersion d=documents.findById(id).orElseThrow(()->new NoSuchElementException("Documento non trovato"));
        if(!d.getSha256().equals(sha256(d.getJsonPayload())))
            throw new IllegalStateException("Hash del documento non corrispondente: integrita compromessa");
        return d;
    }
    private Object parseTcTags(String source) {
        try {return json.readTree(source);}
        catch(JsonProcessingException e){throw new IllegalStateException("Tag TC-ACN non leggibili",e);}
    }
    public static String sha256(String content) {
        try {
            byte[] dig=MessageDigest.getInstance("SHA-256").digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(dig);
        } catch(Exception e){throw new IllegalStateException(e);}
    }
}
