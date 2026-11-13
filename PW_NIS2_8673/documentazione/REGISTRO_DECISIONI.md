# Registro decisioni architetturali (ADR)

| ADR | Opzione scelta | Alternativa scartata | Motivazione |
|---|---|---|---|
| ADR-001 | Monolite modulare Spring Boot | Microservizi separati | Per un caso didattico piccolo riduce complessità di rete, deploy e consistenza tra versioni |
| ADR-002 | JPA con PostgreSQL/H2 e Flyway | MongoDB documentale | Vincoli FK/UNIQUE e relazioni esplicite facilitano audit e DDL/ER coerenti |
| ADR-003 | REST + HTML/CSS/JS senza framework | SPA React separata | Riduce dipendenze e rende immediato l'avvio su un solo processo |
| ADR-004 | Snapshot append-only con SHA-256 | Aggiornamento dello stesso PDF | Le notifiche già simulate come inviate restano confrontabili e verificabili |
| ADR-005 | Tassonomia caricata da CSV in DB | Enum Java compilato nel codice | Le categorie possono essere versionate come dati senza modificare l'enum |
| ADR-006 | Nessuna connessione CSIRT | Invio automatico HTTP di documenti | Non è disponibile un'integrazione autorizzata e sarebbe errato presentare le simulazioni come notifiche legali |
