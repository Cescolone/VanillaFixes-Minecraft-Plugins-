# VanillaFixes-Minecraft-Plugins-

Repository di lavoro per la progettazione e lo sviluppo di plugin e soluzioni personalizzate per Minecraft.

Questo README è la **memoria operativa del progetto**: ogni nuova chat deve leggerlo prima di proporre modifiche, così da ripartire dallo stato corretto senza perdere decisioni, vincoli e attività già completate.

## Stato attuale

- **Repository:** `Cescolone/VanillaFixes-Minecraft-Plugins-`
- **Branch principale:** `main`
- **Versione Minecraft:** **26.3**
- **Software server:** **Paper/Spigot**
- **Compatibilità Bedrock:** plugin **Geyser** installato
- **Client Bedrock prioritario:** giocatori da **PlayStation**
- **Stato del progetto:** avvio / pianificazione dei primi plugin
- **Codice dei plugin:** non ancora implementato
- **Ultimo passo completato:** repository creata e README impostato come documento di riferimento
- **Prossimo obiettivo:** analizzare l'elenco completo dei plugin e iniziare da quelli più semplici e veloci da realizzare

## Obiettivo del progetto

Creare plugin e funzionalità che migliorino o correggano l'esperienza vanilla di Minecraft, mantenendo il comportamento semplice, stabile e compatibile con i giocatori Java e Bedrock.

Le funzionalità devono essere aggiunte al registro del README quando vengono confermate, con:

1. descrizione del problema;
2. comportamento desiderato;
3. piattaforma interessata;
4. dipendenze;
5. priorità;
6. stato di sviluppo e test.

## Configurazione confermata

Lo scenario di riferimento è:

- server Minecraft **Paper/Spigot**;
- versione Minecraft **26.3**;
- plugin **Geyser** installato per permettere l'accesso ai giocatori Bedrock;
- supporto prioritario per Minecraft Bedrock giocato da **PlayStation**.

Il fatto che Geyser sia installato va considerato in ogni scelta tecnica. Floodgate o altri componenti aggiuntivi non vengono considerati presenti finché non vengono confermati esplicitamente.

## Vincolo importante: Minecraft Bedrock da PlayStation

Il supporto ai giocatori PlayStation è un requisito di compatibilità, non un'aggiunta facoltativa.

Punti da ricordare:

- PlayStation utilizza l'edizione **Bedrock** di Minecraft.
- Il giocatore PlayStation non installa direttamente plugin Java sul proprio dispositivo.
- I plugin vengono eseguiti lato server.
- In questo progetto il client Bedrock entra nel server Paper/Spigot tramite Geyser.
- Ogni funzionalità considerata completata deve essere verificata anche con un client Bedrock da PlayStation, non soltanto con Java Edition.
- Comandi, permessi, messaggi, interfacce, inventari, eventi, redstone, entità e differenze di protocollo possono comportarsi diversamente tra Java e Bedrock.
- Se una funzione non è compatibile con Bedrock, deve essere indicato chiaramente nel registro e nella documentazione del plugin.

## Strategia di sviluppo approvata

Non si parte necessariamente dal plugin più importante o più complesso.

Il metodo concordato è:

1. recuperare e registrare la lista completa dei plugin desiderati;
2. analizzarla tutta;
3. stimare per ogni plugin difficoltà, dipendenze, rischi e compatibilità Bedrock;
4. ordinare i plugin dal più semplice e veloce al più complesso;
5. sviluppare prima i primi MVP a basso rischio;
6. usare ciò che impariamo dai primi plugin per affrontare quelli più grandi.

### Criteri per scegliere i primi plugin

Vanno favoriti i plugin che:

- usano API standard Paper/Spigot;
- non richiedono NMS o modifiche profonde al server;
- hanno poche dipendenze;
- richiedono una configurazione semplice;
- hanno comandi o eventi facili da testare;
- sono compatibili con Geyser e con Bedrock da PlayStation;
- possono essere completati e testati rapidamente.

## Elenco completo dei plugin

La lista completa deve essere riportata qui prima di stabilire l'ordine definitivo di sviluppo.

| Ordine | Plugin / funzione | Descrizione | Difficoltà | Dipendenze | Compatibilità Bedrock | Stato |
|---|---|---|---|---|---|---|
| - | Da inserire | Elenco completo ancora da registrare nella repository | - | - | Da valutare | In attesa |

Quando la lista sarà disponibile, ogni voce dovrà essere classificata come:

- **Facile:** API standard, poche dipendenze, test rapido;
- **Media:** più configurazione, persistenza o interazioni;
- **Difficile:** NMS, protocolli, mondi complessi, performance o forte dipendenza da altri plugin.

## Decisioni confermate

- La repository GitHub del progetto è stata creata.
- Il README deve funzionare come memoria del progetto per le chat future.
- La versione di Minecraft di riferimento è **26.3**.
- Il server di riferimento è **Paper/Spigot**.
- **Geyser** è installato per la compatibilità con i giocatori Bedrock.
- I giocatori Bedrock da **PlayStation** devono essere considerati nei test e nelle decisioni tecniche.
- Prima di sviluppare bisogna guardare l'intera lista dei plugin.
- Si parte dai plugin più semplici e veloci da realizzare.
- La roadmap deve restare visibile e aggiornata.
- Le decisioni non confermate devono essere indicate come tali, senza inventare dettagli mancanti.

## Roadmap di lavoro

### Fase 0 — Configurazione e inventario

- [x] Confermare versione di Minecraft: 26.3.
- [x] Confermare software server: Paper/Spigot.
- [x] Confermare presenza di Geyser.
- [x] Confermare il requisito Bedrock da PlayStation.
- [ ] Registrare nella repository la lista completa dei plugin.
- [ ] Classificare ogni plugin per difficoltà, dipendenze e rischio.
- [ ] Stabilire i criteri di completamento e test.

### Fase 1 — Struttura del progetto

- [ ] Scegliere la struttura delle cartelle.
- [ ] Definire convenzioni per configurazioni, permessi, messaggi e versioni.
- [ ] Preparare il primo progetto compilabile.
- [ ] Aggiungere istruzioni di build e installazione.
- [ ] Decidere se usare un progetto separato per ogni plugin o un progetto multi-plugin.

### Fase 2 — Plugin facili / primi MVP

- [ ] Selezionare il primo plugin dalla classifica di semplicità.
- [ ] Implementare una prima versione minima.
- [ ] Aggiungere configurazione e permessi, se necessari.
- [ ] Testare su Java.
- [ ] Testare con Bedrock da PlayStation tramite Geyser.
- [ ] Aggiornare README e documentazione del plugin.
- [ ] Passare al plugin successivo solo dopo aver registrato il risultato.

### Fase 3 — Plugin medi e stabilizzazione

- [ ] Gestire errori e casi limite.
- [ ] Verificare compatibilità con Minecraft 26.3.
- [ ] Documentare comandi, permessi e configurazione.
- [ ] Separare chiaramente ciò che funziona su Java e ciò che funziona su Bedrock.
- [ ] Controllare performance e conflitti tra plugin.
- [ ] Preparare changelog e versionamento.

### Fase 4 — Plugin complessi e rilascio

- [ ] Affrontare i plugin con più dipendenze o logica avanzata.
- [ ] Verificare eventuali necessità di API aggiuntive o NMS.
- [ ] Definire una release installabile.
- [ ] Scrivere la procedura di aggiornamento e rollback.
- [ ] Verificare che non siano presenti segreti o credenziali nella repository.
- [ ] Registrare nel README la versione rilasciata e i test superati.

## Registro delle funzionalità approvate

Questa tabella va aggiornata ogni volta che viene approvata una nuova funzione.

| Funzionalità | Descrizione | Piattaforma | Priorità | Stato |
|---|---|---|---|---|
| Da definire | Le funzionalità della lista completa devono ancora essere riportate qui | Paper/Spigot + Geyser | Da stabilire | In attesa |

## Decisioni ancora aperte

- Qual è l'elenco completo dei plugin da realizzare?
- Quale plugin deve essere il primo dopo la classificazione?
- Qual è la build precisa di Paper/Spigot usata sul server?
- Geyser è configurato e già verificato con una PlayStation?
- È installato anche Floodgate?
- Quali comandi, permessi e convenzioni devono essere standard per tutti i plugin?
- Si preferisce un progetto separato per plugin o un unico progetto multi-plugin?
- La repository deve rimanere pubblica?
- Come devono essere gestiti build, test e distribuzione?

## Regole per le chat future

Quando si riprende il progetto:

1. leggere prima questo README;
2. non ripetere decisioni già registrate;
3. distinguere sempre tra **confermato**, **in corso** e **da decidere**;
4. aggiornare questo README dopo ogni aggiunta, modifica o decisione;
5. prima di iniziare un plugin, controllare la sua posizione nella classifica di semplicità;
6. considerare esplicitamente il comportamento di un giocatore Bedrock da PlayStation;
7. non inserire credenziali, token, IP privati o dati sensibili nella repository.

## Cronologia

- **2026-12-26:** repository verificata; README trasformato in memoria operativa con stato iniziale, vincoli Bedrock/PlayStation, roadmap e registro delle decisioni.
- **2026-12-26:** registrati Minecraft 26.3, server Paper/Spigot, Geyser installato e strategia di sviluppare prima i plugin più semplici dopo l'analisi della lista completa.
