# VanillaFixes-Minecraft-Plugins-

Repository di lavoro per la progettazione e lo sviluppo di plugin e soluzioni personalizzate per Minecraft.

Questo README è la **memoria operativa del progetto**: ogni nuova chat deve leggerlo prima di proporre modifiche, così da ripartire dallo stato corretto senza perdere decisioni, vincoli e attività già completate.

## Stato attuale

- **Repository:** Cescolone/VanillaFixes-Minecraft-Plugins-
- **Branch principale:** main
- **Versione Minecraft:** **26.3**
- **Software server:** **Paper/Spigot**
- **Compatibilità Bedrock:** plugin **Geyser** installato
- **Client Bedrock prioritario:** giocatori da **PlayStation**
- **Stato del progetto:** cinque MVP implementati, build verificata
- **Codice dei plugin:** base VanillaFixes + ricette Vanilla Plus + Campfire Rest + Goat Horn + porte/cancelli + Bundle intelligente
- **Prossimo obiettivo:** implementare Leash Recovery, poi completare i test aggregati

## Obiettivo del progetto

Creare plugin e funzionalità che migliorino o correggano l'esperienza vanilla di Minecraft, mantenendo il comportamento semplice, stabile e compatibile con i giocatori Java e Bedrock.

Ogni funzionalità deve essere documentata con:

1. descrizione del problema;
2. comportamento desiderato;
3. piattaforma interessata;
4. dipendenze;
5. priorità;
6. stato di sviluppo;
7. risultati dei test Java e Bedrock.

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

La lista completa è stata definita e approvata. Il progetto deve procedere così:

1. mantenere tutto il backlog nel README;
2. analizzare ogni funzione per difficoltà, dipendenze, rischi e compatibilità Bedrock;
3. ordinare i lavori dal più semplice e veloce al più complesso;
4. sviluppare prima i primi MVP a basso rischio;
5. testare ogni funzione su Java e, quando applicabile, da PlayStation Bedrock tramite Geyser;
6. aggiornare README e documentazione dopo ogni aggiunta, modifica o decisione.

### Criteri per scegliere i primi plugin

Vanno favoriti i plugin che:

- usano API standard Paper/Spigot;
- non richiedono NMS o modifiche profonde al server;
- hanno poche dipendenze;
- richiedono una configurazione semplice;
- hanno comandi o eventi facili da testare;
- sono compatibili con Geyser e con Bedrock da PlayStation;
- possono essere completati e testati rapidamente.

## Backlog approvato

Tutte le funzioni elencate qui sotto fanno parte del progetto.

### Vanilla Fixes

1. **Universal Better Towing** – qualsiasi mob cavalcabile controllato da un giocatore può trainare barche e chest boat con passeggeri.
2. **Pet Boarding** – animali addomesticati che salgono automaticamente su barche e carrelli.
3. **Leash Persistence** – i guinzagli restano collegati dopo logout, riavvii e caricamento dei chunk.
4. **Leash Recovery** – se un guinzaglio si spezza, torna nell'inventario.
5. **Boat Stability** – riduzione di desync, blocchi ed espulsioni casuali dalle barche.
6. **Mount Sync** – cavalcature, veicoli e passeggeri restano sincronizzati.
7. **Portal Convoy** – veicoli, passeggeri, cavalcature e mob legati attraversano insieme i portali.
8. **Minecart Coupling** – collegamento di più carrelli con una catena.
9. **Leash Chain Physics** – più entità legate si muovono come una carovana.
10. **Dual Mount** – due giocatori possono stare sulla stessa cavalcatura.
11. **Whistle & Recall** – il fischio richiama animali addomesticati e l'ultima cavalcatura usata.
12. **Campfire Rest** – vicino a un falò acceso si ottiene un leggero effetto Comfort con lenta rigenerazione.
13. **Real Wagon** – cavalcature che trainano carri con casse, passeggeri e animali collegati. La base sarà una chest boat o un minecart per garantire il crossplay; il modello estetico potrà essere aggiunto dopo.

### Village Guards

- **Village Guards** – villager armati che difendono il villaggio, mantenendo professione e commerci.
- **Village Alarm** – la campana raduna le guardie e attiva la difesa.
- **Guard Formations** – le guardie assumono posizioni, pattugliano e proteggono gli ingressi.
- **Weapon Handoff** – i giocatori possono consegnare alle guardie qualsiasi arma supportata, modificandone il ruolo.
- **Player Villages** – campana e stendardo permettono di creare un insediamento riconosciuto dal sistema.
- **Village Caravans** – villager, guardie, animali e carri viaggiano tra villaggi.
- **Guard Transformations** – una guardia zombificata e poi curata mantiene ruolo, equipaggiamento e appartenenza.

### Natural Custom Mobs

- **Lupo Alfa** – lupo raro, circa il 20% più grande, più resistente e capobranco.
- **Mob Nests & Territories** – tane e nidi naturali con mob che difendono il territorio e reagiscono insieme.

### Vanilla Plus — Pozioni

- **Pozione della Fretta**
- **Pozione dell'Isolamento**
- **Pozione del Silenzio**
- **Pozione della Fortuna migliorata**

Gli effetti precisi e i bilanciamenti delle pozioni saranno definiti nella scheda tecnica di ciascuna funzione prima dell'implementazione.

### Vanilla Plus — Ricette e blocchi

- Ricetta per le **selle**.
- Ricetta per le **name tag**.
- Ricetta per le armature in **chainmail**.
- Ricetta per le **armature dei cavalli**.
- Utilità completa per il **fletching table**.

### Vanilla Plus — Piccole migliorie

- **Doppie porte e cancelli sincronizzati**.
- **Bundle intelligente** – raccoglie solo oggetti dello stesso tipo già presenti nel bundle.
- **Goat Horn di gruppo** – il segnale viene ricevuto solo dai giocatori entro un raggio configurabile.

## Elementi esclusi

Restano esplicitamente esclusi dal progetto:

- **Pozione del Magnetismo**;
- **trapdoor sincronizzate**;
- **Vanilla Encounters**;
- **Riparazione di oggetti incantati tramite smithing table**, perché la riparazione va già gestita dall'incudine vanilla.

Non vanno reintrodotti nel backlog senza una nuova decisione esplicita.

## Primo ordine tecnico consigliato

Questo è un ordine iniziale basato sulla semplicità tecnica, non sostituisce le decisioni funzionali ancora da definire.

### Primo gruppo — MVP rapidi

1. Ricetta per le selle.
2. Ricetta per le name tag.
3. Ricetta per le armature in chainmail.
4. Ricetta per le armature dei cavalli.
5. Campfire Rest.
6. Goat Horn di gruppo.
7. Doppie porte e cancelli sincronizzati.
8. Pozioni custom, dopo aver definito gli effetti.
9. Bundle intelligente.

### Secondo gruppo — Logica intermedia

2. Leash Recovery.
3. Whistle & Recall.
4. Pet Boarding.
5. Utilità completa per il fletching table.
6. Leash Persistence.
7. Universal Better Towing.

### Terzo gruppo — Sistemi di sincronizzazione

1. Boat Stability.
2. Mount Sync.
3. Portal Convoy.
4. Minecart Coupling.
5. Leash Chain Physics.
6. Dual Mount.
7. Real Wagon.

### Quarto gruppo — Sistemi complessi

1. Lupo Alfa.
2. Mob Nests & Territories.
3. Village Guards.
4. Village Alarm.
5. Guard Formations.
6. Weapon Handoff.
7. Player Villages.
8. Village Caravans.
9. Guard Transformations.

L'ordine potrà cambiare dopo i primi test, soprattutto per le funzioni che interagiscono con Geyser, passeggeri, veicoli e portali.

## Primo MVP implementato — Ricette Vanilla Plus

È stata implementata la prima base del plugin VanillaFixes con registrazione configurabile di ricette Paper/Spigot.

### Ricette incluse nella configurazione iniziale

- sella;
- name tag;
- elmo, corazza, gambali e stivali in chainmail;
- armatura per cavallo in pelle, ferro, oro e diamante.

Le ricette sono disattivabili e modificabili in `src/main/resources/config.yml`. I pattern scelti sono una prima configurazione tecnica: vanno verificati e, se necessario, bilanciati prima del rilascio definitivo.

### File aggiunti

- `build.gradle.kts` e `settings.gradle.kts`: progetto Gradle con Paper API 26.3 e Java 25;
- `src/main/resources/plugin.yml`: manifest del plugin;
- `src/main/resources/config.yml`: ricette configurabili;
- `src/main/java/me/cescolone/vanillafixes/VanillaFixesPlugin.java`: registrazione delle ricette;
- `.github/workflows/build.yml`: build automatica a ogni push e pull request, con pubblicazione del JAR.

### Stato del primo MVP

- **Codice:** implementato.
- **Configurazione:** implementata.
- **Build automatica:** ultimo run riuscito; codice compilato con Paper 26.3 e Java 25; JAR pubblicato e verificato come artifact.
- **Test su server Paper 26.3:** da eseguire.
- **Test Java:** da eseguire.
- **Test Bedrock da PlayStation tramite Geyser:** da eseguire.

## Secondo MVP implementato — Campfire Rest

Campfire Rest è stato aggiunto al plugin come task sincronizzato sul server.

Comportamento attuale:

- rileva i campfire accesi entro un raggio configurabile;
- può includere anche i soul campfire;
- applica una rigenerazione lenta come effetto Comfort;
- non sostituisce un effetto di rigenerazione più forte o già più duraturo;
- esegue il controllo ogni 40 tick per impostazione predefinita;
- mantiene il codice compatibile con le API standard Paper/Spigot.

Parametri configurabili in `src/main/resources/config.yml`:

- `radius: 5.0`;
- `scan-period-ticks: 40`;
- `effect-duration-ticks: 80`;
- `regeneration-amplifier: 0`;
- `include-soul-campfire: true`.

Stato:

- **Codice:** implementato.
- **Configurazione:** implementata.
- **Build:** verificata con successo sul commit rinforzato; JAR disponibile come artifact.
- **Test Java:** da eseguire.
- **Test Bedrock da PlayStation tramite Geyser:** da eseguire.

## Stabilizzazione dei primi MVP

Prima di passare a nuove funzionalità, i primi MVP sono stati rinforzati:

- aggiunto il comando `/vanillafixes reload`;
- aggiunto il permesso `vanillafixes.admin`;
- le ricette registrate vengono rimosse e ricreate correttamente al reload;
- shape, ingredienti, materiali e quantità vengono validati;
- Campfire Rest evita di scansionare chunk non caricati;
- il task Campfire Rest viene fermato e riavviato correttamente al reload;
- aggiunta la checklist operativa in `TESTING.md`.

Questa stabilizzazione non sostituisce il test sul server reale: il completamento richiede ancora la verifica Java e PlayStation Bedrock tramite Geyser.

## Terzo MVP implementato — Goat Horn di gruppo

Goat Horn di gruppo è stato aggiunto come listener server-side.

Comportamento attuale:

- intercetta l'uso del Goat Horn;
- mantiene la variante sonora presente nell'oggetto;
- invia il suono solo ai giocatori dello stesso mondo entro il raggio configurato;
- applica un cooldown configurabile;
- evita che il suono vanilla venga riprodotto oltre il gruppo;
- si ricarica con `/vanillafixes reload`.

Parametri configurabili in `src/main/resources/config.yml`:

- `radius: 32.0`;
- `volume: 2.0`;
- `pitch: 1.0`;
- `cooldown-ticks: 140`.

Stato:

- **Codice:** implementato.
- **Configurazione:** implementata.
- **Build:** verificata con successo sul nuovo commit; JAR disponibile come artifact.
- **Test Java:** da eseguire.
- **Test Bedrock da PlayStation tramite Geyser:** da eseguire.

## Quarto MVP implementato — Doppie porte e cancelli sincronizzati

È stato aggiunto un listener per sincronizzare porte e cancelli adiacenti dello stesso tipo.

Comportamento attuale:

- supporta tutte le porte e i fence gate presenti nei tag Paper;
- sincronizza solo blocchi dello stesso materiale;
- gestisce correttamente la parte superiore e inferiore delle porte;
- esegue la sincronizzazione dopo l'interazione del giocatore;
- non sincronizza trapdoor, come stabilito nelle esclusioni del progetto;
- si ricarica con `/vanillafixes reload`.

Parametro configurabile in `src/main/resources/config.yml`:

- `delay-ticks: 1`.

Stato:

- **Codice:** implementato.
- **Configurazione:** implementata.
- **Build:** verificata con successo sul nuovo commit; JAR disponibile come artifact.
- **Test Java:** da eseguire.
- **Test Bedrock da PlayStation tramite Geyser:** da eseguire.

## Quinto MVP implementato — Bundle intelligente

È stato aggiunto un controllo server-side per i bundle.

Comportamento attuale:

- se il bundle è vuoto, accetta normalmente gli oggetti;
- se contiene già un materiale, consente solo oggetti dello stesso materiale;
- blocca l'inserimento di materiali diversi senza rimuovere o perdere oggetti;
- mostra un messaggio configurabile al giocatore;
- si ricarica con `/vanillafixes reload`.

Parametri configurabili in `src/main/resources/config.yml`:

- `enabled: true`;
- `notify-player: true`;
- `message`.

Stato:

- **Codice:** implementato.
- **Configurazione:** implementata.
- **Build:** verificata con successo sul nuovo commit; JAR disponibile come artifact.
- **Test Java:** da eseguire.
- **Test Bedrock da PlayStation tramite Geyser:** da eseguire.

## Registro di sviluppo

| Funzionalità | Gruppo | Difficoltà iniziale | Java | Bedrock/PlayStation | Stato |
|---|---|---:|---|---|---|
| Ricette Vanilla Plus | 1 | Facile | Da testare | Da testare | Implementata e rinforzata, test da fare |\n| Campfire Rest | 1 | Facile | Da testare | Da testare | Implementata e rinforzata, test da fare |\n| Goat Horn di gruppo | 1 | Facile | Da testare | Da testare | Implementata, test da fare |\n| Doppie porte e cancelli | 1 | Facile | Da testare | Da testare | Implementata, test da fare |\n| Bundle intelligente | 1 | Facile | Da testare | Da testare | Implementata, test da fare |
| Campfire Rest | 1 | Facile | Da testare | Da testare | Pianificata |
| Goat Horn di gruppo | 1 | Facile | Da testare | Da testare | Pianificata |
| Doppie porte e cancelli | 1 | Facile | Da testare | Da testare | Pianificata |
| Build automatica Gradle | Struttura | Facile | Verificata | Non applicabile | Riuscita |\n| Resto del backlog approvato | 2–4 | Da classificare | Da testare | Da testare | Pianificato |

## Roadmap di lavoro

### Fase 0 — Configurazione e backlog

- [x] Confermare versione di Minecraft: 26.3.
- [x] Confermare software server: Paper/Spigot.
- [x] Confermare presenza di Geyser.
- [x] Confermare il requisito Bedrock da PlayStation.
- [x] Registrare la lista completa approvata.
- [x] Escludere esplicitamente Pozione del Magnetismo, trapdoor sincronizzate e Vanilla Encounters.
- [x] Creare un primo ordine tecnico basato sulla semplicità.
- [ ] Definire i criteri dettagliati di completamento e test per ogni funzione.

### Fase 1 — Struttura del progetto

- [x] Scegliere la struttura delle cartelle.
- [x] Definire le prime convenzioni per configurazioni, permessi, messaggi e versioni.
- [x] Preparare il primo progetto Gradle compilabile.
- [x] Aggiungere una build automatica GitHub Actions.
- [x] Pubblicare il JAR compilato come artifact.
- [ ] Aggiungere istruzioni complete di build e installazione.
- [ ] Decidere se usare un progetto separato per ogni plugin o un progetto multi-plugin.

### Fase 2 — Plugin facili / primi MVP

- [x] Selezionare il primo MVP dal primo gruppo: Ricette Vanilla Plus.
- [x] Implementare una prima versione minima: Ricette Vanilla Plus.
- [x] Aggiungere la configurazione delle ricette.
- [x] Implementare il secondo MVP del primo gruppo: Campfire Rest.
- [x] Aggiungere la configurazione di Campfire Rest.
- [x] Aggiungere ricarica configurazione, validazioni e checklist di test.
- [x] Implementare Goat Horn di gruppo con raggio e cooldown configurabili.
- [x] Implementare Doppie porte e cancelli sincronizzati.
- [x] Implementare Bundle intelligente.
- [x] Verificare la build automatica.
- [ ] Testare su Java.
- [ ] Testare con Bedrock da PlayStation tramite Geyser.
- [x] Aggiornare README e documentazione del plugin.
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

## Decisioni ancora aperte

- Quale sarà il primo MVP da implementare.
- La build precisa di Paper/Spigot usata sul server.
- Se è installato anche Floodgate.
- Gli effetti precisi e il bilanciamento delle nuove pozioni.
- Le specifiche dettagliate dell'utilità completa per il fletching table.
- I comandi, permessi e messaggi standard per tutti i plugin.
- Se usare un progetto separato per plugin o un unico progetto multi-plugin.
- Come devono essere gestiti build, test e distribuzione.

## Regole per le chat future

Quando si riprende il progetto:

1. leggere prima questo README;
2. non ripetere decisioni già registrate;
3. distinguere sempre tra **confermato**, **in corso** e **da decidere**;
4. aggiornare questo README dopo ogni aggiunta, modifica o decisione;
5. prima di iniziare un plugin, controllare la sua posizione nell'ordine tecnico;
6. considerare esplicitamente il comportamento di un giocatore Bedrock da PlayStation;
7. testare le funzioni di veicoli, passeggeri, guinzagli e portali su entrambe le edizioni quando applicabile;
8. non inserire credenziali, token, IP privati o dati sensibili nella repository.

## Cronologia

- **2026-12-26:** repository verificata; README trasformato in memoria operativa con stato iniziale, vincoli Bedrock/PlayStation, roadmap e registro delle decisioni.
- **2026-12-26:** registrati Minecraft 26.3, server Paper/Spigot, Geyser installato e strategia di sviluppare prima i plugin più semplici dopo l'analisi della lista completa.
- **2026-12-26:** inserito il backlog completo approvato di Vanilla Fixes, Village Guards, Natural Custom Mobs e Vanilla Plus; registrati gli elementi esclusi e il primo ordine tecnico consigliato.
- **2026-12-26:** creato il primo MVP Vanilla Plus con ricette configurabili, progetto Gradle Paper 26.3/Java 25 e workflow automatico di build.
- **2026-12-26:** corretto il primo errore CI causato dalla repository Paper dichiarata due volte in Gradle.
- **2026-12-26:** il primo run sul commit corretto ha compilato con successo; sistemati ordine dei repository Gradle e setup Java per ridurre errori transitori.
- **2026-12-26:** verificato con successo il run finale della build automatica sul progetto aggiornato.
- **2026-12-26:** configurata e verificata la pubblicazione automatica del JAR come artifact per i test sul server Paper.
- **2026-12-26:** implementato Campfire Rest come secondo MVP, con rilevamento configurabile dei falò accesi e rigenerazione lenta.
- **2026-12-26:** build di Campfire Rest riuscita e nuovo JAR pubblicato come artifact.
- **2026-12-26:** rinforzati i primi MVP con reload, validazioni, gestione pulita dei task e checklist di test Java/PlayStation.
- **2026-12-26:** build finale della versione rinforzata riuscita e nuovo JAR verificato come artifact.
- **2026-12-26:** implementato Goat Horn di gruppo con filtro per raggio, variante sonora e cooldown configurabili.
- **2026-12-26:** build finale di Goat Horn di gruppo riuscita e nuovo JAR verificato come artifact.
- **2026-12-26:** implementate Doppie porte e cancelli sincronizzati, con supporto alle porte a due metà.
- **2026-12-26:** build finale delle porte e dei cancelli riuscita e nuovo JAR verificato come artifact.
- **2026-12-26:** implementato Bundle intelligente con filtro per materiale, messaggio configurabile e protezione senza perdita di oggetti.
- **2026-12-26:** build finale del Bundle intelligente riuscita e nuovo JAR verificato come artifact.
- **2026-12-26:** rimossa dal backlog la riparazione tramite smithing table: gli oggetti incantati si riparano già con l'incudine vanilla.
