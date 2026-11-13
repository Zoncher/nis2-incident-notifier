# NIS2 Incident Notifier — prototipo didattico

**Stato:** sorgenti predisposti; build e suite JUnit da eseguire su una macchina con Maven e accesso a Maven Central. Il pacchetto NON è attestazione di corretta trasmissione al CSIRT Italia. Nessuna interfaccia verso il portale ufficiale è implementata.

## Requisiti

- Java JDK **21** e Maven **3.9+**, con accesso a Maven Central almeno per il primo download delle dipendenze;
- oppure Docker + Docker Compose per l'avvio con PostgreSQL;
- browser moderno. Interfaccia su **http://localhost:8080**.

## Avvio locale immediato (H2 su file)

```bash
mvn clean test
mvn spring-boot:run
```

## Avvio Docker con PostgreSQL

```bash
docker compose up --build
```

Le porte 8080 e 5432 sono collegate solo a `127.0.0.1` nel Compose. Le password del Compose sono esemplificative: **non utilizzare in ambienti reali**.

## Percorso guidato

1. Aprire `http://localhost:8080` e creare l'incidente campione. Sono già precompilati solo dati di prova.
2. Eseguire `GET /api/incidents/{id}/eligibility` e `GET /api/incidents/{id}/deadlines`.
3. Simulare PRE e N72 usando lo stato `SIMULATED_SENT`. Le righe create sono nuove versioni append-only.
4. Modificare l'incidente per registrare **un'evidenza confermata**, poi eseguire la riclassificazione da IS-3 a IS-1; il solo sospetto NON basta.
5. Generare la FINAL e verificare la cronologia inclusa nella struttura JSON.
6. Utilizzare `python3 scripts/esegui_scenario.py` con il server avviato per ottenere una traccia autentica con gli ID prodotti dal database.

## API principali

| Metodo | Rotta | Funzione |
|---|---|---|
| GET | `/api/services` | Servizi critici e SLA |
| GET | `/api/taxonomy` | Categorie caricate |
| GET | `/api/taxonomy/count` | Conteggi reali dal database |
| GET | `/api/tc-acn/count` | Conteggi e copertura reale della tassonomia descrittiva |
| GET | `/api/tc-acn/attributes` | Attributi TC-ACN caricati dalla versione attiva |
| GET | `/api/validation-matrix.csv` | Matrice generata dalla stessa definizione usata nella validazione |
| POST | `/api/incidents` | Creazione incidente |
| PUT | `/api/incidents/{id}` | Aggiornamento informazioni correnti, senza modificare gli snapshot |
| GET | `/api/incidents/{id}/eligibility` | Regole di significatività |
| GET | `/api/incidents/{id}/deadlines` | Scadenze informative ipotetiche |
| POST | `/api/incidents/{id}/documents?phase=PRE&mode=SIMULATED_SENT` | Nuovo snapshot prenotifica |
| POST | `/api/incidents/{id}/documents?phase=N72&mode=SIMULATED_SENT` | Nuovo snapshot notifica 72h |
| POST | `/api/incidents/{id}/documents?phase=FINAL&mode=SIMULATED_SENT` | Nuovo snapshot finale |
| POST | `/api/incidents/{id}/reclassifications` | Riclassificazione tracciata dopo N72 |
| GET | `/api/documents/{id}/json` | Documento JSON, SHA controllato |
| GET | `/api/documents/{id}/pdf` | Documento PDF, SHA controllato |

## SQL verificabili

Da console PostgreSQL o H2:

```sql
SELECT COUNT(*) AS categorie FROM taxonomy_categories WHERE parent_code IS NULL;
SELECT COUNT(*) AS sottocategorie FROM taxonomy_categories WHERE parent_code IS NOT NULL;
SELECT phase, version_no, document_status, sha256 FROM document_versions ORDER BY id;
SELECT incident_id, previous_code, new_code, reason, changed_at FROM reclassifications;
```

Caricamento: `TaxonomySeeder.java` legge il **CSV dati** `src/main/resources/reference/taxonomy-acn-2026.csv`; per caricare una **nuova versione del perimetro IMPORTANT** si aggiornano i valori `version`, `source_url` e `acquired_on` nel JSON `taxonomy-metadata.json`, insieme alle righe nel CSV, poi si riavvia il programma. Il seeder crea nuove categorie e mantiene le vecchie versioni senza modifica ai sorgenti Java. La versione attiva è la più recente secondo `acquired_on` e `id`. In produzione occorrerebbe un processo amministrativo di importazione con controllo della provenienza e della validità.

## Fonti, limiti normativi e privacy

- Copia ufficiale della **determina del 9 febbraio 2026, GU 17 febbraio 2026**: https://www.gazzettaufficiale.it/eli/id/2026/02/17/26A00713/sg
- Determinazione ACN n. **379907/2025**, Allegato 3 (soggetti importanti) e Allegato 4 (soggetti essenziali): verificare sul sito ACN la versione applicabile al momento della consegna. L'allegato 4 include IS-4, **non caricato** nel demo che si limita ai soggetti importanti.
- Classi nello scope: **IS-1, IS-2, IS-3**, numero ufficiale in questa porzione: **3 categorie, 0 sottocategorie**.
- I tag multidimensionali dei PDF di partenza (es. `Ransomware`, `Impact / Availability`) non sono sottocategorie della tassonomia base, pertanto non vengono contati.
- **Acquisizione fonti:** 07/11/2026. Il collegamento ufficiale e la trascrizione di lavoro sono forniti in `documentazione/`; la trascrizione non sostituisce l'atto ufficiale.
- È utilizzato un nome incidentale **fittizio** e non sono distribuiti gli allegati originali né recapiti personali, indirizzi e identificativi reali.

## Limiti del prototipo

**Non utilizzare con dati reali**. Mancano autenticazione/autorizzazione (RBAC), CSRF policy per il frontend, cifratura dei dati a riposo, validazione e audit indipendenti, sincronizzazione con l'orologio ufficiale, workflow legale completo, autenticazione utente, multi-tenancy, firma digitale, invio al portale CSIRT e import automatico della tassonomia. La data di consapevolezza è approssimata dall'orario di rilevamento. La scadenza della FINAL è un esempio basato sull'invio della N72 esattamente alla scadenza di 72h; quella reale decorre dalla trasmissione effettiva della notifica.

**Fornitura del codice non equivale a test positivo**: le dipendenze non erano disponibili nell'ambiente di redazione offline, dunque la build Maven non è stata eseguita qui. Eseguire `mvn test` e conservare il log originale prima della consegna. Verificare le determinazioni ACN alla data effettiva di consegna.


### TC-ACN descrittiva (diversa dai codici NIS IS-1/2/3)
Di default il prototipo carica **soltanto 8 attributi dimostrativi** (su 219 della TC-ACN v2.0): `GET /api/tc-acn/count` dichiara `SAMPLE_ONLY`. Non si dichiara quindi conformità completa alla TC-ACN.
Per importare in locale il dataset MISP completo, scaricare dal repository MISP il file `acn/machinetag.json` (fonte: https://raw.githubusercontent.com/MISP/misp-taxonomies/main/acn/machinetag.json), controllare provenienza e versione e impostare `TC_ACN_JSON_PATH=/percorso/assoluto/machinetag.json` prima dell'avvio. Il seeder convalida **21 predicati e 219 valori** attesi per la v2.0 e memorizza una nuova versione FULL. I documenti successivi citano la versione attiva. Se la fonte ufficiale cambia, aggiornare il validatore, il riferimento e il dossier delle discrepanze, non forzare i conteggi.

Nota: l'implementazione non gestisce gli invii ufficiali al CSIRT Italia e non costituisce un modulo conforme certificato.
