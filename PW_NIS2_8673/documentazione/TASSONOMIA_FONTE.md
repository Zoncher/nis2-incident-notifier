# Tassonomia, perimetro e fonte

- Fonte primaria: Agenzia per la Cybersicurezza Nazionale, **Determina 9 febbraio 2026**, Allegato A, GU n. 39 del 17 febbraio 2026.
- Fonte ufficiale online: https://www.gazzettaufficiale.it/eli/id/2026/02/17/26A00713/sg
- Data consultazione e acquisizione: **7 novembre 2026**.
- Confronto da effettuare alla consegna: determinazione ACN n. **379907/2025**, Allegato **3** (soggetti importanti) e Allegato **4** (essenziali).
- Perimetro caricato nel prototipo: **tre codici base IS-1, IS-2, IS-3** (soggetto NIS importante simulato). **0 sottocategorie** nell'Allegato A qui trascritto. Gli incidenti dei soggetti essenziali hanno anche il codice IS-4 nell'Allegato 4 della 379907/2025, non inserito nel prototipo.
- Non si presume che l'azienda reale fosse formalmente un soggetto "importante".

## Testo delle categorie ufficiali nell'Allegato A del 9 febbraio 2026

**IS-1:** Il soggetto ha evidenza della perdita di riservatezza, verso l'esterno, di dati digitali di sua proprietà o sui quali esercita il controllo, anche parziale.

**IS-2:** Il soggetto ha evidenza della perdita di integrità, con impatto verso l'esterno, di dati di sua proprietà o sui quali esercita il controllo, anche parziale.

**IS-3:** Il soggetto ha evidenza della violazione dei livelli di servizio attesi dei suoi servizi e/o delle sue attività, sulla base dei livelli di servizio atteso (SL) stabiliti dal soggetto.

Questa pagina è una **trascrizione di lavoro**, non una copia autenticata dell'atto pubblicato in Gazzetta Ufficiale. Scaricare l'atto originale dal link ufficiale per la consegna accademica e verificarne l'eventuale aggiornamento.

## Discrepanze: categorie ufficiali vs modello

| Categoria ufficiale | Categoria interna | Discrepanza | Motivazione |
|---|---|---|---|
| IS-1 | IS-1 | Nessuna | corrispondenza 1:1 |
| IS-2 | IS-2 | Nessuna | corrispondenza 1:1 |
| IS-3 | IS-3 | Nessuna | corrispondenza 1:1 |

**Altra distinzione necessaria:** le etichette `Ransomware`, `Data Encryption`, `Impact / Availability`, `Root Cause / Malicious Actions` viste nei PDF originali sono qualificatori descrittivi appartenenti a una diversa dimensione di classificazione; **non sono codici IS né sottocategorie ufficiali della tabella precedente**. Non si inventa una traduzione automatica 1:1 tra questi tag e gli IS; nella simulazione la disponibilità conduce a IS-3 solo in presenza di una violazione del livello di servizio atteso, mentre IS-1 richiede evidenze di perdita di riservatezza verso l'esterno.

## Complemento: TC-ACN descrittiva

La TC-ACN (vocabolario 2025 v2.0) include 21 predicati e 219 valori su 4 macrocategorie, mentre la precedente guida 2024 riportava 22 predicati e 144 valori. Nel dataset del prototipo sono realmente presenti **otto valori esemplificativi**; l'importatore per il JSON MISP completo è predisposto ma richiede il file di origine, non incluso. Per dettagli, vedi `TC_ACN_2025_VERSIONE_2_SCOPE.md`. **Non equiparare** il conteggio NIS (3 codici) con quello TC-ACN (219 valori).
