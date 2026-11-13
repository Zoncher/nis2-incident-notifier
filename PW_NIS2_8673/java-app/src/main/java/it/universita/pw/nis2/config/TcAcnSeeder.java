package it.universita.pw.nis2.config;

import com.fasterxml.jackson.databind.*;
import it.universita.pw.nis2.domain.*;
import it.universita.pw.nis2.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

/** Importa la TC-ACN MISP in dati; senza fonte completa carica solo 8 esempi etichettati SAMPLE. */
@Component @Order(2)
public class TcAcnSeeder implements CommandLineRunner {
  private static final String SOURCE = "https://raw.githubusercontent.com/MISP/misp-taxonomies/main/acn/machinetag.json";
  private final TcAcnVersionRepository versions;
  private final TcAcnAttributeRepository attributes;
  private final ObjectMapper mapper;
  public TcAcnSeeder(TcAcnVersionRepository versions,TcAcnAttributeRepository attributes,ObjectMapper mapper) {
    this.versions=versions;this.attributes=attributes;this.mapper=mapper;
  }
  private static String macro(String predicate) {
    if(Set.of("impact","root-cause","severity","victim-geography").contains(predicate)) return "Baseline Characterization";
    if(Set.of("active-scanning","availability","brand-abuse","fraud","data-exposure",
       "information-gathering","malicious-code","social-engineering","vulnerability").contains(predicate)) return "Threat Type";
    if(Set.of("adversary-motivation","adversary-type").contains(predicate)) return "Threat Actor";
    if(Set.of("abusive-content","asset-source-geography","involved-asset","outlook","physical-security","vector").contains(predicate)) return "Additional Context";
    throw new IllegalArgumentException("Predicato sconosciuto nel dataset TC-ACN: "+predicate);
  }
  @Override @Transactional public void run(String... args) throws Exception {
    String path=System.getenv("TC_ACN_JSON_PATH");
    if(path==null || path.isBlank()) {seedSample();return;}
    JsonNode root=mapper.readTree(Files.readString(Path.of(path),StandardCharsets.UTF_8));
    if(!"acn".equals(root.path("namespace").asText())) throw new IllegalArgumentException("Il JSON non e la tassonomia MISP 'acn'");
    HashSet<String> predNames=new HashSet<>();
    for(JsonNode pred : root.path("predicates")) predNames.add(pred.path("value").asText());
    ArrayList<String[]> records=new ArrayList<>();
    for(JsonNode group:root.path("values")) {
      String pred=group.path("predicate").asText();
      if(!predNames.contains(pred)) throw new IllegalArgumentException("Predicato senza definizione: "+pred);
      for(JsonNode row:group.path("entry")) records.add(new String[]{macro(pred),pred,row.path("value").asText(),
         row.path("expanded").asText(),row.path("description").asText()});
    }
    // Il riferimento 21/219 descrive la versione TC-ACN 2.0 pubblicata nel 2025.
    // Se ACN aggiorna la tassonomia, verificare e adeguare queste attese alla nuova fonte ufficiale.
    if(predNames.size()!=21 || records.size()!=219) throw new IllegalArgumentException(
       "TC-ACN non coincide con la versione 2.0 attesa (21 predicati, 219 valori): ricevuti " +
        predNames.size()+" predicati e "+records.size()+" valori. Non importato.");
    String version="TC-ACN-2025-V2.0-FULL-219";
    if(versions.findByVersionLabel(version).isEmpty()) persist(version,"OFFICIAL_MISP_IMPORT",records);
  }
  private void seedSample() throws Exception {
    if(versions.findFirstByOrderByIdDesc().isPresent()) return;
    List<String[]> records=new ArrayList<>();
    try(var reader=new BufferedReader(new InputStreamReader(
        new ClassPathResource("reference/tc-acn-sample.csv").getInputStream(),StandardCharsets.UTF_8))) {
      reader.readLine(); String line;
      while((line=reader.readLine())!=null) if(!line.isBlank()) {
        String[] row=line.split(";",-1);if(row.length!=5) throw new IllegalArgumentException("CSV campione non valido");
        records.add(row);
      }
    }
    persist("TC-ACN-2025-V2.0-SAMPLE-8","SAMPLE_ONLY",records);
  }
  private void persist(String label,String mode,List<String[]> rows) {
    TcAcnVersion version=new TcAcnVersion();version.setVersionLabel(label);version.setDatasetMode(mode);
    version.setSourceUrl(SOURCE);version.setAcquiredOn(LocalDate.now());version.setExpectedPredicates(21);version.setExpectedValues(219);
    version=versions.save(version);
    for(String[] row:rows) {
      TcAcnAttribute attr=new TcAcnAttribute();attr.setTaxonomyVersion(version);
      attr.setMacrocategory(row[0]);attr.setPredicate(row[1]);attr.setValueCode(row[2]);
      attr.setExpanded(row[3]);attr.setDescription(row[4]);attributes.save(attr);
    }
  }
}
