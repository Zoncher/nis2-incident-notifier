# Piano test e prove di accettazione

## Test automatizzati previsti nel repository

`SignificanceServiceTest.java`:
- 119 minuti vs SL 120 → `significant=false`;
- 120 minuti vs SL 120 → `significant=false` (confronto stretto `>`);
- 121 minuti vs SL 120 → `significant=true`;
- 119 minuti + sospetta esfiltrazione non confermata → `false`;
- 119 minuti + perdita di riservatezza esterna confermata → `true`, categoria suggerita IS-1.

`NotificationFlowTest.java`:
- matrice differenziata PRE/N72/FINAL e omissione campo obbligatorio;
- PRE incompleta → rifiuto effettivo al tentativo di invio simulato;
- N72 senza impatto/misure → rifiuto;
- FINAL senza campi aggiuntivi → rifiuto;
- dopo N72 simulata, prova riclassificazione IS-3→IS-1 e persistenza SHA dello snapshot precedente.

**Nota:** risultati **non attestati** nel pacchetto, perché Maven non era disponibile nell'ambiente offline. Generare `mvn test` e allegarne i report effettivi da `target/surefire-reports/`.

## Test manuali essenziali

1. Verificare che `GET /api/taxonomy/count` ritorni 3 categorie e 0 sottocategorie.
2. Verificare che `GET /api/validation-matrix.csv` corrisponda ai controlli del service Java.
3. Registrare evento 119 minuti e tentare la notifica: rifiuto per sotto soglia.
4. Registrare evento 121 minuti: flusso abilitato.
5. PRE→N72→riclassificazione→FINAL, controllando vecchio ID e SHA.
6. Scaricare JSON/PDF e confrontare contenuto e versione.
7. Verificare che dopo trasmissione **simulata** nessuna API di modifica del documento storico sia disponibile.
8. Verificare che il sospetto di esfiltrazione, da solo, non permetta IS-1.
9. Eseguire lo script `scripts/esegui_scenario.py` e conservare `trace_demo_generated.json`.

## Verifica TC-ACN descrittiva

- API `GET /api/tc-acn/count`: in modalità di default atteso `valuesLoaded=8`, `valuesExpected=219`, `mode=SAMPLE_ONLY`.
- Preparare copia verificata `machinetag.json`, impostare `TC_ACN_JSON_PATH` e riavviare; attesi `valuesLoaded=219`, `predicatesLoaded=21`, `mode=OFFICIAL_MISP_IMPORT`.
- Dopo l'importazione, ottenere gli stessi conteggi con la query SQL su `tc_acn_attributes`.
- Il programma rifiuta tag descrittivi che non esistono nella versione attiva.
- Includere in un documento una selezione di attributi e controllare che lo snapshot precedente ne conservi la versione originale.
- Non produrre screenshot di test realmente superati finché la suite Java non sia stata eseguita.
