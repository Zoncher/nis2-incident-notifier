package it.universita.pw.nis2.config;

import it.universita.pw.nis2.domain.*;
import it.universita.pw.nis2.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedReader;
import java.io.InputStreamReader;

@Component
public class TaxonomySeeder implements CommandLineRunner {
    private final TaxonomyVersionRepository versions;
    private final TaxonomyCategoryRepository categories;
    private final CriticalServiceRepository services;
    private final ObjectMapper json;
    public TaxonomySeeder(TaxonomyVersionRepository versions, TaxonomyCategoryRepository categories, CriticalServiceRepository services, ObjectMapper json) {
        this.versions=versions; this.categories=categories; this.services=services; this.json=json;
    }
    @Override @Transactional
    public void run(String... args) throws Exception {
        var metadata = json.readTree(new ClassPathResource("reference/taxonomy-metadata.json").getInputStream());
        String versionLabel=metadata.path("version").asText();
        if (versions.findByVersionLabel(versionLabel).isEmpty()) {
            TaxonomyVersion v = new TaxonomyVersion();
            v.setVersionLabel(versionLabel); v.setSourceUrl(metadata.path("source_url").asText());
            v.setAcquiredOn(LocalDate.parse(metadata.path("acquired_on").asText())); v.setSubjectScope("IMPORTANT"); v=versions.save(v);
            try (var in = new BufferedReader(new InputStreamReader(
                new ClassPathResource("reference/taxonomy-acn-2026.csv").getInputStream(), StandardCharsets.UTF_8))) {
                in.readLine(); String line;
                while((line=in.readLine())!=null){
                    if(line.isBlank()) continue;
                    String[] values=line.split(";", -1);
                    TaxonomyCategory c=new TaxonomyCategory(); c.setTaxonomyVersion(v); c.setCode(values[0]);
                    c.setDescription(values[1]); c.setParentCode(values.length>2 && !values[2].isBlank()?values[2]:null);
                    categories.save(c);
                }
            }
        }
        if (services.count()==0) {
            addService("Rete e autenticazione",60,30);
            addService("Logistica e magazzino",120,30);
            addService("Gestione documentale",240,30);
        }
    }
    private void addService(String name,int sla,int users) {
        var s=new CriticalService(); s.setServiceName(name); s.setExpectedServiceMinutes(sla); s.setTotalUsers(users); services.save(s);
    }
}
