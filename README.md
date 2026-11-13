# NIS2 Incident Notifier
Project Work di Claudio Zonch

## Descrizione
Prototipo didattico per la gestione di incidenti informatici e la simulazione delle notifiche NIS2.

L’applicazione permette di:
- registrare un incidente e valutarne la significatività secondo le regole dimostrative implementate;
- generare prenotifica (PRE), notifica a 72 ore (N72) e relazione finale (FINAL);
- esportare i documenti in PDF e JSON;
- registrare riclassificazioni motivate;
- conservare le versioni precedenti e verificarne l’integrità tramite SHA-256.

## Struttura del progetto
Il progetto si trova nella cartella `PW_NIS2_8673`.

| Cartella | Contenuto |
|---|---|
| `java-app` | Applicazione Java, interfaccia web, configurazioni e test |
| `diagrammi` | Diagrammi e grafici |
| `documentazione` | Documentazione tecnica e piano di test |
| `esempi` | Esempi statici illustrativi |
| `prove_test` | Evidenze delle verifiche effettuate |

## Requisiti
- JDK 21
- Apache Maven 3.9 o successivo
- Browser
- Connessione Internet per scaricare le dipendenze al primo avvio

## Test e avvio
Dalla cartella principale del repository:

```bash
cd PW_NIS2_8673/java-app
mvn clean test
mvn spring-boot:run
```

Aprire nel browser: http://localhost:8080

Lasciare il terminale aperto durante l’utilizzo.
Per arrestare l’applicazione premere Ctrl+C.

La configurazione predefinita utilizza un database H2 locale su file.

## Verifiche effettuate
Il 13 novembre 2026, sul PC Windows dell’autore:
- compilazione completata con BUILD SUCCESS;
- 10 test automatici superati, senza errori, fallimenti o test saltati;
- verificati salvataggio dell’incidente, generazione PRE/N72/FINAL ed esportazioni PDF e JSON;
- verificata la riclassificazione da IS-3 a IS-1 con motivazione e cronologia;
- verificata la conservazione della precedente N72 attraverso il confronto dello SHA-256.

Questi risultati riguardano i test e il percorso dimostrativo eseguiti.

## Evidenze JSON
In `PW_NIS2_8673/prove_test`:
- `notifica-9.json`: N72 versione 2, categoria IS-3, conservata dopo la riclassificazione;
- `notifica-12.json`: FINAL versione 3, categoria IS-1, con cronologia della riclassificazione.

SHA-256 verificato di `notifica-9.json`:

```text
c4245a452655fb4f93355941a810c672a05be25c79a35a7f9adf41481a61d41a
```

## Limiti
Il prototipo è destinato esclusivamente a finalità didattiche:
- non trasmette notifiche al CSIRT Italia;
- lo stato SIMULATED_SENT indica una simulazione locale;
- non dispone di autenticazione e non è destinato all’uso con dati reali o all’esposizione pubblica;
- include un campione di 8 attributi descrittivi TC-ACN, indicato come SAMPLE_ONLY;
- le scadenze visualizzate sono proiezioni informative del prototipo;
- non costituisce attestazione di conformità normativa.

Il caricamento del codice su GitHub non avvia né pubblica l’applicazione.
