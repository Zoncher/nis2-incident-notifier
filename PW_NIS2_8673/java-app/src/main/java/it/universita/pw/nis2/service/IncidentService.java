package it.universita.pw.nis2.service;

import it.universita.pw.nis2.dto.IncidentInput;
import it.universita.pw.nis2.domain.*;
import it.universita.pw.nis2.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

@Service
public class IncidentService {
    private final IncidentRepository incidents;
    private final CriticalServiceRepository services;
    private final TaxonomyCategoryRepository categories;
    private final TaxonomyVersionRepository versions;
    private final TcAcnVersionRepository tcVersions;
    private final TcAcnAttributeRepository tcAttrs;
    private final ObjectMapper mapper;

    public IncidentService(IncidentRepository incidents, CriticalServiceRepository services,
        TaxonomyCategoryRepository categories, TaxonomyVersionRepository versions,
        TcAcnVersionRepository tcVersions,TcAcnAttributeRepository tcAttrs,ObjectMapper mapper) {
        this.incidents = incidents; this.services = services; this.categories = categories; this.versions=versions;
        this.tcVersions=tcVersions; this.tcAttrs=tcAttrs; this.mapper=mapper;
    }
    @Transactional(readOnly=true)
    public Incident get(Long id) {return incidents.findById(id).orElseThrow(() -> new NoSuchElementException("Incidente non trovato: " + id));}
    @Transactional(readOnly=true)
    public List<Incident> all() {return incidents.findAll();}

    @Transactional
    public Incident save(IncidentInput form, Long existingId) {
        var service = services.findById(form.affectedServiceId()).orElseThrow(() -> new IllegalArgumentException("Servizio inesistente"));
        if (form.usersImpacted() > service.getTotalUsers()) throw new IllegalArgumentException("Utenti impattati > totale utenti servizio");
        if (form.detectedAt().isBefore(form.occurredAt())) throw new IllegalArgumentException("Rilevamento precedente al verificarsi dell'evento");
        var currentVersion = versions.findFirstBySubjectScopeOrderByAcquiredOnDescIdDesc("IMPORTANT").orElseThrow();
        if (!categories.existsByCodeAndTaxonomyVersionId(form.currentClassification(),currentVersion.getId())) {
            throw new IllegalArgumentException("Categoria ACN non presente nella versione del progetto");
        }
        Incident i = existingId == null ? new Incident() : get(existingId);
        if (existingId == null) i.setCreatedAt(LocalDateTime.now());
        i.setIncidentCode(form.incidentCode()); i.setOccurredAt(form.occurredAt());
        i.setDetectedAt(form.detectedAt()); i.setAffectedService(service); i.setContactRole(form.contactRole());
        i.setDescription(form.description()); i.setUsersImpacted(form.usersImpacted());
        i.setObservedOutageMinutes(form.observedOutageMinutes());
        i.setConfirmedDisclosure(form.confirmedDisclosure()); i.setConfirmedIntegrityLoss(form.confirmedIntegrityLoss());
        i.setPotentialExfiltration(form.potentialExfiltration());
        // La riclassificazione dopo la 72h avviene solo tramite l'endpoint tracciato.
        if (existingId != null && !form.currentClassification().equals(i.getCurrentClassification())) {
            throw new IllegalArgumentException("Usare POST /reclassifications per modificare la categoria");
        }
        i.setCurrentClassification(form.currentClassification());
        i.setImpactDescription(form.impactDescription()); i.setMitigationActions(form.mitigationActions());
        i.setRootCause(form.rootCause()); i.setRecoveryActions(form.recoveryActions());
        i.setCrossBorderImpact(form.crossBorderImpact());
        var selected = form.tcAcnTags()==null ? java.util.List.<String>of() : form.tcAcnTags();
        var active = tcVersions.findFirstByOrderByIdDesc().orElseThrow();
        Set<String> unique = new HashSet<>();
        for(String tag:selected) {
            if(!unique.add(tag)) throw new IllegalArgumentException("Tag TC-ACN duplicato: "+tag);
            // formato MISP: acn:predicate="value"
            if(!tag.startsWith("acn:") || !tag.contains("=\"") || !tag.endsWith("\""))
                throw new IllegalArgumentException("Formato tag TC-ACN non valido: "+tag);
            int sep=tag.indexOf("=\"");
            String predicate=tag.substring(4,sep); String value=tag.substring(sep+2,tag.length()-1);
            if(!tcAttrs.existsByTaxonomyVersionIdAndPredicateAndValueCode(active.getId(),predicate,value))
                throw new IllegalArgumentException("Tag non presente nel dataset TC-ACN: "+tag);
        }
        try {i.setTcAcnTags(mapper.writeValueAsString(selected));}
        catch(JsonProcessingException e){throw new IllegalStateException("Errore serializzazione tag",e);}
        return incidents.save(i);
    }
}
