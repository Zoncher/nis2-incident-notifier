# Tassonomia TC-ACN: specifica e stato del dataset

**Distinguere due dimensioni**: i codici IS-1/2/3 dell'Allegato A (base NIS, 2026) e il vocabolario descrittivo degli eventi TC-ACN (versione 2.0 pubblicata 3 novembre 2025). Non sono la stessa lista.

## Consistenza attesa della TC-ACN v2.0
- Quattro macrocategorie: Baseline Characterization (BC), Threat Type (TT), Threat Actor (TA), Additional Context (AC).
- 21 predicati; 219 valori. Verificare nuovamente alla data della consegna.
- Campione **realmente presente nel pacchetto**: 8 valori (8 predicati), ricavati dai qualificatori riportati nei PDF allegati dall'utente.
- Il campione è `SAMPLE_ONLY`, **NON rappresenta la versione completa**. La differenza 8 vs 219 è dichiarata nelle API e nella documentazione.

## Fonte JSON MISP verificabile

https://github.com/MISP/misp-taxonomies/tree/main/acn

https://raw.githubusercontent.com/MISP/misp-taxonomies/main/acn/machinetag.json

Per importare in locale: scaricare il JSON in un percorso assoluto, verificare che corrisponda alla pubblicazione valida, impostare `TC_ACN_JSON_PATH=/percorso/machinetag.json` ed eseguire il backend. `TcAcnSeeder` verifica 21 predicati e 219 valori e crea una versione completa separata. Se la fonte è aggiornata, adattare attese e data/identificativi; non forzare un file che non supera il controllo. Le API `/api/tc-acn/count` e `/api/tc-acn/attributes` consentono di verificare il contenuto effettivamente caricato.

I documenti ufficiali in PDF/JSON non sono stati inseriti nel pacchetto in questa sessione, perché l'ambiente di creazione non ha accesso ai download esterni; integrare e conservare la copia originale e la data di acquisizione prima della consegna.

## Verifica SQL

```sql
SELECT taxonomy_version_id, COUNT(DISTINCT predicate) AS predicati, COUNT(*) AS valori
FROM tc_acn_attributes GROUP BY taxonomy_version_id ORDER BY taxonomy_version_id;
```

## Fonti per la verifica
- Determina e Allegato A: https://www.gazzettaufficiale.it/eli/id/2026/02/17/26A00713/sg
- Confronto storico della TC-ACN v2.0 (21/219): https://synsphere.it/notizie/tassonomia-cyber-acn-219-attributi-guida-pmi/
- Repository MISP: https://github.com/MISP/misp-taxonomies/tree/main/acn

*Fonte 2024 con 144 valori/22 predicati: versione precedente, non intercambiabile.*
