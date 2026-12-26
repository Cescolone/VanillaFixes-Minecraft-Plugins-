# VanillaFixes-Minecraft-Plugins-

Repository di lavoro per la progettazione e lo sviluppo di plugin e soluzioni personalizzate per Minecraft.

Questo README è la **memoria operativa del progetto**: ogni nuova chat deve leggerlo prima di proporre modifiche, così da ripartire dallo stato corretto senza perdere decisioni, vincoli e attività già completate.

## Stato attuale

- **Repository:** `Cescolone/VanillaFixes-Minecraft-Plugins-`
- **Branch principale:** `main`
- **Stato:** avvio del progetto
- **Codice dei plugin:** non ancora implementato
- **Ultimo passo completato:** creazione della repository e impostazione di questo README come documento di riferimento
- **Obiettivo immediato:** definire l'architettura tecnica e il primo plugin da realizzare

## Obiettivo del progetto

Creare plugin e funzionalità che migliorino o correggano l'esperienza vanilla di Minecraft, mantenendo il comportamento il più possibile semplice, stabile e compatibile con i giocatori Bedrock.

Le funzionalità specifiche devono essere aggiunte qui quando vengono confermate, con:

1. descrizione del problema;
2. comportamento desiderato;
3. piattaforma interessata;
4. priorità;
5. stato di sviluppo e test.

## Vincolo importante: Minecraft Bedrock da PlayStation

Il supporto ai giocatori che usano **Minecraft Bedrock da PlayStation** è un requisito da considerare fin dall'inizio.

Punti da ricordare:

- PlayStation utilizza l'edizione **Bedrock** di Minecraft.
- Un giocatore PlayStation non installa direttamente plugin Java sul proprio dispositivo.
- I plugin vengono eseguiti lato server: la compatibilità dipende quindi dal software del server e dall'eventuale ponte tra Java e Bedrock.
- Se il server è Java, la soluzione normalmente richiede una configurazione di compatibilità Bedrock/Java, ad esempio un bridge come Geyser e, se necessario, Floodgate.
- Se il server è Bedrock nativo, i plugin Java non sono direttamente utilizzabili: serve una piattaforma server Bedrock compatibile con il tipo di estensioni scelto.
- Ogni funzionalità considerata completata deve essere verificata anche con un client Bedrock da PlayStation, non soltanto con Java Edition.
- Comandi, permessi, interfaccia, inventari, messaggi, eventi, redstone, entità e differenze di protocollo possono comportarsi diversamente tra Java e Bedrock.

### Decisione tecnica ancora da fissare

Prima di implementare il codice bisogna confermare quale scenario si usa:

- server Java con accesso Bedrock tramite Geyser/Floodgate;
- server Bedrock nativo con piattaforma di estensioni compatibile;
- altra configurazione già esistente.

Non va data per scontata una di queste opzioni senza conferma.

## Decisioni confermate

Queste sono le decisioni registrate finora:

- La repository GitHub del progetto è stata creata.
- Il README deve funzionare come memoria del progetto per le chat future.
- La situazione Bedrock da PlayStation deve essere ricordata e trattata come requisito di compatibilità.
- Il progetto deve avere una roadmap visibile e aggiornata.
- Le decisioni non confermate devono essere indicate come tali, senza inventare dettagli mancanti.

## Roadmap di lavoro

### Fase 0 — Definizione tecnica

- [ ] Confermare versione di Minecraft.
- [ ] Confermare se il server è Java, Bedrock nativo o ibrido.
- [ ] Confermare software/server host e accesso disponibile.
- [ ] Confermare se il cross-play PlayStation è già attivo.
- [ ] Elencare i plugin o le funzionalità richieste.
- [ ] Stabilire priorità e criteri di completamento.

### Fase 1 — Struttura del progetto

- [ ] Scegliere piattaforma e API di sviluppo.
- [ ] Definire struttura delle cartelle.
- [ ] Definire convenzioni per configurazioni, permessi, messaggi e versioni.
- [ ] Preparare il primo progetto compilabile.
- [ ] Aggiungere istruzioni di build e installazione.

### Fase 2 — Primo MVP

- [ ] Scegliere una singola funzionalità prioritaria.
- [ ] Implementare una prima versione minima.
- [ ] Aggiungere configurazione e permessi.
- [ ] Testare su Java, se previsto.
- [ ] Testare con Bedrock da PlayStation, se previsto.
- [ ] Correggere le differenze di comportamento.

### Fase 3 — Stabilizzazione

- [ ] Gestire errori e casi limite.
- [ ] Verificare compatibilità con la versione Minecraft scelta.
- [ ] Documentare comandi, permessi e configurazione.
- [ ] Separare chiaramente ciò che funziona su Java e ciò che funziona su Bedrock.
- [ ] Preparare changelog e versionamento.

### Fase 4 — Rilascio

- [ ] Definire una release installabile.
- [ ] Scrivere la procedura di aggiornamento e rollback.
- [ ] Verificare che non siano presenti segreti o credenziali nella repository.
- [ ] Pubblicare documentazione finale.
- [ ] Registrare nel README la versione rilasciata e i test superati.

## Registro delle funzionalità approvate

Questa tabella va aggiornata ogni volta che viene approvata una nuova funzione.

| Funzionalità | Descrizione | Piattaforma | Priorità | Stato |
|---|---|---|---|---|
| Da definire | Nessuna funzionalità specifica è ancora registrata nella repository | Da definire | Da definire | In attesa |

## Decisioni ancora aperte

- Qual è la versione esatta di Minecraft?
- Quale software server viene utilizzato?
- Il server è già raggiungibile da PlayStation Bedrock?
- È previsto il cross-play Java/Bedrock?
- Qual è il primo plugin da sviluppare?
- Quali funzionalità sono già state approvate e con quale priorità?
- La repository deve rimanere pubblica?
- Come devono essere gestiti build, test e distribuzione?

## Regole per le chat future

Quando si riprende il progetto:

1. leggere prima questo README;
2. non ripetere decisioni già registrate;
3. distinguere sempre tra **confermato**, **in corso** e **da decidere**;
4. aggiornare questo README quando cambia lo stato del progetto;
5. per ogni funzionalità, considerare esplicitamente il comportamento di un giocatore Bedrock da PlayStation;
6. non inserire credenziali, token, IP privati o dati sensibili nella repository.

## Cronologia

- **2026-12-26:** repository verificata; README trasformato in memoria operativa con stato iniziale, vincoli Bedrock/PlayStation, roadmap e registro delle decisioni.
