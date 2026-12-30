# VanillaFixes-Minecraft-Plugins-

Repository di lavoro per plugin e correzioni di qualità della vita per Minecraft.

Questo README è la memoria operativa del progetto: ogni nuova chat deve leggerlo prima di proporre modifiche. Va aggiornato dopo ogni aggiunta, modifica o decisione.

## Stato attuale

- Repository: Cescolone/VanillaFixes-Minecraft-Plugins-
- Branch principale: main
- Minecraft: 26.3
- Server: Paper/Spigot
- Compatibilità Bedrock: Geyser installato
- Client Bedrock prioritario: PlayStation
- Versione del plugin in sviluppo: 0.40.0
- Ultima build verificata: 0.40.0 riuscita nella run 468. Artifact: [VanillaFixes-1af22cebf92fbc272d868d47756e552aec01d214](https://api.github.com/repos/Cescolone/VanillaFixes-Minecraft-Plugins-/actions/artifacts/18176766695/zip)
- Stato: Scortecciatura tramite crafting, Termiche naturali per Elytra, Catene arrampicabili+, Allay Logistics Network, Dolphin Navigator, Bee Pollination, Bat Echolocation, Polar Bear Families, Bear Fishing Expedition, Stray Hunter Behavior, Phantom Roosts, Hoglin Herds, Wolf Armor Enchanting e Experience Bottle Plus sono implementati e pronti per il test pratico; Parrot Sentinella con messaggi chat è in 0.38.2; Vele e vento è in 0.39.0 come modulo sperimentale pronto al test; Grizzly Bears è implementato in versione 0.36.0 come modulo sperimentale disattivato di default; Happy Ghast Extra Seats, Happy Ghast Aerial Boat Passenger e Copper Golem Logistics+ sono implementati in 0.38.0, mentre Aurora con Benedizione dell’Aurora è in 0.38.1; Real Wagon completo è stato spostato tra i progetti ambiziosi/sperimentali
- Test Java e PlayStation: da eseguire nella fase di test aggregata
- Prossimo lavoro: verificare la build 0.40.0 e testare Catene arrampicabili+ su Java + PlayStation/Geyser, senza attivarla nel server principale prima della verifica

Il progetto sviluppa prima i plugin più semplici della lista approvata. Ogni plugin viene portato a una condizione completa e installabile prima di passare al successivo; i test pratici possono poi essere eseguiti insieme, come deciso.

## Vincolo Bedrock da PlayStation

PlayStation usa Minecraft Bedrock e non installa plugin Java localmente. Il plugin gira sul server Paper/Spigot e il client entra tramite Geyser.

Ogni funzionalità completata dovrà quindi essere verificata:

- da Java Edition;
- da Bedrock su PlayStation tramite Geyser;
- con attenzione a comandi, permessi, messaggi, inventari, interazioni, entità, veicoli e differenze di protocollo.

Floodgate o altri componenti non sono considerati presenti finché non vengono confermati.

## Strategia approvata

1. Conservare nel README tutto il backlog approvato.
2. Scegliere prima le funzioni semplici, con API Paper/Spigot standard.
3. Evitare NMS e dipendenze aggiuntive quando non servono.
4. Rendere ogni plugin configurabile e ricaricabile quando possibile.
5. Portare ogni implementazione a una build riuscita e pronta per il server.
6. Aggiornare README e checklist dopo ogni modifica.
7. Eseguire la campagna di test Java e PlayStation in modo aggregato quando il gruppo di plugin sarà pronto.

### Regola di generazione delle entità

Nessun giocatore normale deve poter creare mob o varianti tramite comandi. Durante il gameplay le entità devono essere incontrabili tramite generazione naturale o tramite un sistema automatico equivalente alla naturale generazione, limitato ai biomi configurati e con crescita/comportamenti coerenti con la vanilla. È ammesso un comando separato di test, riservato agli admin con permesso `vanillafixes.testing`, da usare solo su un server di prova: non è una meccanica di gioco e non deve essere concesso ai giocatori normali.

### Regola delle comunicazioni in-game

Quando un giocatore avvia un’azione con un mob, i messaggi di feedback devono arrivare solo al giocatore che l’ha avviata o al proprietario dell’entità coinvolta. Questo vale per chat, actionbar, titoli, avvisi di errore, conferme, cooldown e stati dell’azione: non devono diventare broadcast globali e non devono riempire la chat degli altri giocatori.

Suoni e particelle possono invece restare ambientali e visibili ai giocatori vicini quando fanno parte dell’effetto naturale dell’azione. Le eccezioni ai messaggi privati sono ammesse solo quando la funzione è esplicitamente di gruppo, come un segnale destinato ai membri dello stesso convoglio o gruppo; anche in quel caso il messaggio va limitato ai partecipanti effettivi, mai a tutto il server.

## Regola obbligatoria prima di proporre nuove funzioni

Prima di proporre, confermare o implementare qualsiasi funzione bisogna verificare che non esista già nella vanilla di Minecraft 26.3, sia Java sia Bedrock, considerando anche il comportamento tramite Paper e Geyser.

- Se una funzione esiste già nella vanilla, non va proposta come plugin.
- Se era già stata inserita nel progetto, va rimossa dal backlog, dal codice e dalla checklist.
- La verifica deve usare fonti ufficiali aggiornate e, quando necessario, documentazione Paper/Geyser.
- Solo le funzioni realmente mancanti o migliorabili rispetto alla vanilla possono entrare nel backlog.

## Backlog approvato

### Vanilla Fixes

1. Universal Better Towing — qualsiasi mob cavalcabile controllato da un giocatore può trainare barche e chest boat con passeggeri.
2. Leash Persistence — i guinzagli restano collegati dopo logout, riavvii e caricamento dei chunk.
3. Leash Recovery — se un guinzaglio si spezza, torna al giocatore o viene recuperato a terra.
5. Mount Sync — cavalcature, veicoli e passeggeri restano sincronizzati.
6. Portal Convoy — veicoli, passeggeri, cavalcature e mob legati attraversano insieme i portali.
7. Minecart Coupling — collegamento di più carrelli con una catena.
8. Leash Chain Physics — più entità legate si muovono come una carovana.
9. Dual Mount — due giocatori possono stare sulla stessa cavalcatura.
11. Campfire Rest — vicino a un falò acceso si ottiene un leggero effetto Comfort con lenta rigenerazione.
12. Real Wagon — carro vero separato da barche e chest boat: uno o due mob trainanti affiancati, scelti dal giocatore, due posti davanti (guidatore + passeggero), due posti posteriori su panche contrapposte (uno di fronte all’altro), quattro posti totali, due casse grandi e una carovana opzionale di animali collegati dietro. Richiederà un modello Java, un resource pack Bedrock e una mappatura Geyser per il crossplay; è classificato tra i progetti ambiziosi/sperimentali.

### Attività Vanilla Profonde — approvate

Questa area raccoglie attività costruite usando blocchi, oggetti ed entità vanilla già presenti. Non aggiunge ancora nuovi oggetti o modelli e dovrà essere verificata per la compatibilità Java/Bedrock tramite Geyser prima dell’implementazione.

- **Tiro con l’arco** — attività basata su fletching table e target block, con bersagli, punteggi e ricompense vanilla configurabili.
- **Addestramento delle guardie** — aree di allenamento per le guardie di Village Guards, con bersagli, ruoli e prove pratiche.
- **Gare con cavalli e carri** — percorsi, checkpoint, tempi e classifiche per cavalcature e Real Wagon.
- **Percorsi di esplorazione con mappe** — itinerari e obiettivi collegati a cartography table, mappe, banner e strutture vanilla.
- **Fiere e mercati temporanei** — eventi periodici nei villaggi con bancarelle, scambi e ricompense basati su oggetti vanilla.

Questi moduli sono approvati come direzione di sviluppo, ma non sono ancora implementati né pronti al test.

### Nuove direzioni approvate — Costruzione, veicoli e crossplay

Queste idee sono approvate come nuove direzioni del progetto. Non sono ancora implementate né pronte al test e dovranno essere verificate contro la vanilla 26.3 e la compatibilità Java + Bedrock tramite Geyser prima dello sviluppo.

#### Gameplay e veicoli

- **Canali e chiuse navigabili** — canali costruiti dai giocatori con porte e livelli d’acqua; le barche possono essere sollevate o abbassate tra due quote tramite chiuse funzionanti.
- **Ormeggi e ancore** — barche e chest boat possono essere fissate a moli, pali o catene; restano ferme dopo riavvio e caricamento dei chunk e possono essere sganciate o recuperate.
- **Stazioni di carico per Real Wagon** — banchine fisiche con casse, hopper e punti di attracco; il carro si allinea, carica/scarica e può collegarsi al sistema di convogli e animali trainanti.

#### Costruzione avanzata

- **Build Suite completa** — estensione della ricerca sulle vertical slabs con quarter-block, angoli, colonne, travi e mezze pareti orientabili.
- La suite dovrà usare forme e materiali coerenti con la vanilla, mantenere collisioni e selezione corrette e prevedere una rappresentazione Java e Bedrock separata quando necessaria.

#### Miglioramenti mob esistenti

Questi moduli migliorano mob vanilla già presenti senza creare nuove entità, nuovi modelli o statistiche artificiali. Sono approvati come backlog, ma non ancora implementati né pronti al test.

- **Dolphin Navigator** — quando più giocatori viaggiano insieme in barca o convoglio, il delfino sceglie un giocatore valido del gruppo, gli gira attorno per confermare il leader e poi conduce l’intero gruppo verso la zona-obiettivo configurata dal server più vicina, segnalando la direzione con salti.
- **Bee Pollination** — le api riconoscono campi e giardini costruiti dai giocatori, distribuiscono il polline tra fiori e coltivazioni e, dopo una visita con polline, accelerano la crescita dei raccolti e dei sapling vicini oltre al normale comportamento vanilla.

Tutti i moduli dovranno usare comportamenti server-side, particelle, suoni e interazioni vanilla, così da restare compatibili con Java e Bedrock su PlayStation tramite Geyser.

#### Specifiche approvate — Dolphin, Bee, Bat, Polar Bear, Stray, Phantom, Hoglin e Parrot


- **Dolphin Navigator:** implementazione pronta al test. Il comando `/vanillafixes dolphin-destination set <nome>` registra una zona-obiettivo nella posizione dell’admin. Quando un giocatore interagisce con un delfino usando merluzzo o salmone crudo, il sistema raccoglie il gruppo vicino, sceglie il giocatore più vicino al delfino come leader, gli gira attorno e poi guida il delfino verso la destinazione configurata più vicina nello stesso mondo. Il gruppo riceve segnali direzionali server-side.
- **Bee Pollination:** implementazione pronta al test. Quando un’ape torna con polline, cerca coltivazioni e sapling vicini e applica un impulso di crescita limitato. Il bonus usa cooldown e numero massimo di bersagli per viaggio, non crea bonemeal e non forza la crescita istantanea degli alberi.
- **Bat Echolocation:** implementazione pronta al test. Il pipistrello attivo segnala con particelle vanilla DUST colorate: blu = grotta o grande cavità, verde = uscita naturale o superficie raggiungibile, viola = mineshaft o stronghold sotterraneo. Il segnale appare vicino al pipistrello e sul punto rilevato, con suono e actionbar; non mostra minerali, non usa resource pack ed è pensato per essere visibile anche su Bedrock/PlayStation.
- **Polar Bear Families:** implementazione pronta al test. Gli adulti possono essere addomesticati con tre pesci crudi configurabili; il proprietario può montarli direttamente a mano vuota e guidarli con WASD/salto. A terra usano la velocità normale configurata; in acqua ricevono un bonus configurabile predefinito del 20%. Dual Mount consente un secondo giocatore come passeggero, mentre il proprietario resta l’unico controllore. Gli orsi selvatici cacciano salmoni, mantengono vicini gli adulti ai cuccioli e reagiscono agli attacchi alla famiglia; non usa resource pack.
- **Bear Fishing Expedition — versione 0.37.1, pronta al test:** un orso polare o grizzly adulto addomesticato riceve l’ordine con **Shift + click destro** usando merluzzo crudo o salmone crudo, senza conflitto con il click normale per addomesticamento/love mode. Il giocatore deve stare entro **12 blocchi** dall’orso. L’orso cerca acqua entro **24 blocchi orizzontali** e **8 verticali**, verifica un percorso valido e consuma il pesce solo quando la spedizione può partire davvero. Se non trova acqua o il percorso fallisce, il pesce non viene consumato; se il percorso si blocca entro 60 secondi, la spedizione viene annullata e il pesce viene restituito. Quando arriva in acqua, attende 25 secondi, effettua tre estrazioni dalle loot table vanilla della pesca e torna dal proprietario. Ogni estrazione può produrre pesce, junk o treasure come nella pesca vanilla; il treasure è possibile solo in condizioni equivalenti all’open water. Al ritorno lascia i tre risultati a terra vicino al proprietario, anche se alcuni risultati sono uguali. Nessun loot custom, GUI, comando o resource pack; il cooldown predefinito è di **2 minuti**. Il percorso è server-side e il test Bedrock/PlayStation tramite Geyser è obbligatorio.
- **Stray Hunter Behavior:** implementazione pronta al test. Nei biomi freddi gli Stray scelgono bersagli a distanza configurabile, condividono il bersaglio con il branco e ricevono un bonus di movimento; il comportamento non sostituisce né duplica le frecce di lentezza vanilla.
- **Phantom Roosts:** implementazione pronta al test. Un admin può posizionare un falò delle anime visibile su una torre o rovina con `/vanillafixes phantom-roost set <nome>`; i phantom restano associati all’area e, rompendo il marker, il roost viene neutralizzato e la generazione naturale viene soppressa temporaneamente.
- **Hoglin Herds:** implementazione pronta al test. Nelle Crimson Forest il branco sceglie un capobranco, condivide i bersagli e mantiene la formazione; se rileva warped fungus, portali o respawn anchor, coordina la fuga dell’intero branco senza duplicare la fuga individuale vanilla.
- **Parrot Sentinella:** implementazione in versione 0.38.2. Un pappagallo addomesticato sulla spalla sorveglia il proprietario; un pappagallo seduto sorveglia la propria posizione; un pappagallo libero mantiene il comportamento vanilla. Le minacce vengono segnalate con particelle DUST colorate: Creeper verde brillante, minacce a distanza gialle, acquatiche blu, volanti viola, Nether arancioni e melee rosse. Un Creeper alle spalle entro 12 blocchi, con linea libera e in avvicinamento/target, attiva un allarme speciale con particelle verdi più intense, suono `ENTITY_CREEPER_PRIMED` più forte, actionbar privata e una frase casuale in chat. Le cinque frasi predefinite sono: “Creeper alle spalle!”, “SSSS… quello verde è troppo vicino!”, “Girati, esplosivo dietro di te!”, “BOOM? Io non resterei qui!” e “Attenzione: faccia verde sospetta in avvicinamento!”. Il messaggio usa il nome della targhetta del pappagallo, se presente, e arriva solo al proprietario e ai giocatori entro 32 blocchi. Cooldown, raggio, formato e lista frasi sono configurabili; nessun broadcast globale, GUI, oggetto custom o resource pack. È progettato per Java e Bedrock su PlayStation tramite Geyser.
- **Wolf Armor Enchanting:** implementazione in versione 0.34.0, build riuscita nella run 339. La Wolf Armor vanilla può essere inserita nella normale enchanting table e ricevere offerte server-side usando esclusivamente incantesimi vanilla sensati: Protection, Fire Protection, Blast Protection, Thorns, Unbreaking, Mending, Binding Curse e Vanishing Curse. La normale incudine accetta libri incantati e trasferisce gli stessi incantesimi, rispettando conflitti e livelli vanilla. Projectile Protection e gli incantesimi da elmo, stivali o altri oggetti vengono esclusi perché non aggiungono un beneficio utile a questa armatura. Fire/Blast Protection mantengono i loro effetti secondari vanilla; Mending mantiene il comportamento vanilla e non ripara automaticamente l’armatura mentre è indossata dal lupo. GUI, oggetto, modello, resource pack e incantesimi custom non vengono aggiunti. Il modulo è server-side, configurabile e pensato per Java e Bedrock su PlayStation tramite Geyser; il test pratico è ancora da eseguire.
- **Horse Armor Enchanting + Salto/Jump:** specifica approvata ma non ancora implementata. Le armature dei cavalli entrano nella normale enchanting table e nell’incudine con `Protection`, `Fire Protection`, `Blast Protection`, `Projectile Protection` e `Thorns`; gli incantesimi privi di effetto coerente vengono esclusi e la protezione vale per il cavallo. L’incantesimo custom **Salto/Jump** è esclusivo dell’armatura equipaggiata dai cavalli compatibili, ha tre livelli e aggiunge rispettivamente il 10%, 20% o 30% alla forza di salto naturale. Si ottiene dalla table, si combina nell’incudine fino al livello III e non modifica velocità o salute. Il cavallo mantiene il normale danno da caduta: Salto non dà immunità e l’altezza extra può renderlo più rischioso. Nessun custom item, GUI o resource pack; la resa del nome/livello e l’interazione su Bedrock/PlayStation devono essere testate prima della build definitiva.
- **Experience Bottle Plus:** implementazione in versione 0.35.0, build riuscita nella run 346. La Bottle o’ Enchanting resta completamente vanilla: stesso oggetto, stessa traiettoria, stesse particelle e normali sfere XP. Quando esplode, il server assegna casualmente **16–32 XP** invece dei 3–11 vanilla. Il trade del chierico non viene modificato, quindi il bilanciamento economico resta quello già presente nel server. Il valore minimo e massimo sono configurabili, la modifica è server-side e compatibile con Java e Bedrock su PlayStation tramite Geyser; il test pratico è ancora da eseguire.
- **Grizzly Bears — sperimentale PlayStation-first:** implementazione base in versione 0.36.0, build riuscita nella run 368. Sul server ogni grizzly è una normale entità `POLAR_BEAR` con un tag persistente, quindi conserva hitbox, AI di base, famiglia, cuccioli, aggressività e compatibilità Paper. Durante il gameplay gli adulti e i cuccioli compaiono automaticamente nei biomi `TAIGA`, `OLD_GROWTH_PINE_TAIGA`, `OLD_GROWTH_SPRUCE_TAIGA` e `SNOWY_TAIGA`; frequenza e biomi sono configurabili e i cuccioli crescono normalmente. Da selvatico il grizzly mantiene il comportamento dell’orso polare: può attaccare i giocatori che si avvicinano, con particolare pericolosità quando protegge un cucciolo. Dopo l’addomesticamento il proprietario sale direttamente a mano vuota; a terra la velocità resta normale, mentre in acqua riceve il bonus predefinito del 20%. Dual Mount consente un secondo giocatore come passeggero, mentre il proprietario resta l’unico controllore. Per il solo collaudo admin esiste `/vanillafixes grizzly-test spawn [family|adult|cub]`, protetto da `vanillafixes.testing`: non è disponibile ai giocatori normali e non sostituisce lo spawn naturale. L’estensione Geyser riconosce il registro UUID e invia ai client Bedrock una definizione con lo stesso modello/animazioni dell’orso polare e texture marrone. Senza estensione o pack Geyser, l’animale resta un orso polare bianco vanilla e non deve causare crash. Il modulo è disattivato di default: la texture marrone Bedrock e l’API custom entity di Geyser sono sperimentali e vanno verificate su PlayStation. Java senza un resource pack Java equivalente continuerà a vedere il modello vanilla dell’orso polare; questo limite è registrato e non viene nascosto. È inoltre approvato il breeding: due grizzly adulti addomesticati dello stesso proprietario entreranno in love mode con un merluzzo crudo o salmone crudo ciascuno; il cucciolo erediterà automaticamente il proprietario e il tag grizzly, senza nuovo addomesticamento. Questa estensione di love mode/breeding è ancora da implementare.


#### Altri mob sottoutilizzati — approvati

Questi moduli restano approvati come miglioramenti ai mob vanilla. Non aggiungono nuove entità e restano da definire, implementare e testare.

- **Bat Echolocation** — i pipistrelli emettono impulsi visivi colorati e suoni direzionali per segnalare grotte, uscite naturali e strutture sotterranee, senza mostrare minerali attraverso i muri.
- **Polar Bear Families e cavalcatura adulta** — gli orsi polari cacciano salmoni, si spostano in famiglia e difendono i cuccioli; un orso adulto può essere addomesticato con pesce crudo, montato a mano vuota e guidato server-side. Dual Mount aggiunge un secondo passeggero senza togliere il controllo al proprietario. La velocità resta normale a terra e aumenta del 20% in acqua. La guida WASD dovrà superare un prototipo Java + PlayStation prima di essere dichiarata completata.
- **Parrot Sentinella** — un pappagallo addomesticato può fare da sentinella: sulla spalla segue il proprietario, da seduto sorveglia la propria posizione e, quando un mob ostile entra nel raggio configurabile, usa suoni vanilla e particelle rosse per avvisare. Nessun Shift + click aggiuntivo, nessuna GUI, nessun oggetto custom o resource pack; il comportamento dovrà restare server-side e compatibile con Bedrock/PlayStation tramite Geyser.
- **Stray Hunter Behavior** — gli stray sfruttano neve e distanza, rallentano le prede e difendono i biomi ghiacciati come veri predatori.
- **Lupo Segugio** — il giocatore può designare un solo lupo addomesticato tenendo una bussola vanilla e facendo Shift + click destro. Dopo una morte, il punto e i drop vengono salvati; il proprietario riattiva manualmente la ricerca con click destro sulla bussola. Il lupo guida fisicamente il proprietario verso la zona, senza teletrasportarlo e senza creare una tomba. L’attivazione richiede che lupo e proprietario siano entro 8 blocchi; la ricerca opera nello stesso mondo entro un massimo configurabile di 2.048 blocchi. Se il proprietario resta oltre 12 blocchi indietro, il lupo si ferma e aspetta; riparte solo quando il proprietario torna entro 8 blocchi. Entro 24 blocchi fiuta la zona e entro 8 blocchi individua i drop. Se incontra mob ostili, non li insegue: si ferma, avvisa con ringhi/particelle rosse e aspetta. Difende il proprietario solo se il proprietario o il segugio vengono attaccati, mantenendo un raggio massimo configurabile e senza inseguimenti suicidi verso lava, vuoto o distanze eccessive. Il click destro a mano vuota continua a gestire normalmente seduta e alzata del lupo. Il comportamento usa particelle, versi e actionbar vanilla ed è pensato per Java e Bedrock tramite Geyser.
- **Axolotl Reef Guardian** — un gruppo di axolotl può riconoscere una vasca o barriera corallina costruita dal giocatore, pattugliare l’area, reagire alle minacce acquatiche e tornarvi dopo l’inseguimento; non è un semplice sistema di pet.

Per il Polar Bear non verrà creato un sistema generico di mob cavalcabili: la funzione sarà specifica dell’orso, integrata con famiglia, difesa, persistenza, doppia mount e compatibilità Geyser. La sella non è richiesta per il momento.

#### Altri miglioramenti mob — approvati

Questi tre moduli restano approvati e si aggiungono alla serie di miglioramenti dei mob vanilla. Non aggiungono nuove entità e restano da definire, implementare e testare.

- **Sniffer Garden** — gli sniffers riconoscono un giardino archeobotanico costruito dal giocatore, scavano solo nell’area autorizzata, fanno emergere i semi vanilla e tornano al giardino invece di vagare senza scopo. Non sarà un sistema di loot custom.
- **Phantom Roosts** — i phantom hanno roost visibili in torri o rovine abbandonate; il giocatore può esplorarli e neutralizzarli per ridurre la pressione notturna, trasformando il mob da fastidio casuale in obiettivo di esplorazione.
- **Hoglin Herds** — le mandrie di hoglin hanno un esemplare guida, difendono il territorio delle Crimson Forest e fuggono insieme davanti a warped fungus, portali o respawn anchor.



#### Miglioramenti mob da rivedere — non approvati


Queste idee non sono confermate: restano salvate solo per una valutazione futura e non entrano nella roadmap di sviluppo attiva.

- **Axolotl Reef Guardian** — possibile sistema per vasche o barriere coralline costruite dal giocatore, con axolotl che pattugliano e reagiscono alle minacce acquatiche.
- **Sniffer Garden** — possibile giardino archeobotanico in cui gli Sniffer scavano solo nell’area assegnata e fanno emergere semi vanilla.


#### Allay Logistics Network — implementata, pronta al test

La parte vanilla di base dell’Allay (seguire un Note Block e raccogliere oggetti compatibili) resta vanilla. Il plugin aggiunge una rete esplicita di trasporto dell’intero contenuto tra contenitori, senza resource pack, cartelli o oggetti custom.

- Una stazione è un **Note Block con Chest, Trapped Chest, Copper Chest o Barrel direttamente sotto**.
- Sono supportate anche le **chest doppie** e le varianti Copper Chest.
- Con mano vuota e Shift + click destro sul Note Block si registra/seleziona la stazione sorgente; un secondo Shift + click su un’altra stazione crea il collegamento.
- Nello stesso mondo la tratta usa il limite configurato di 256–512 blocchi.
- È attiva la tratta **Overworld ↔ Nether**: per collegare mondi diversi entrambe le stazioni devono avere un portale Nether vanilla entro il raggio configurato.
- L’Allay assegnato mantiene la stazione A come casa: quando non trasporta nulla resta nei pressi della sorgente, entro massimo **5 blocchi**, senza essere legato al giocatore.
- Più Allay possono condividere la stessa tratta **A → B**: prendono stack diversi, consegnano a B, tornano vuoti ad A e aspettano vicino alla sorgente.
- La stazione B non invia oggetti indietro; una futura tratta B → A sarà un collegamento separato.
- L’Allay trasferisce progressivamente tutto il contenuto della sorgente, inclusi materiali diversi e stack differenti.
- Se il chunk, il portale o la destinazione non sono disponibili, il viaggio si mette in pausa senza duplicare o perdere il carico.
- L’End non è ancora incluso nella prima implementazione interdimensionale.
- Il movimento resta server-side e usa entità/blocchi vanilla, quindi è pensato per Java e Bedrock da PlayStation tramite Geyser; il test pratico deve ancora essere eseguito.

#### Scortecciatura tramite crafting — implementata, pronta al test

La scortecciatura può essere eseguita direttamente dalla GUI crafting vanilla, senza aprire una GUI custom e senza resource pack.

- La ricetta è shapeless: **un tronco/legno non scortecciato + una qualsiasi ascia** produce il corrispondente materiale scortecciato.
- Sono supportati tutti i legni dell’Overworld e del Nether: Oak, Spruce, Birch, Jungle, Acacia, Dark Oak, Mangrove, Cherry, Pale Oak, Crimson e Warped, sia nella variante `_LOG`/stem sia nella variante `_WOOD`/hyphae.
- Sono accettate asce di legno, pietra, ferro, oro, diamante e netherite. La ricetta usa il materiale dell’ascia, quindi conserva normalmente incantesimi e altri dati dell’oggetto inserito.
- Un **click sinistro** sul risultato scorteccia un solo blocco e applica un punto di durabilità all’ascia.
- **Shift + click sinistro** esegue il batch vanilla: continua finché ci sono legna, spazio nell’inventario e durabilità effettiva dell’ascia.
- La durabilità viene applicata tramite la logica Paper dell’oggetto: Unbreaking e gli altri comportamenti di danno dell’ascia vengono rispettati come nell’uso vanilla, invece di sottrarre semplicemente un punto ogni volta.
- Se l’ascia si rompe durante il batch, l’ultima legna lavorata viene prodotta, l’ascia viene rimossa e le legna rimanenti restano nella griglia. Inserendo una nuova ascia il crafting riprende.
- La funzione è controllabile da `crafting-strip-wood.enabled` e resta disattivabile con `/vanillafixes reload`.
- Non aggiunge oggetti, modelli o controlli client: la GUI resta quella crafting vanilla ed è pensata per Java e Bedrock da PlayStation tramite Geyser.
- Build pronta per il test installativo; il comportamento reale Java + PlayStation/Geyser non è ancora stato eseguito.

#### Termiche naturali per Elytra — implementate, pronte al test

Il plugin aggiunge correnti ascensionali ambientali senza oggetti custom, resource pack o permessi di volo.

- L’effetto si attiva solo quando il giocatore sta planando con un’Elytra.
- Le sorgenti attive sono **campfire**, **soul campfire**, **lava** e **magma block**.
- La spinta verticale è graduale, limitata e server-side: non teletrasporta e non concede volo creativo.
- La forza diminuisce con la distanza dalla sorgente e ha una velocità verticale massima configurabile.
- Particelle e suoni vanilla rendono la corrente riconoscibile anche da Bedrock su PlayStation.
- Le sorgenti e i limiti sono configurabili nella sezione `elytra-thermals`.
- Il modulo è progettato per restare compatibile con Geyser perché modifica la velocità del giocatore sul server e non richiede contenuti client.
- Build riuscita; il test reale Java + PlayStation/Geyser deve ancora essere eseguito.

#### Catene arrampicabili+ — implementate, pronte al test

Le catene e i segmenti vanilla tipo corda diventano scalabili solo quando il giocatore costruisce una colonna riconoscibile.

- Una colonna verticale continua di almeno due blocchi `IRON_CHAIN` è scalabile.
- `HANGING_ROOTS` è il segmento vanilla usato come corda sicura per il crossplay; può formare una colonna da solo o collegarsi a una colonna di catene.
- La colonna può contenere catene e segmenti corda configurati, purché resti continua e ancorata sopra.
- La colonna deve avere il blocco superiore ancorato a un blocco non passabile, salvo disattivazione di `require-top-anchor`.
- Una catena isolata, orizzontale o puramente decorativa non viene modificata.
- Tenendo **avanti** o **salto** il giocatore sale; usando **sneak** scende.
- Senza input verticale il giocatore resta fermo sulla catena invece di cadere.
- Il movimento usa gli input Paper ricevuti dal server e non richiede GUI, mod client o resource pack.
- Velocità, ancoraggio, lunghezza minima e materiali corda sono configurabili nella sezione `climbable-chains`.
- Non viene aggiunto un blocco custom: la rappresentazione usa blocchi vanilla riconosciuti anche da Bedrock/PlayStation e non richiede resource pack.
- Build riuscita; il test reale Java + PlayStation/Geyser deve ancora essere eseguito.

#### Crossplay PlayStation

- **Bedrock Action Layer** — controlli nativi Bedrock solo quando servono per le nostre meccaniche: scelta del sedile, trainante, aggancio, cassa o orientamento della slab. Non sarà un menu generico per tutto il server.
- **Crossplay Compatibility Probe** — comando `/vanillafixes compatibility` per controllare versione Geyser, custom content, resource pack, dimensioni e funzioni non supportate, mostrando cosa può vedere e usare Java rispetto a PlayStation.
- **Fallback automatico Bedrock** — se un pack o un blocco custom non viene caricato, il sistema usa una rappresentazione vanilla sicura invece di lasciare blocchi invisibili o interazioni rotte.

Queste funzioni non verranno considerate completate senza una verifica reale su Java e PlayStation. Le idee già coperte da plugin dedicati, come navi costruibili generiche, elevatori generici o pistoni che spostano container, non vengono duplicate come sistemi separati.

### Village Guards — sistema completo

Queste sei voci fanno parte di un unico sistema Village Guards e verranno sviluppate come moduli collegati, non come plugin separati.

- Village Guards — villager armati che difendono il villaggio, mantenendo professione e commerci.
- Village Alarm — la campana raduna le guardie e attiva la difesa.
- Guard Formations — le guardie assumono posizioni, pattugliano e proteggono gli ingressi.
- Weapon Handoff — i giocatori possono consegnare alle guardie qualsiasi arma supportata, modificandone il ruolo.
- Village Caravans — villager, guardie, animali e carri viaggiano tra villaggi.
- Guard Transformations — una guardia zombificata e poi curata mantiene ruolo, equipaggiamento e appartenenza.

### Natural Custom Mobs

- Lupo Alfa — lupo raro, circa il 20% più grande, più resistente e capobranco.
- Mob Nests & Territories — tane e nidi naturali con mob che difendono il territorio e reagiscono insieme.

### Vanilla Plus — Pozioni

La prima versione implementerà quattro pozioni custom usando gli oggetti vanilla `POTION`, `SPLASH_POTION` e `LINGERING_POTION`. Non serviranno mod o resource pack: l’uso e il lancio resteranno compatibili con Java e Bedrock tramite Geyser.

#### Regole comuni

- Due soli livelli per pozione: I e II. Non viene aggiunto un livello III nella prima versione.
- Ricetta base: `Awkward Potion` + ingrediente dedicato = pozione bevibile di livello I.
- `Glowstone Dust` sulla pozione di livello I = livello II.
- `Redstone Dust` = versione prolungata dello stesso livello.
- `Gunpowder` = versione splash lanciabile.
- `Dragon’s Breath` su una splash potion = versione lingering, con area persistente.
- Le trasformazioni mantengono effetto, livello e durata corretti.
- Le pozioni saranno bevibili, lanciabili come splash e trasformabili in lingering; le frecce a punta non sono incluse nella prima versione.

Differenza tra le due forme lanciate:

- Splash potion: la bottiglia si rompe all’impatto e applica subito l’effetto alle entità vicine; l’effetto non crea una zona persistente.
- Lingering potion: la bottiglia crea una nuvola persistente sul punto d’impatto; le entità che entrano nella nuvola possono ricevere l’effetto durante la sua durata.
- La splash usa il 75% della durata bevibile e la lingering il 25%, secondo il bilanciamento scelto per queste pozioni.

#### Durate

| Pozione | Livello | Bevibile | Prolungata | Splash | Splash prolungata | Lingering | Lingering prolungata |
|---|---:|---:|---:|---:|---:|---:|---:|
| Tutte | I | 3:00 | 8:00 | 2:15 | 6:00 | 0:45 | 2:00 |
| Tutte | II | 1:30 | 4:00 | 1:07 | 3:00 | 0:22 | 1:00 |

Nel plugin le durate splash e lingering sono bilanciate rispettivamente al 75% e al 25% della durata bevibile, con arrotondamento ai tick interi.

#### Ricette e comportamento

| Pozione | Ingrediente base | Livello I | Livello II |
|---|---|---|---|
| Fretta | `Amethyst Shard` | `Haste I` | `Haste II` |
| Isolamento | `Obsidian` | impedisce ai mob ostili entro 8 blocchi di scegliere il giocatore come nuovo bersaglio | stesso effetto entro 16 blocchi; all’applicazione rimuove anche il bersaglio già agganciato |
| Silenzio | `Echo Shard` | blocca le vibrazioni sculk originate dal giocatore entro 8 blocchi | blocca le vibrazioni sculk originate dal giocatore entro 16 blocchi |
| Fortuna migliorata | `Emerald` | `Luck I` | `Luck II` |

Isolamento e Silenzio sono effetti server-side: Isolamento non rende invulnerabili e non annulla danni indiretti, mentre Silenzio riguarda rilevamento e vibrazioni di gioco, non il volume degli effetti audio che il client Bedrock o Java riproduce localmente.

Controllo collisioni con le ricette vanilla:

- Sugar e Rabbit’s Foot non vengono usati: sono già ingredienti vanilla per Rapidità e Salto.
- Amethyst Shard, Obsidian, Echo Shard ed Emerald non sostituiscono una ricetta vanilla di effetto su Awkward Potion.
- Glowstone Dust, Redstone Dust, Gunpowder e Dragon’s Breath sono modificatori vanilla, ma vengono applicati solo a input custom riconosciuti dal plugin: non sovrascrivono le pozioni vanilla.

### Vanilla Plus — Ricette e blocchi

- Sella e Name Tag: già disponibili con ricette vanilla in Minecraft 26.3; non vengono duplicate dal plugin.
- Ricetta per le armature in chainmail.
- Ricetta per le armature dei cavalli.
- Utilità completa per il fletching table.

### Vanilla Plus — Piccole migliorie

- Doppie porte e cancelli sincronizzati.
- Bundle intelligente — raccoglie solo oggetti dello stesso tipo già presenti nel bundle.
- Goat Horn di gruppo — il segnale viene ricevuto solo dai giocatori entro un raggio configurabile.

## Funzionalità rimandate

- Real Wagon completo — il prototipo tecnico crossplay resta conservato, ma il carro definitivo è stato spostato nella sezione ambiziosa/sperimentale e non è ancora implementato.
- Mob Nests & Territories — il prototipo tecnico è conservato nella cronologia Git, ma verrà ripreso più avanti con tane visibili, feedback chiaro al giocatore e composizioni miste di mob.
- Village Guards e sistemi collegati — Village Guards, Village Alarm, Guard Formations, Weapon Handoff, Village Caravans e Guard Transformations sono da vedere dopo.

Il pacchetto 0.19.0 contiene solo un prototipo tecnico: spawn controllato, supporto a due passeggeri e adapter Geyser con pack Bedrock incorporato. Non contiene ancora il carro definitivo, le casse funzionanti, i trainanti, i quattro posti o la carovana posteriore.

Scheda tecnica approvata per Real Wagon:

- uno o due mob trainanti affiancati davanti, a scelta del giocatore; con un solo trainante il carro resta utilizzabile e con due il secondo viene sincronizzato;
- due posti anteriori: guidatore e passeggero;
- due posti posteriori su panche contrapposte, uno di fronte all’altro; quattro giocatori totali nella configurazione standard;
- due casse grandi accessibili con inventario vanilla;
- animali aggiuntivi opzionali collegabili al gancio posteriore, formando una carovana dietro al carro;
- il guidatore sceglie se agganciare uno o due trainanti; controlla il trainante principale, mentre l’eventuale secondo trainante segue sincronizzato;
- il sistema sarà separato da Universal Better Towing e non userà chest boat come carro;
- il modello dovrà essere visibile sia da Java sia da Bedrock tramite pack e mappatura dedicati.

### Piano tecnico proposto per Geyser e PlayStation

Il Real Wagon non verrà implementato direttamente nel plugin Paper finché non sarà superato un prototipo di compatibilità crossplay. L’obiettivo è evitare di costruire la meccanica attorno a una soluzione visiva che poi non funzioni su Bedrock/PlayStation.

- Il plugin Paper gestirà tutta la logica: creazione del carro, proprietario, uno o due trainanti scelti dal giocatore, sedili, guidatore, passeggeri, due inventari-cassa, animali collegati dietro, salvataggio e ripristino.
- Il carro avrà un identificatore persistente e un tag server-side dedicato. Il prototipo usa il tipo vanilla riservato `command_block_minecart`, così la sua rappresentazione speciale non può modificare minecart, barche, chest boat o altri veicoli vanilla.
- La rappresentazione Java userà un modello/resource pack Java; la rappresentazione Bedrock userà un resource pack Bedrock inviato da Geyser nella cartella `packs`. Non sarà richiesta un’installazione manuale sulla PlayStation.
- Per Bedrock verrà preparata una mappatura/estensione Geyser dedicata al carro. Il resource pack Java non verrà riutilizzato direttamente: Geyser non converte automaticamente i pack Java in Bedrock.
- La soluzione visuale Bedrock verrà isolata in un adapter Geyser separato dal codice Paper. Questo è importante perché l’Entity API custom di Geyser è attualmente sperimentale; così un futuro aggiornamento di Geyser non obbligherà a riscrivere la logica del carro.
- Geyser dovrà avere `gameplay.enable-custom-content: true`, e il pack verrà caricato solo al collegamento del giocatore. La compatibilità con il client PlayStation sarà considerata valida soltanto dopo un test reale di download, rendering, interazione e riconnessione.
- Il prototipo obbligatorio verrà eseguito prima del plugin completo: spawn del carro, visualizzazione corretta su Java e PlayStation, sedile del guidatore, sedile del passeggero, movimento, chunk unload/reload e attraversamento del portale.
- Se il prototipo non supera PlayStation, ci fermeremo e sceglieremo una rappresentazione vanilla di fallback prima di sviluppare le casse, la carovana e la persistenza. Non verrà costruito un sistema completo da correggere dopo.

## Sezione sperimentale — Dimensioni Bedrock oltre i limiti

Questa idea è approvata solo come ricerca sperimentale e non fa parte delle funzionalità attive del plugin.

### Obiettivo

Rendere il Nether, l’End o altre dimensioni Java espanse realmente visibili e giocabili anche da Bedrock su PlayStation oltre il limite normalmente gestito da Geyser.

### Stato e limiti attuali

- Stato: idea sperimentale, non implementata e non pronta al test.
- Un normale plugin Paper/Spigot non può modificare i limiti verticali del client Bedrock.
- Geyser documenta che, nelle dimensioni diverse dall’Overworld, le altezze sotto Y=0 e sopra Y=256 non sono gestibili correttamente.
- Non verrà presentata come una funzione risolta finché non sarà provata su una PlayStation reale.
- Non verrà inserita tra i plugin attivi, né verrà usata per promettere compatibilità del Nether espanso.

### Ipotesi tecnica futura

L’unica strada plausibile sarebbe una modifica profonda o un fork di Geyser, con possibile rimappatura della dimensione Java su una dimensione Bedrock capace di gestire un intervallo più ampio. Sarebbe necessario verificare anche cielo, nebbia, fisica, portali, coordinate, entità, blocchi, redstone e sincronizzazione tra Java e Bedrock.

Questa soluzione non sarebbe un semplice plugin del server e potrebbe non conservare il comportamento originale del Nether o dell’End. Resource pack e custom content da soli non bastano a superare il limite del client.

### Criterio di accettazione

Il progetto potrà avanzare solo dopo un prototipo separato che dimostri, su PlayStation:

- caricamento e visualizzazione dei chunk oltre Y=256;
- movimento, collisioni e interazione con i blocchi;
- entità, combattimento, veicoli e portali;
- sincronizzazione con giocatori Java nella stessa area;
- riconnessione e caricamento dei chunk senza vuoti o desync.

Finché questi test non sono superati, l’idea resta classificata come ricerca ad alto rischio e non modifica il requisito principale del progetto: compatibilità affidabile Java + Bedrock tramite Geyser.

## Idee in forse

Queste idee sono state discusse ma non entrano nella roadmap attiva, nel codice o nella checklist finché non vengono approvate nuovamente.

- **Mulini e ruote idrauliche** — il concetto di semplice macchina per crafting automatico viene accantonato perché rischierebbe di duplicare il Crafter e gli hopper vanilla. Potrà essere rivalutato solo come sistema originale di pompe idrauliche costruite dal giocatore, capaci di sollevare acqua e alimentare canali o chiuse. Stato: non implementato e non pronto al test.
- **Shield Parry** — parata perfetta con lo scudo contro attacchi corpo a corpo, con breve apertura sull’attaccante. Proiettili, raggi e altri attacchi a distanza non possono causare stordimento; boss e mob molto grandi riceverebbero al massimo una reazione ridotta. Stato: non implementato, non in roadmap e non pronto al test.
- **Stazioni ferroviarie intelligenti** — estensione dei minecart vanilla: una detector rail con chest, barrel o hopper vicino identifica una stazione, ferma il minecart, scarica o carica i contenuti e lo fa ripartire dopo un tempo configurabile. Supporta minecart normali, chest minecart e hopper minecart, più stazioni sulla stessa linea e gestione sicura di inventari pieni o chunk scarichi. Non usa GUI custom, cartelli obbligatori, oggetti custom o resource pack. Stato: non implementato, in forse e non pronto al test.
- **Dispenser agricolo** — un dispenser puntato verso un raccolto maturo può raccogliere e ripiantare wheat, carrots, potatoes, beetroot, nether wart e cocoa beans con un impulso redstone. I drop restano quelli vanilla, possono finire nel dispenser o in un hopper collegato e il reimpianto consuma i semi o l’oggetto richiesto; se mancano, il raccolto viene raccolto ma il terreno resta vuoto. Non crea bonemeal, non aumenta i drop, non forza la crescita e non usa GUI custom, oggetti custom o resource pack. Stato: non implementato, in forse e non pronto al test.

## Progetti ambiziosi / sperimentali

## Da vedere più avanti

Queste idee restano fuori dalla roadmap attiva. Potranno essere riprese dopo i test dei plugin già implementati e dopo una definizione più precisa del loro impatto sul survival.

- **Stagioni vive — versione ambientale:** calendario con primavera, estate, autunno e inverno che modifica soltanto particelle, suoni e segnali atmosferici. Non cambia foglie, blocchi, colori del mondo, mob, spawn, colture, breeding, durata del giorno o tempi di gioco. Nessuna penalità e nessun resource pack obbligatorio.
- **Stagioni vive — versione completa:** sistema più profondo con possibili variazioni di meteo, neve e ghiaccio, crescita delle colture, attività degli animali, pesca, durata delle giornate e colori stagionali. È una variante separata e più invasiva, da valutare solo in seguito perché potrebbe modificare il bilanciamento e richiedere più lavoro di compatibilità Java + Bedrock/PlayStation.
- **Trim sulle armature delle cavalcature — sperimentale:** cavalli, cammelli e in futuro orsi potrebbero usare i template e i materiali dei trim vanilla tramite smithing table, senza bonus alle statistiche. La resa sui client Java è da verificare; su Bedrock/PlayStation potrebbe restare visibile soltanto l’armatura base o richiedere un resource pack/adapter Geyser. Non è in roadmap e non sarà sviluppata senza una verifica reale del rendering su PlayStation.

- **Real Wagon completo — carro-carovana crossplay:** prototipo tecnico esistente, ma la versione definitiva con trainanti scelti dal giocatore, quattro posti, due casse e animali collegati richiede un lavoro separato su rappresentazione Java, pack Bedrock e mapping Geyser. È quindi classificato come **ambizioso, sperimentale, non implementato e non pronto al test**. Il prototipo non viene confuso con Universal Better Towing né con chest boat.

- **Diving Bell — campana subacquea:** progetto esplorativo per una cabina verticale costruita dal giocatore con rame, vetro e catene, riconosciuta dal plugin come ascensore per esplorare il fondale. I giocatori entrerebbero nella cabina e potrebbero scendere o risalire lentamente lungo un pozzo d’acqua usando controlli vanilla, restando protetti dall’annegamento solo durante il trasporto. Il sistema dovrebbe fermarsi davanti a ostacoli, chunk scarichi o percorsi interrotti, supportare più passeggeri, salvare la posizione dopo il riavvio e permettere l’uscita sul fondale senza teletrasporto. La rappresentazione Java/Bedrock richiederebbe un modello o adapter Geyser dedicato, con fallback vanilla se il custom content non fosse disponibile. Stato: **ambizioso, sperimentale, non implementato e non pronto al test**; da rivalutare solo dopo un prototipo tecnico di movimento, collisioni, passeggeri e compatibilità PlayStation.

## Nuove idee approvate — da definire

Queste idee sono approvate come direzione del progetto, ma non sono ancora implementate né pronte per il test. Prima dello sviluppo verranno definite nei dettagli e ricontrollate contro la vanilla 26.3 e la compatibilità Java + Bedrock tramite Geyser.

- **Happy Ghast Extra Seats — sperimentale** — estensione del Happy Ghast harnessed fino a un massimo di **8 giocatori totali**: un pilota davanti e sette passeggeri. I primi quattro useranno le posizioni vanilla; gli altri quattro useranno sedute server-side aggiuntive nella parte posteriore/laterale del ghast. Il pilota resta l’unico controllore, mentre tutti gli altri restano passeggeri e possono scendere con il comando di dismount vanilla. La funzione non modifica il trasporto di barche o animali. È subordinata a un test reale Java + Bedrock/Geyser: il limite di 8 non sarà dichiarato pronto finché tutti i passeggeri non risultano visibili, stabili e capaci di salire/scendere correttamente su PlayStation. Nessun resource pack o oggetto custom previsto.

- **Ravager addomesticato e cavalcabile — approvato, da definire:** il Ravager viene incontrato naturalmente durante un’incursione e l’addomesticamento resta rischioso; non verranno creati spawn custom per i giocatori. Dopo l’addomesticamento diventa alleato: non attacca il proprietario, gli altri giocatori, villager, golem, animali passivi o pet. Può proteggere il proprietario e i giocatori vicini contro mob ostili, compresi i razziatori. Nel momento dell’addomesticamento viene rimosso dalla logica del raid e **conteggiato come eliminato nell’ondata corrente**, senza simulare una morte: niente loot, XP o statistiche di uccisione. Se era l’ultimo raider, l’incursione passa all’ondata successiva oppure termina con la vittoria se era l’ultima; la stessa regola varrà per eventuali altri mob da incursione addomesticabili in futuro. Non richiede sella: il proprietario sale direttamente a mano vuota. Supporta la doppia cavalcatura con massimo due giocatori, uno controllore e uno passeggero. Entità e modello Ravager restano vanilla, senza resource pack; movimento, bersagli, doppia cavalcatura e compatibilità Java + Bedrock/PlayStation dovranno essere testati prima dello sviluppo definitivo.

- **Tempeste di sabbia — approvata, da definire:** eventi ambientali rari nei deserti e nelle badlands, con preavviso tramite vento, suoni e particelle. La tempesta riduce la visibilità attraverso particelle di sabbia, applica solo effetti leggeri ai giocatori esposti e può rendere più attivi gli husk senza creare mob artificialmente. Tetti, grotte, muri e ripari proteggono il giocatore. La prima versione non distruggerà blocchi né costruzioni; l’evento sarà server-side, con messaggi privati solo ai giocatori coinvolti e particelle/suoni ambientali visibili nelle vicinanze. Compatibilità Java + Bedrock/PlayStation da verificare prima dell’implementazione.

- **Aurora nei biomi freddi — approvata, da definire:** evento notturno raro nei biomi innevati, rappresentato con fasce sottili di particelle verdi, blu e viola, movimento lento e suoni ambientali leggeri. L’effetto dovrà restare discreto e realistico rispetto alla resa vanilla: niente nastri perfetti o cielo completamente coperto, nessun HUD globale e nessun resource pack obbligatorio. Potranno essere valutati in seguito effetti ambientali molto leggeri sugli animali o sulle correnti d’aria, senza duplicare le Termiche Elytra. Il sistema dovrà essere server-side e visibile anche da Bedrock/PlayStation tramite particelle vanilla; test reale obbligatorio.

- **Lucciole ambientali — approvata, da definire:** piccoli gruppi di particelle luminose nelle paludi, mangrovie e foreste durante la notte, con movimento lento e irregolare vicino a erba e acqua. Non saranno mob: niente entità, AI, collisioni, drop, luce reale o effetti sul gameplay. La resa userà solo particelle e suoni vanilla, con un limite per area e distanza per evitare carico sul server. Nessun resource pack obbligatorio; il rendering su PlayStation tramite Geyser dovrà essere verificato prima di dichiararla pronta.

- **Stelle cadenti — approvata, da definire:** evento raro durante una notte serena e con cielo visibile, rappresentato da una scia di particelle vanilla che attraversa una porzione del cielo per circa 2–4 secondi. È sincronizzato per i giocatori vicini, non crea entità, non modifica blocchi, mob o loot e non assegna ricompense. Nessun resource pack obbligatorio; la resa su PlayStation tramite Geyser dovrà essere verificata prima dello sviluppo definitivo.

- **Horse Armor Enchanting + Salto/Jump — approvato, da definire:** le armature dei cavalli potranno essere inserite nella normale enchanting table e nell’incudine, usando la GUI vanilla e senza oggetti, GUI o resource pack custom. Saranno ammessi soltanto gli incantesimi vanilla coerenti con una protezione per la cavalcatura: `Protection`, `Fire Protection`, `Blast Protection`, `Projectile Protection` e `Thorns`; incantesimi senza effetto sensato sull’armatura del cavallo, come `Mending`, `Unbreaking`, `Feather Falling`, `Respiration`, `Depth Strider`, `Frost Walker`, `Swift Sneak` e simili, saranno esclusi. La protezione si applica al cavallo e non al cavaliere. In aggiunta è approvato l’incantesimo custom **Salto/Jump**, esclusivo delle armature dei cavalli compatibili, in tre livelli: I = +10%, II = +20%, III = +30% rispetto alla forza di salto naturale del cavallo; il bonus si somma alla capacità naturale e non la sostituisce. Salto vale soltanto mentre l’armatura è equipaggiata, non modifica velocità o salute e non rende il cavallo immune al danno da caduta: l’altezza aggiuntiva può quindi causare il normale danno vanilla in base alla distanza di caduta. Non si applica a Wolf Armor, orsi, cammelli o altre cavalcature. Il limite massimo del salto resterà configurabile per evitare valori estremi e desync. Salto dovrà essere ottenibile dalla normale enchanting table e combinabile nell’incudine secondo livelli I–III. La logica sarà server-side; la visualizzazione dell’incantesimo custom e l’interazione table/anvil su Bedrock/PlayStation tramite Geyser dovranno essere verificate prima di dichiarare il modulo pronto al test.

- **Happy Ghast Aerial Boat Passenger — sperimentale** — quando un Happy Ghast harnessed traina una barca o chest boat tramite leash, un giocatore può restare seduto nella barca durante il volo, superando il limite vanilla che espelle il passeggero. Il collegamento resta tra la barca e il Happy Ghast, mentre il giocatore sul ghast continua a pilotarlo. La barca mantiene la capienza vanilla: barca normale e chest boat non ricevono posti aggiuntivi. Il plugin mantiene stabile il passeggero, sincronizza movimento e quota server-side e gestisce in sicurezza la rimozione del leash, la disconnessione o il caricamento dei chunk. La prima versione resta nello stesso mondo, senza portali né resource pack. La funzione non sarà dichiarata pronta finché il giocatore nella barca non resterà visibile, seduto e controllabile correttamente sia su Java sia su Bedrock tramite Geyser/PlayStation.

- **Conduit Relay Network** — rete di conduit costruita sott’acqua usando conduit vanilla attivi. Il giocatore collega due nodi con Shift + click destro a mano vuota; il collegamento è bidirezionale e richiede un percorso d’acqua continuo tra i nodi. La tratta massima prevista è di 128 blocchi tra due conduit e genera una fascia server-side larga circa 8 blocchi lungo il tunnel. I giocatori immersi nel percorso ricevono Conduit Power; l’effetto termina fuori dall’acqua. Il danno ai mob resta limitato al normale raggio vanilla del conduit e non viene esteso. Blocchi solidi, chunk non caricati o rotture del percorso sospendono la tratta. Nessun oggetto custom, GUI o resource pack; particelle, effetti e suoni restano vanilla per Java e Bedrock tramite Geyser.

- **Chiseled Bookshelf Sequencer** — estensione opzionale del chiseled bookshelf vanilla in una struttura riconoscibile con ingresso e uscita redstone. I sei slot rappresentano sei passaggi: un libro presente indica un passo attivo, uno slot vuoto indica una pausa. Ogni impulso redstone avanza al passo successivo; un impulso di reset riporta il cursore al primo passo e l’uscita genera un impulso soltanto sui passi attivi. L’inserimento e la rimozione dei libri restano compatibili con l’interazione vanilla e il modulo non si attiva sui bookshelf normali privi della struttura redstone prevista. Pensato per porte a pistoni, luci sequenziali, trappole, musica e irrigazione, senza oggetti custom, GUI o resource pack e con logica server-side compatibile con Geyser.

- **Copper Golem Logistics+** — estensione del comportamento vanilla del Copper Golem senza duplicarne lo smistamento di base. La Copper Chest resta il punto di raccolta; oltre alle chest normali e doppie, il golem può usare barili, shulker box posizionate, chest boat parcheggiate e chest minecart parcheggiati. I contenitori vuoti accettano il primo oggetto, quelli già usati accettano soltanto lo stesso tipo; non servono cartelli, nomi o GUI custom. Il raggio predefinito è di **64 blocchi orizzontali e 16 verticali**, con massimo configurabile di **96 orizzontali e 24 verticali**. Vengono considerati solo chunk caricati, con priorità ai contenitori più vicini e un limite di 10–20 contenitori controllati per ciclo. Se non trova spazio, il golem torna alla Copper Chest senza perdere oggetti; se un veicolo viene spostato durante il percorso, il trasferimento viene annullato in sicurezza. Il modulo resta server-side, senza resource pack, per Java e Bedrock tramite Geyser.

### Implementazioni versione 0.38.0 — pronte per la build e il test

- **Happy Ghast Extra Seats:** aggiunge fino a otto giocatori totali sullo stesso Happy Ghast, mantenendo pilota e primi quattro passeggeri nel comportamento vanilla. I posti dal quinto all’ottavo usano sedute marker server-side invisibili che seguono il ghast senza tentare di superare direttamente il limite vanilla della sua lista passeggeri. Il dismount volontario rimuove la seduta; i messaggi sono actionbar privati.
- **Happy Ghast Aerial Boat Passenger:** conserva nella barca o chest boat i giocatori già saliti quando il veicolo viene trainato da un Happy Ghast tramite guinzaglio. La capienza della barca non cambia, Shift permette di uscire, e rimozione del guinzaglio, disconnessione o invalidazione del veicolo interrompono il mantenimento in sicurezza. Non usa nuovi oggetti, GUI o resource pack.
- **Copper Golem Logistics+:** non sostituisce lo smistamento vanilla verso le chest. Indicizza soltanto barili e shulker box in chunk caricati e aggiunge chest boat/chest minecart parcheggiati come destinazioni extra. I contenitori vuoti accettano il primo tipo; quelli occupati accettano soltanto lo stesso tipo; gli oggetti rimasti restano nella mano del golem. Il raggio predefinito è 64×16 e può arrivare a 96×24, il controllo è limitato a 20 destinazioni per ciclo e i veicoli in movimento vengono ignorati.
- **Aurora nei biomi freddi:** evento raro e notturno, locale ai giocatori all’aperto nei biomi freddi configurati. Produce fasce sottili di particelle DUST verdi, blu e viola, qualche END_ROD e un suono ambientale molto leggero. La **Benedizione dell’Aurora** concede Visione notturna I finché il giocatore resta coinvolto, una rigenerazione minima di mezzo cuore ogni 10 secondi, Velocità I dopo 15 secondi di esposizione e, raramente dopo 30 secondi, Fortuna I temporanea. Gli effetti sono configurabili, senza messaggi globali, senza pack custom e senza vantaggi se il giocatore è sottoterra o al riparo. La resa è server-side e quindi adatta alla verifica Java + Geyser/PlayStation.

### Vele e vento — versione 0.39.0, sperimentale e pronta al test

- Shift + click destro con un banner su una barca o chest boat monta una vela; il banner viene consumato e il colore della vela resta salvato sulla barca.
- Shift + click destro a mano vuota rimuove la vela e restituisce il banner al giocatore o lo lascia a terra se l’inventario è pieno.
- La direzione del vento cambia lentamente per mondo; vento favorevole, contrario, pioggia e temporale modificano la velocità server-side.
- Le particelle delle folate vengono inviate **solo ai giocatori passeggeri della barca a vela**. Un giocatore su una barca normale, su un altro veicolo o vicino alla barca non vede il vento e non riceve alcun bonus.
- La meccanica non modifica barche senza vela, chest boat senza vela, minecart o altri veicoli; i veicoli già trainati da un guinzaglio vengono lasciati al sistema di towing senza interferenze.
- Una rappresentazione visiva vanilla della vela accompagna la barca; la qualità estetica su PlayStation resta da verificare, mentre vento, particelle private e velocità sono server-side.
- Nessun oggetto custom, GUI o resource pack obbligatorio. Stato: **sperimentale, implementato, build da verificare e pronto al test Java + PlayStation/Geyser**.

- **Teleferiche a catena** — linee costruite con due supporti solidi e una catena continua. Il giocatore interagisce a mano vuota con la catena per salire sulla tratta e scivolare lungo il percorso; la velocità dipende dalla pendenza, senza teletrasporto. Il giocatore può frenare o fermarsi con sneak e arriva automaticamente al termine. La prima versione riguarda solo i giocatori, con lunghezza configurabile fino a 128 blocchi, arresto sicuro davanti a ostacoli o chunk non caricati e nessun passaggio attraverso portali. Particelle e suoni restano vanilla e il comportamento è server-side per Java e Bedrock tramite Geyser.

- **Volpe Raccoglitrice** — il giocatore può associare una volpe con Shift + click destro a mano vuota. La volpe controlla entro circa 12–16 blocchi gli oggetti lasciati a terra dal proprio proprietario, ne raccoglie uno alla volta, torna vicino al proprietario e li consegna; se c’è spazio può inserirli nell’inventario, altrimenti li lascia a terra in sicurezza. Ignora oggetti di altri giocatori, contenitori, lava e vuoto, si ferma se il proprietario si allontana oltre 12 blocchi e non sostituisce il Lupo Segugio nel recupero dopo la morte. Nessun teletrasporto, GUI custom, resource pack o nuova entità; interazioni, particelle e suoni devono restare compatibili con Geyser.

## Elementi esclusi

### Proposte generiche non adottate

Le seguenti idee non entrano nel progetto come plugin generici perché esistono già soluzioni Paper/Spigot dedicate:

- tombe/casse alla morte;
- tree feller e auto-ripiantumazione;
- protezione dei raccolti;
- stazioni e reti per carrelli;
- statistiche e gestione di cavalli/animali;
- overhaul generici della pesca.

Potranno essere rivalutate solo se emergerà una funzione realmente originale, integrata con i sistemi VanillaFixes o con un vantaggio crossplay Java/Bedrock che i plugin esistenti non coprono.


Non fanno parte del progetto e non vanno reintrodotti senza una nuova decisione esplicita:

- Whistle & Recall — rimosso dal progetto.
- Boat Stability — rimosso dal progetto: la vanilla copre il trasporto normale e non sono stati rilevati desync riproducibili che giustifichino un plugin dedicato.
- Pozione del Magnetismo.
- trapdoor sincronizzate.
- Vanilla Encounters.
- Pet Boarding, perché la meccanica vanilla permette già di far salire il mob spingendolo nella barca o nel carrello.
- riparazione di oggetti incantati tramite smithing table, perché gli oggetti incantati si possono già riparare con l’incudine vanilla.

## Funzionalità implementate

### Ricette Vanilla Plus

Ricette configurabili per:

- elmo, corazza, gambali e stivali in chainmail;
- armatura del cavallo in pelle, ferro, oro e diamante.

La sella e la Name Tag non vengono aggiunte dal plugin: in Minecraft 26.3 sono già ricette vanilla.

Le ricette sono disattivabili e modificabili nel file di configurazione. Shape, ingredienti, materiali e quantità vengono validati al caricamento.

### Campfire Rest

- rileva campfire accesi entro un raggio configurabile;
- può includere i soul campfire;
- applica rigenerazione lenta come effetto Comfort;
- non sostituisce una rigenerazione più forte o più duratura;
- scansiona solo chunk caricati;
- si riavvia correttamente con il reload.

Parametri principali: radius, scan-period-ticks, effect-duration-ticks, regeneration-amplifier, include-soul-campfire.

### Goat Horn di gruppo

- intercetta l’uso del Goat Horn;
- mantiene la variante sonora dell’oggetto;
- invia il suono solo ai giocatori dello stesso mondo entro il raggio;
- applica un cooldown configurabile;
- si ricarica con il comando di reload.

Parametri principali: radius, volume, pitch, cooldown-ticks.

### Doppie porte e cancelli sincronizzati

- sincronizza porte e fence gate adiacenti dello stesso materiale;
- gestisce correttamente parte superiore e inferiore delle porte;
- esegue la sincronizzazione dopo l’interazione;
- non include le trapdoor, che sono escluse dal progetto;
- si ricarica con il comando di reload.

Parametro principale: delay-ticks.

### Bundle intelligente

- un bundle vuoto accetta normalmente qualsiasi tipo;
- il bundle mantiene una whitelist dinamica di tutti i materiali già presenti;
- se contiene pietra, legno e ferro, accetta solo pietra, legno e ferro;
- un nuovo tipo viene rifiutato durante l’interazione normale senza perdita di oggetti;
- Shift + click, oppure un’interazione mentre si è accovacciati, aggiunge volontariamente un nuovo tipo alla whitelist;
- dopo l’aggiunta volontaria, anche il nuovo tipo viene accettato normalmente;
- il messaggio è configurabile;
- si ricarica con il comando di reload.

Parametri principali: enabled, notify-player, message.

### Mount Sync
### Portal Convoy

Portal Convoy mantiene insieme veicoli, passeggeri e mob legati durante il passaggio attraverso i portali.

Comportamento attuale:

- intercetta il passaggio di giocatori ed entità nei portali;
- identifica il veicolo principale e l’albero dei passeggeri;
- include i mob e le barche legati ai membri del convoglio;
- lascia al server vanilla il trasferimento degli elementi già sincronizzati;
- recupera dopo il passaggio le entità legate rimaste nel mondo di origine;
- mantiene le distanze relative rispetto al veicolo o al giocatore principale;
- evita teletrasporti duplicati per passeggeri già trasferiti;
- supporta portali Nether ed End tramite gli eventi server-side;
- funziona per Java e Bedrock tramite Geyser;
- si ricarica con il comando di reload.

Parametri principali: portal-convoy.enabled, max-companions.

### Dual Mount

Dual Mount permette a due giocatori di condividere una cavalcatura.

Comportamento attuale:

- il primo giocatore sale normalmente sulla cavalcatura;
- il secondo giocatore interagisce normalmente a mano vuota con la cavalcatura; lo sneak resta opzionale in configurazione;
- il secondo giocatore viene aggiunto come passeggero senza rimuovere il controllore;
- il limite predefinito è di due passeggeri ed è configurabile;
- gli smontaggi restano normali e volontari;
- Mount Sync conserva il rapporto del secondo passeggero durante chunk unload e riavvio;
- funziona con mob cavalcabili lato server;
- non richiede mod o resource pack;
- è progettato per Java e Bedrock tramite Geyser;
- si ricarica con il comando di reload.

Parametri principali: dual-mount.enabled, require-sneak, max-passengers, max-distance.

Per Polar Bear Families e Grizzly Bears, la velocità di cavalcatura resta normale sulla terra e aumenta del 20% in acqua per impostazione predefinita. Il moltiplicatore è configurabile con `polar-bear.water-riding-speed-multiplier`.

### Leash Chain Physics

Leash Chain Physics fa muovere più entità legate come una carovana.

Comportamento attuale:

- raggruppa le entità legate allo stesso giocatore o recinto;
- ordina i membri della carovana in base alla distanza dal detentore;
- mantiene una distanza configurabile tra il detentore e ogni membro;
- applica una spinta graduale server-side senza teletrasporti;
- supporta mob, barche e chest boat che implementano la meccanica dei guinzagli;
- mantiene compatibile Universal Better Towing, migliorando il traino delle barche collegate a un mob;
- supporta anche collegamenti diretti tra entità già presenti;
- non modifica le interazioni normali del guinzaglio;
- non richiede mod o resource pack sul client;
- funziona per Java e Bedrock tramite Geyser;
- si ricarica con il comando di reload.

Parametri principali: leash-chain-physics.enabled, desired-distance, pull-strength, max-pull-speed, tick-period.

### Minecart Coupling

Minecart Coupling collega più carrelli in un convoglio usando l’oggetto vanilla IRON_CHAIN, visualizzato come chain di ferro.

Comportamento attuale:

- il primo click con una chain di ferro seleziona il carrello davanti;
- il secondo click con una chain di ferro su un altro carrello crea il collegamento;
- il convoglio usa una fisica server-side di traino tra carrelli;
- più collegamenti possono formare una catena di carrelli;
- Shift + click con una chain scollega tutti i collegamenti del carrello cliccato;
- la chain di ferro viene consumata quando il collegamento viene creato e restituita quando viene rimosso manualmente;
- i collegamenti vengono salvati in minecart-couplings.yml;
- i rapporti vengono mantenuti quando i carrelli vengono scaricati e ricaricati;
- i carrelli distrutti vengono rimossi dai collegamenti;
- non richiede mod o resource pack sul client;
- funziona tramite logica server-side per Java e Bedrock tramite Geyser;
- si ricarica con il comando di reload.

Parametri principali: minecart-coupling.enabled, desired-distance, pull-strength, max-pull-speed, tick-period.


Mount Sync conserva i rapporti tra cavalcature o veicoli e i loro passeggeri.

Comportamento attuale:

- registra ogni rapporto quando un’entità sale su una cavalcatura o un veicolo;
- conserva i rapporti tra mob cavalcabili, barche, chest boat, carrelli e passeggeri;
- salva i dati nel file mounts.yml;
- ripristina i passeggeri dopo chunk unload e ricaricamento;
- ripristina i rapporti dopo un riavvio quando le entità tornano disponibili;
- gestisce anche più livelli di passeggeri;
- rimuove il rapporto quando il giocatore o l’entità smonta volontariamente;
- rimuove i rapporti quando muore la cavalcatura o il passeggero;
- non impedisce gli smontaggi normali e non richiede mod o resource pack;
- funziona tramite logica server-side per Java e Bedrock tramite Geyser;
- si ricarica con il comando di reload.

Parametro principale: mount-sync.enabled.

### Universal Better Towing

Universal Better Towing permette a un mob cavalcabile controllato da un giocatore di trainare barche e chest boat tramite guinzaglio.

Comportamento attuale:

- quando il giocatore è in sella a un mob e applica un guinzaglio a una barca, il guinzaglio viene trasferito automaticamente al mob;
- supporta barche normali e chest boat;
- conserva i passeggeri già presenti nella barca;
- permette di collegare più barche allo stesso mob;
- usa la fisica vanilla del guinzaglio, senza mod o resource pack sul client;
- il legame resta gestibile con le normali interazioni di sgancio;
- il collegamento al mob viene salvato immediatamente da Leash Persistence e resta valido anche durante chunk unload e riavvio;
- funziona tramite API Paper server-side ed è progettato per Java e Bedrock tramite Geyser;
- si ricarica con il comando di reload.

Parametro principale: universal-better-towing.enabled.

### Leash Persistence

Leash Persistence salva i legami dei guinzagli e li ripristina quando il server o il chunk tornano disponibili.

Comportamento attuale:

- registra i guinzagli collegati a un giocatore o a un recinto;
- salva i dati nel file leashes.yml nella cartella del plugin;
- conserva i legami durante logout e riavvio;
- conserva i legami quando il chunk viene scaricato e ricaricato;
- ripristina il legame al rientro del giocatore o al caricamento dell’entità;
- rimuove i record quando il giocatore stacca manualmente il guinzaglio;
- rimuove i record quando l’entità muore;
- coordina Leash Recovery per evitare drop o duplicazioni durante un ripristino;
- si ricarica con il comando di reload.

Parametro principale: leash-persistence.enabled.

### Fletching Table potenziato

Il fletching table vanilla viene usato come stazione server-side con una GUI di tipo Workbench, uguale alla schermata del crafting table.

Comportamento attuale:

- apre una griglia 3x3 con slot risultato;
- crea frecce normali con flint, stick e feather;
- crea frecce incendiarie usando 8 frecce e 1 fire charge;
- crea frecce congelanti usando 8 frecce e 1 packed ice;
- crea frecce traccianti usando 8 frecce e 1 glow ink sac;
- applica al bersaglio rispettivamente fuoco, Slowness o Glowing;
- supporta Shift + click per la produzione rapida;
- restituisce correttamente gli ingredienti alla chiusura;
- usa nomi e descrizioni configurabili senza resource pack;
- si ricarica con il comando di reload.

Le frecce speciali sono oggetti vanilla con metadati server-side e non richiedono mod sul client.

Parametri principali: fletching-table.enabled, normal-arrows-enabled, fire-arrow, frost-arrow, tracking-arrow.

### Lupo Alfa

Lupo Alfa aggiunge una variante rara dei lupi vanilla senza creare una nuova entità client-side.

Comportamento attuale:

- solo i lupi generati naturalmente possono diventare alpha;
- probabilità predefinita del 5%, configurabile;
- scala 1.20, quindi circa il 20% più grande;
- 20 punti vita massimi e 6 danni d’attacco predefiniti;
- nome visibile configurabile: Lupo Alfa;
- viene salvato come alpha tramite Persistent Data Container e mantiene il ruolo dopo chunk unload e riavvio;
- quando l’alpha aggancia un bersaglio, i lupi selvatici vicini entro 12 blocchi condividono il bersaglio;
- lupi addomesticati, seduti o già morti non vengono trascinati nella formazione;
- lupi ottenuti da uova, comando o allevamento non diventano alpha automaticamente;
- usa un normale lupo vanilla, senza mod o resource pack;
- funziona tramite logica server-side per Java e Bedrock tramite Geyser;
- si ricarica con il comando di reload.

Parametri principali: alpha-wolf.enabled, natural-spawn-chance, scale, max-health, attack-damage, pack-radius, show-name, custom-name.

### Pozioni Vanilla Plus

Le quattro pozioni custom sono implementate e pronte per il test.

Comportamento attuale:

- Pozione della Fretta: Haste I e Haste II;
- Pozione dell’Isolamento: impedisce ai mob ostili di scegliere il giocatore come nuovo bersaglio entro 8 blocchi al livello I e 16 al livello II; il livello II cancella anche i bersagli già agganciati all’applicazione;
- Pozione del Silenzio: cancella gli eventi di gioco originati dal giocatore entro 8 blocchi al livello I e 16 al livello II, bloccando le vibrazioni sculk server-side;
- Pozione della Fortuna migliorata: Luck I e Luck II;
- due livelli per ogni pozione, senza livello III nella prima versione;
- ricette da Awkward Potion con ingrediente dedicato: Amethyst Shard, Obsidian, Echo Shard o Emerald;
- Glowstone Dust potenzia il livello, Redstone Dust prolunga la durata, Gunpowder crea la splash potion e Dragon’s Breath crea la lingering potion;
- durata base: 3:00 al livello I e 1:30 al livello II;
- durata prolungata: 8:00 al livello I e 4:00 al livello II;
- splash e lingering applicano rispettivamente il bilanciamento 75% e 25% definito dal plugin;
- sono oggetti POTION, SPLASH_POTION e LINGERING_POTION standard, senza mod o resource pack;
- tutte le ricette sono ricaricabili e configurabili in config.yml;
- funziona tramite logica server-side per Java e Bedrock tramite Geyser.

Parametri principali: vanilla-plus-potions.enabled, custom-effect-scan-period-ticks, potions.*, isolation.*, silence.*.

### Leash Recovery

- quando un giocatore stacca manualmente un’entità o un guinzaglio da un recinto, il plugin impedisce il drop vanilla e restituisce esattamente un LEAD all’inventario;
- se l’inventario è pieno, il LEAD viene lasciato ai piedi del giocatore;
- per sganci automatici causati da distanza, logout, morte del detentore o altri eventi non legati direttamente al giocatore, il plugin forza una caduta sicura del LEAD se l’evento non la prevedeva;
- gli eventi annullati da altri plugin non generano oggetti extra;
- la funzione è configurabile e ricaricabile.

Parametri principali: leash-recovery.enabled, leash-recovery.recover-automatic-breaks.

## Comando e permesso

- Comando: /vanillafixes reload
- Permesso: vanillafixes.admin
- Default del permesso: operator

Il reload rilegge la configurazione, ricrea le ricette e aggiorna le funzioni attive senza riavviare il server.

## Registro di sviluppo

| Funzionalità | Gruppo | Stato codice | Java | Bedrock/PlayStation |
|---|---:|---|---|---|
| Ricette Vanilla Plus | 1 | Implementata, pronta al test | Da testare | Da testare |
| Campfire Rest | 1 | Implementata, pronta al test | Da testare | Da testare |
| Catene arrampicabili+ | 2 | Implementata in 0.40.0, pronta al test | Da testare | Da testare |
| Goat Horn di gruppo | 1 | Implementata, pronta al test | Da testare | Da testare |
| Doppie porte e cancelli | 1 | Implementata, pronta al test | Da testare | Da testare |
| Bundle intelligente | 1 | Implementata, pronta al test | Da testare | Da testare |
| Leash Recovery | 2 | Implementata, pronta al test | Da testare | Da testare |
| Leash Persistence | 2 | Implementata, pronta al test | Da testare | Da testare |
| Universal Better Towing | 3 | Implementata, pronta al test | Da testare | Da testare |
| Mount Sync | 3 | Implementata, pronta al test | Da testare | Da testare |
| Minecart Coupling | 4 | Implementata, pronta al test | Da testare | Da testare |
| Leash Chain Physics | 4 | Implementata, pronta al test | Da testare | Da testare |
| Dual Mount | 4 | Implementata, pronta al test | Da testare | Da testare |
| Portal Convoy | 4 | Implementata, pronta al test | Da testare | Da testare |
| Fletching Table potenziato | 2 | Implementata, pronta al test | Da testare | Da testare |
| Pozioni Vanilla Plus | 3 | Implementata, pronta al test | Da testare | Da testare |
| Lupo Alfa | 5 | Implementata, pronta al test | Da testare | Da testare |
| Real Wagon — prototipo crossplay | Ambizioso | Prototipo tecnico conservato; carro completo sperimentale, non implementato | Da testare | Da testare |
| Mob Nests & Territories | 5 | Prototipo tecnico in revisione, non pronta al test | Da testare | Da testare |
| Build automatica Gradle | Struttura | Attiva | Verificata dalla CI | Non applicabile |
| Attività Vanilla Profonde | 6 | Approvata, da definire | Da testare | Da testare |
| Canali e chiuse navigabili | 7 | Approvata, da definire | Da testare | Da testare |
| Ormeggi e ancore | 7 | Approvata, da definire | Da testare | Da testare |
| Stazioni di carico Real Wagon | 7 | Approvata, da definire | Da testare | Da testare |
| Build Suite completa | 7 | Approvata, da definire | Da testare | Da testare |
| Bedrock Action Layer | 7 | Approvata, da definire | Da testare | Da testare |
| Crossplay Compatibility Probe | 7 | Approvata, da definire | Da testare | Da testare |
| Allay Logistics Network | 7 | Implementata, pronta al test | Da testare | Da testare |
| Allay Logistics Interdimensionale | 7 | Implementata, pronta al test; Overworld/Nether e più Allay A → B | Da testare | Da testare |
| Fallback automatico Bedrock | 7 | Approvata, da definire | Da testare | Da testare |
| Dolphin Navigator | 8 | Implementata, pronta al test | Da testare | Da testare |
| Bee Pollination | 8 | Implementata, pronta al test | Da testare | Da testare |
| Bat Echolocation | 8 | Implementata, pronta al test | Da testare | Da testare |
| Polar Bear Families e cavalcatura adulta | 8 | Implementata, pronta al test; breeding grizzly approvato ma da implementare | Da testare | Da testare |
| Bear Fishing Expedition | 8 | Implementata in 0.37.1, pronta al test | Da testare | Da testare |
| Stray Hunter Behavior | 8 | Implementata, pronta al test | Da testare | Da testare |
| Axolotl Reef Guardian | 8 | Da rivedere, non approvata | Non testato | Non testato |
| Sniffer Garden | 8 | Da rivedere, non approvata | Non testato | Non testato |
| Phantom Roosts | 8 | Implementata, pronta al test | Da testare | Da testare |
| Hoglin Herds | 8 | Implementata, pronta al test | Da testare | Da testare |
| Happy Ghast Extra Seats | Happy Ghast | Implementata in 0.38.0, pronta al test | Da testare | Da testare |
| Happy Ghast Aerial Boat Passenger | Happy Ghast | Implementata in 0.38.0, pronta al test | Da testare | Da testare |
| Copper Golem Logistics+ | 9 | Implementata in 0.38.0, pronta al test | Da testare | Da testare |
| Aurora nei biomi freddi | 9 | Implementata in 0.38.1, pronta al test | Da testare | Da testare |
| Vele e vento sulle barche | 9 | Implementata in 0.39.0, sperimentale e pronta al test | Da testare | Da testare |
| Geyser Extended Dimensions — ricerca sperimentale | Ricerca | Solo idea approvata, non implementata | Non testato | Non testato |
| Resto del backlog approvato | 2–4 | Pianificato | Da testare | Da testare |

## Roadmap

### Fase 0 — Configurazione e backlog

- [x] Confermare Minecraft 26.3.
- [x] Confermare Paper/Spigot.
- [x] Confermare Geyser.
- [x] Registrare il requisito Bedrock da PlayStation.
- [x] Registrare la lista completa approvata.
- [x] Registrare le esclusioni.
- [x] Definire l’ordine iniziale per difficoltà.

### Fase 1 — Struttura

- [x] Preparare il progetto Gradle.
- [x] Usare Paper API 26.3 e Java 25.
- [x] Aggiungere plugin.yml e config.yml.
- [x] Aggiungere il workflow GitHub Actions.
- [x] Pubblicare il JAR come artifact.
- [x] Aggiungere il comando reload e il permesso admin.
- [ ] Aggiungere istruzioni complete di build e installazione.
- [ ] Decidere se separare i plugin in progetti distinti.

### Fase 2 — Plugin facili

- [x] Ricette Vanilla Plus.
- [x] Campfire Rest.
- [x] Goat Horn di gruppo.
- [x] Doppie porte e cancelli sincronizzati.
- [x] Bundle intelligente.
- [x] Leash Recovery.
- [ ] Eseguire test Java aggregati.
- [ ] Eseguire test Bedrock da PlayStation tramite Geyser.
- [ ] Registrare e correggere eventuali problemi.
- [x] Implementare Fletching Table potenziato.

### Fase 3 — Plugin medi


- [x] Leash Persistence.
- [x] Universal Better Towing.
- [x] Definire la scheda tecnica delle pozioni custom.
- [x] Implementare e verificare le pozioni custom.
- [ ] Gestire casi limite e conflitti tra plugin.

### Fase 4 — Sincronizzazione e veicoli

- [x] Mount Sync.
- [x] Portal Convoy.
- [x] Minecart Coupling.
- [x] Leash Chain Physics.
- [x] Dual Mount.
- [x] Real Wagon — prototipo crossplay conservato.
- [ ] Real Wagon completo — ambizioso/sperimentale, da sviluppare dopo un nuovo prototipo crossplay.

### Fase 5 — Sistemi complessi

- [x] Lupo Alfa.
- [ ] Mob Nests & Territories (rimandato).
- [ ] Village Guards — sistema completo (da vedere dopo).
  - [ ] Village Guards — guardie base (da vedere dopo).
  - [ ] Village Alarm (da vedere dopo).
  - [ ] Guard Formations (da vedere dopo).
  - [ ] Weapon Handoff (da vedere dopo).
  - [ ] Village Caravans (da vedere dopo).
  - [ ] Guard Transformations (da vedere dopo).

### Fase 6 — Attività Vanilla Profonde

- [x] Approvare il gruppo di attività vanilla profonde.
- [ ] Definire il tiro con l’arco con fletching table e target block.
- [ ] Definire l’addestramento delle guardie.
- [ ] Definire gare con cavalli e Real Wagon.
- [ ] Definire percorsi di esplorazione con mappe e strutture vanilla.
- [ ] Definire fiere e mercati temporanei nei villaggi.
- [ ] Verificare che ogni modulo non duplichi funzioni vanilla o plugin già esistenti.
- [ ] Implementare i moduli approvati.
- [ ] Eseguire test Java e PlayStation tramite Geyser.

### Fase sperimentale — Geyser Extended Dimensions

- [x] Registrare l’idea come ricerca sperimentale.
- [ ] Studiare i limiti attuali di Geyser e Bedrock per Nether, End e dimensioni custom.
- [ ] Preparare un prototipo separato, senza coinvolgere la build attiva del plugin.
- [ ] Verificare su PlayStation le coordinate oltre Y=256.
- [ ] Verificare chunk, blocchi, entità, portali e sincronizzazione Java/Bedrock.
- [ ] Decidere se la soluzione è tecnicamente sostenibile.
- [ ] Non dichiarare la funzione pronta senza test reali su PlayStation.

### Fase 7 — Costruzione, veicoli e crossplay

- [x] Approvare canali e chiuse navigabili.
- [x] Approvare ormeggi e ancore.
- [x] Approvare stazioni di carico per Real Wagon.
- [x] Approvare la Build Suite completa.
- [x] Approvare Bedrock Action Layer.
- [x] Approvare Crossplay Compatibility Probe.
- [x] Approvare Allay Logistics Network con distanza 256–512 blocchi e relay per tratte lunghe.
- [x] Approvare il fallback automatico Bedrock.
- [ ] Verificare collisioni con funzioni vanilla e plugin già esistenti.
- [x] Definire e implementare Allay Logistics Network: stazioni, collegamenti, trasporto completo, pathfinding e pausa sicura.
- [x] Approvare Allay Logistics Interdimensionale con ritorno automatico alla stazione A e permanenza entro 5 blocchi quando inattivo.
- [x] Implementare passaggio Overworld/Nether tramite portali vanilla, persistenza del carico e più Allay sulla stessa tratta A → B.
- [ ] Estendere in futuro la tratta interdimensionale all’End.
- [ ] Definire la scheda tecnica degli altri moduli.
- [ ] Implementare gli altri moduli uno alla volta con build riuscita.
- [ ] Eseguire test Java e PlayStation tramite Geyser.

### Fase 8 — Miglioramenti mob vanilla

- [x] Approvare Bat Echolocation.
- [x] Implementare Bat Echolocation (pronta al test).
- [x] Approvare Polar Bear Families e cavalcatura adulta.
- [x] Implementare Polar Bear Families e cavalcatura adulta (pronta al test).
- [x] Implementare Bear Fishing Expedition in versione 0.37.1 con controllo di distanza, pathfinding e rimborso in caso di fallimento (pronta al test).
- [x] Approvare love mode e breeding dei grizzly con eredità automatica del proprietario.
- [ ] Implementare love mode e breeding dei grizzly con cucciolo già addomesticato al proprietario dei genitori.
- [x] Approvare Stray Hunter Behavior.
- [x] Implementare Stray Hunter Behavior (pronta al test).

- [x] Approvare Dolphin Navigator.
- [x] Implementare Dolphin Navigator (pronta al test).
- [x] Approvare Bee Pollination.
- [x] Implementare Bee Pollination (pronta al test).
- [ ] Rivedere Axolotl Reef Guardian (non approvata).
- [ ] Rivedere Sniffer Garden (non approvata).
- [x] Approvare Phantom Roosts.
- [x] Implementare Phantom Roosts (pronta al test).
- [x] Approvare Hoglin Herds.
- [x] Implementare Hoglin Herds (pronta al test).

### Fase 9 — Happy Ghast, logistica e ambienti

- [x] Implementare Happy Ghast Extra Seats fino a 8 giocatori totali.
- [x] Implementare Happy Ghast Aerial Boat Passenger.
- [x] Implementare Copper Golem Logistics+ senza duplicare lo smistamento vanilla delle chest.
- [x] Implementare Aurora nei biomi freddi con particelle, suoni vanilla e Benedizione dell’Aurora.
- [x] Implementare Vele e vento con particelle private ai passeggeri della barca a vela.
- [x] Estendere Catene arrampicabili+ con segmenti corda vanilla `HANGING_ROOTS`.
- [ ] Eseguire test Java e PlayStation tramite Geyser.
- [ ] Verificare che ogni comportamento sia assente dalla vanilla 26.3 o rappresenti un’estensione reale.
- [ ] Definire interazioni, distanze, durate e condizioni per ogni mob.
- [ ] Implementare un modulo alla volta senza creare nuove entità.
- [ ] Verificare chunk unload, riavvio, portali, veicoli e convogli.
- [ ] Eseguire test Java e PlayStation tramite Geyser.

## Documentazione di test

La checklist operativa è nel file TESTING.md. La build 0.38.0 è riuscita nella run 439; la 0.38.1 aggiunge la Benedizione dell’Aurora ed è in compilazione. Include Paper, estensione Geyser e pack Bedrock sperimentale, con Happy Ghast Extra Seats, Happy Ghast Aerial Boat Passenger, Copper Golem Logistics+ e Aurora pronti per il test insieme ai moduli già completati. Mob Nests & Territories, Pufferfish Sentinels e Drowned Coastal Patrol restano esclusi dal codice attivo. La checklist copre anche capienza massima di 8 giocatori, barche trainate in volo, contenitori extra del Copper Golem, effetti dell’Aurora e verifiche Java e PlayStation/Geyser.

Un plugin è pronto per la fase di test quando:

- il codice è completo per il comportamento approvato;
- la configurazione è presente;
- la build GitHub Actions è riuscita;
- la checklist è stata aggiornata;
- non restano dipendenze o passaggi di sviluppo necessari prima del test pratico.

## Decisioni ancora aperte

- La build precisa di Paper/Spigot usata sul server reale.
- L’eventuale presenza di Floodgate.
- Verificare in gioco gli effetti e il bilanciamento delle pozioni custom già definiti nella scheda tecnica.
- La separazione futura in più progetti o plugin JAR.
- La strategia finale di distribuzione, release e rollback.

- Valutare in futuro Axolotl Reef Guardian, attualmente non approvata.
- Valutare in futuro Sniffer Garden, attualmente non approvata.

## Regole per le chat future

1. Leggere prima questo README.
2. Non ripetere decisioni già registrate.
3. Distinguere tra confermato, in corso e da decidere.
4. Aggiornare README e TESTING.md dopo ogni aggiunta o decisione.
5. Seguire l’ordine tecnico salvo nuova decisione.
6. Considerare sempre Java e Bedrock da PlayStation tramite Geyser.
7. Non inserire credenziali, token, IP privati o dati sensibili nella repository.
8. Prima di dichiarare una funzione completata, verificare codice, configurazione e build.

## Cronologia

- 2026-12-29 — Implementato Parrot Sentinella in versione 0.33.0: pappagallo sulla spalla o seduto come sentinella, colori per categorie di minaccia e allarme verde speciale per Creeper alle spalle. La build finale e il test Java + PlayStation/Geyser sono ancora in verifica.
- 2026-12-29 — Approvato e implementato **Wolf Armor Enchanting** in versione 0.34.0: la Wolf Armor vanilla entra nell’enchanting table con offerte vanilla selezionate e nell’incudine con libri incantati; esclusi gli incantesimi senza effetto utile, nessun custom enchant e nessuna GUI custom. Build riuscita nella run 339; test Java + PlayStation/Geyser ancora da eseguire.
- 2026-12-29 — Approvato e implementato **Experience Bottle Plus** in versione 0.35.0: la Bottle o’ Enchanting vanilla rilascia casualmente 16–32 XP per utilizzo, con trade del chierico invariato e valori configurabili. Build riuscita nella run 346; test Java + PlayStation/Geyser ancora da eseguire.
- 2026-12-29 — Chiarito il confine tra gameplay e test: Grizzly Bears resta a generazione naturale nei biomi configurati, mentre `/vanillafixes grizzly-test spawn [family|adult|cub]` è disponibile solo agli admin con `vanillafixes.testing` per il collaudo; nessun giocatore normale può usarlo. Build 0.36.0 riuscita nella run 374, artifact `VanillaFixes-5dbbffcfef7fc1a43542d994b5d42505fdd041d7`; modulo disattivato di default e test PlayStation obbligatorio.
- 2026-12-29 — Approvata come nuova estensione da definire **Bear Fishing Expedition**: orso polare/grizzly addomesticato, ordine con Shift + click destro e merluzzo/salmone, spedizione fisica in acqua, tre estrazioni dalla pesca vanilla e ritorno con tre drop vicino al proprietario. Definito cooldown predefinito di **2 minuti**; l’idea resta da implementare dopo la conferma finale dell’interazione.
- 2026-12-29 — Implementata **Bear Fishing Expedition** in versione 0.37.0: Shift + click destro con merluzzo/salmone, raggiungimento fisico dell’acqua, 25 secondi di pesca, tre estrazioni dalle loot table vanilla, ritorno dal proprietario, tre drop e cooldown di due minuti. Nessun loot custom, GUI, comando o resource pack. Build riuscita nella run 404, artifact `VanillaFixes-b440bf1927c480cc25ab443e02549812d64ebe64`.
- 2026-12-29 — Estesi i limiti della Bear Fishing Expedition nella versione 0.37.1: giocatore entro 12 blocchi, acqua entro 24 blocchi orizzontali e 8 verticali, timeout percorso di 60 secondi e rimborso del pesce se l’orso non riesce a raggiungere l’acqua. Build riuscita nella run 407, artifact `VanillaFixes-fc331877ba35f3a0c54f1ed8a76ba670b681afc9`; test Java + PlayStation/Geyser ancora da eseguire.
- 2026-12-29 — Spostato Real Wagon completo tra i progetti ambiziosi/sperimentali: il prototipo tecnico crossplay resta conservato, mentre carro completo, trainanti, quattro posti, casse e carovana richiederanno una fase dedicata di compatibilità Java + Bedrock/Geyser.
- 2026-12-29 — Implementati Happy Ghast Extra Seats, Happy Ghast Aerial Boat Passenger, Copper Golem Logistics+ e Aurora nei biomi freddi nella versione 0.38.0. Build finale riuscita nella run 439, artifact `VanillaFixes-5a9722a1e96cc6d796b33520bc8b2068ba881bc4`; test pratico Java + PlayStation/Geyser ancora da eseguire.
- 2026-12-29 — Approvata e implementata la **Benedizione dell’Aurora** in versione 0.38.1: Visione notturna I, rigenerazione minima, Velocità I dopo esposizione prolungata e rara Fortuna I, applicate solo all’aperto ai giocatori coinvolti. Build riuscita nella run 446, artifact `VanillaFixes-15c0eaa97d4f81d565dd60a6b1c209ca0f435b8d`; test Java + PlayStation/Geyser ancora da eseguire.
- 2026-12-29 — Approvato e implementato **Vele e vento** in versione 0.39.0: banner come vela, direzione del vento variabile, bonus server-side per barche a vela e particelle inviate soltanto ai passeggeri del veicolo. Modulo sperimentale; build e test Java + PlayStation/Geyser ancora da verificare.
- 2026-12-29 — Esteso **Catene arrampicabili+** in versione 0.40.0: oltre alle colonne di `IRON_CHAIN`, il modulo riconosce `HANGING_ROOTS` come segmento corda vanilla e permette colonne miste continue. Nessun blocco custom, resource pack o entità aggiuntiva; build e test Java + PlayStation/Geyser ancora da verificare.
- 2026-12-29 — Spostate **Stagioni vive** nella sezione “Da vedere più avanti” in due varianti: ambientale con i vincoli approvati e completa con possibili effetti su clima, natura e gameplay da valutare in futuro. Nessuna delle due varianti è in roadmap attiva.
- 2026-12-29 — Approvate le **Lucciole ambientali** come effetto cosmetico server-side: particelle notturne in biomi naturali, senza mob, drop, AI, luce reale o modifiche al gameplay. Compatibilità Java + PlayStation/Geyser obbligatoria prima dello sviluppo definitivo.
- 2026-12-29 — Approvate le **Stelle cadenti** come evento ambientale raro e sincronizzato: scia di particelle vanilla di 2–4 secondi, senza entità, loot o effetti gameplay. Compatibilità Java + PlayStation/Geyser obbligatoria prima dello sviluppo definitivo.
- 2026-12-30 — Approvata l’estensione **Horse Armor Enchanting** con incantesimi vanilla sensati e il nuovo incantesimo custom **Salto/Jump**, esclusivo delle armature dei cavalli: tre livelli con bonus bilanciato del 10%, 20% e 30% sulla forza di salto naturale. Table e incudine resteranno vanilla; nessun codice ancora implementato. La resa e l’interazione su Java + Bedrock/PlayStation tramite Geyser dovranno essere verificate prima della build definitiva.
- 2026-12-30 — Chiarito **Salto/Jump**: il cavallo mantiene il normale danno da caduta in base alla distanza percorsa; l’incantesimo aumenta soltanto il salto e non concede immunità.
- 2026-12-30 — Aggiunte alle **idee in forse** le **Stazioni ferroviarie intelligenti** e il **Dispenser agricolo**. Entrambe restano fuori dalla roadmap attiva, senza codice, build o test finché non verranno approvate definitivamente.
- 2026-12-29 — Esteso Parrot Sentinella in versione 0.38.2: quando un Creeper entra nella zona critica alle spalle, il pappagallo invia una delle cinque frasi approvate in chat, usando il proprio nome o quello della targhetta. Il messaggio è limitato al proprietario e ai giocatori entro il raggio configurato. Build riuscita nella run 453, artifact `VanillaFixes-2d8ef69cef399e06710eac17e01d27d15500ad83`; test Java + PlayStation/Geyser ancora da eseguire.

- 2026-12-29 — Approvato **Parrot Sentinella** come nuovo miglioramento mob: pappagallo addomesticato mobile sulla spalla o sentinella fissa da seduto, allarme server-side per mob ostili entro 16 blocchi con suoni e particelle vanilla, compatibile con Geyser/PlayStation e ancora da sviluppare e testare. **Gravity Catcher scartato** e non inserito nella roadmap.

- 2026-12-29 — Aggiunto requisito sperimentale Happy Ghast Aerial Boat Passenger: un giocatore deve poter restare nella barca o chest boat mentre il Happy Ghast la traina in volo. Il plugin dovrà superare il limite vanilla, mantenere il passeggero sincronizzato e garantire un comportamento sicuro su Java + Bedrock/Geyser prima di essere dichiarato pronto.

- 2026-12-29 — Approvato come obiettivo sperimentale Happy Ghast Extra Seats: massimo 8 giocatori totali sullo stesso Happy Ghast, con un pilota e sette passeggeri. La funzionalità resterà non implementata finché il posizionamento e il dismount non saranno verificati su Java e Bedrock tramite Geyser/PlayStation.

- 2026-12-29 — Approvati Conduit Relay Network e Chiseled Bookshelf Sequencer. Il primo estende Conduit Power lungo tunnel d’acqua collegati tra conduit attivi; il secondo usa i sei slot di un chiseled bookshelf come sequenza redstone a passi attivi e pause. Entrambi restano da implementare, compilare e testare su Java + Bedrock/Geyser.

- 2026-12-29 — Approvato Copper Golem Logistics+: estensione del raggio a 64 blocchi orizzontali e 16 verticali come default, massimo configurabile 96×24, supporto futuro a barili, shulker box posizionate, chest boat e chest minecart parcheggiati, con gestione sicura dei chunk e dei trasferimenti. Nessun codice o test ancora eseguito.

- 2026-12-29 — Approvate per ora Teleferiche a catena e Volpe Raccoglitrice come nuove idee da definire: nessun codice attivo, nessuna build e nessun test ancora eseguito. Entrambe dovranno restare server-side e compatibili con Java + Bedrock tramite Geyser.

- 2026-12-29 — Approvata l’interazione definitiva del Lupo Segugio: bussola vanilla + Shift + click destro per designare il lupo, click destro con bussola per attivare la ricerca; l’interazione a mano vuota resta vanilla per sedere/alzare il lupo.

- 2026-12-29 — Definita la sicurezza del Lupo Segugio: davanti a mob ostili il lupo non insegue, si ferma e avvisa; difende solo proprietario o se stesso quando vengono attaccati e non entra in inseguimenti pericolosi.

- 2026-12-29 — Approvato il modulo Lupo Segugio: un solo lupo designato per giocatore, attivazione manuale dopo la morte, guida fisica verso drop e punto del decesso, nessun teletrasporto; il lupo si ferma oltre 12 blocchi di distanza e riparte entro 8 blocchi. Restano da definire codice e test Java + PlayStation/Geyser.

- 2026-12-29 — Mulini e ruote idrauliche spostati in **idee in forse**: esclusa per ora la parte di crafting automatico, da rivalutare soltanto come pompa idraulica originale collegata a canali e chiuse. Nessun codice o test attivo.

- 2026-12-28 — Implementate Termiche naturali per Elytra e Catene arrampicabili. Le termiche usano campfire, soul campfire, lava e magma block durante il volo con Elytra; le catene verticali continue ancorate diventano scalabili tramite input avanti/salto e sneak. Versione 0.32.0 compilata con successo nella run 314, artifact `VanillaFixes-3ff6d3a93a1536f18c03075b5aa709b14ab601d6` pubblicato. Pronte per il test pratico Java + PlayStation/Geyser.

- 2026-12-28 — Implementata Scortecciatura tramite crafting: ricette shapeless per tutti i legni, ascia preservata con incantesimi, danno applicato tramite logica Paper/vanilla, click sinistro singolo e Shift + click sinistro in batch; il batch si ferma se l’ascia si rompe, lasciando intatta la legna restante. Versione 0.31.0 compilata con successo nella run 306, artifact `VanillaFixes-d4908efd63b45a6891bc884494c5627680f03122` pubblicato. Pronta per il test pratico Java + PlayStation/Geyser.

- 2026-12-27 — Implementata Allay Logistics Interdimensionale Overworld/Nether: stazioni collegate tramite portali vanilla vicini, carico persistente durante il passaggio, ritorno vuoto alla sorgente A, permanenza entro 5 blocchi da A quando inattivo e supporto a più Allay sulla stessa tratta A → B. Versione 0.30.0 compilata con successo nella run 298, artifact VanillaFixes-bbc74964bb88692e734fc48da6292b3d35c1dbab pubblicato. L’End resta fuori dalla prima implementazione.

- 2026-12-27 — Confermata la tratta Allay unidirezionale A → B con supporto a più Allay sulla stessa linea: carichi separati, consegna a B, ritorno vuoto ad A e nessun trasferimento inverso.

- 2026-12-27 — Approvata solo l’estensione Allay Logistics Interdimensionale; Vanilla Production Line esclusa. Definito che ogni Allay ha la sorgente A come casa, resta inattivo entro 5 blocchi senza guinzaglio e torna alla sorgente dopo la consegna. L’estensione userà portali vanilla e resterà in pausa in caso di destinazione non disponibile.

- 2026-12-27 — Chiarito che la destinazione B di Allay Logistics Network non deve essere una Copper Chest: sono validi tutti i contenitori supportati, mentre la Copper Chest resta un’opzione utile per il deposito centrale del Copper Golem.

- 2026-12-27 — Esteso Allay Logistics Network: supporto per chest doppie da 54 slot, Copper Chest e varianti ossidate/waxed. Una Copper Chest di destinazione può fungere da deposito centrale per il successivo smistamento del Copper Golem. Versione 0.29.0 compilata con successo nella run 284, artifact VanillaFixes-ac97853446e191574db6267a59b80f95a490caf6 pubblicato.

- 2026-12-27 — Revisionata Allay Logistics Network su decisione dell’utente: rimosso l’oggetto-filtro; l’Allay trasferisce tutto il contenuto della sorgente, anche materiali misti, in più viaggi e riparte quando arrivano nuovi oggetti. Versione 0.28.0 compilata con successo nella run 279, artifact VanillaFixes-694061a11e5b73e120dd972cb8f5a482b7fd5701 pubblicato. Pronta per il test pratico Java + PlayStation/Geyser.

- 2026-12-27 — Implementata Allay Logistics Network: stazioni Note Block + Chest/Trapped Chest/Barrel, collegamenti espliciti Shift + click, filtro tramite oggetto campione, trasporto chest-to-chest con pathfinding Paper, distanza predefinita 256 e limite 512, pausa sicura per chunk scarichi o destinazioni piene. Versione 0.27.0 compilata con successo nella run 273, artifact VanillaFixes-b7d660cec4b0aeaaf0fe62a90a96cf3cd1acb7bf pubblicato. Pronta per il test pratico Java + PlayStation/Geyser.

- 2026-12-26 — Repository verificata e README impostato come memoria operativa.
- 2026-12-26 — Registrati Minecraft 26.3, Paper/Spigot, Geyser e requisito PlayStation Bedrock.
- 2026-12-26 — Registrato e approvato il backlog completo con le esclusioni.
- 2026-12-26 — Creato il progetto Gradle Paper 26.3/Java 25 con build GitHub Actions e artifact JAR.
- 2026-12-26 — Implementate ricette Vanilla Plus configurabili.
- 2026-12-26 — Implementato Campfire Rest.
- 2026-12-26 — Aggiunti reload, permessi, validazioni e checklist.
- 2026-12-26 — Implementato Goat Horn di gruppo.
- 2026-12-26 — Implementate Doppie porte e cancelli sincronizzati.
- 2026-12-26 — Implementato Bundle intelligente.
- 2026-12-26 — Rimossa la riparazione tramite smithing table dal backlog: l’incudine vanilla è già sufficiente.
- 2026-12-26 — Implementato Leash Recovery con recupero nell’inventario del giocatore e drop sicuro per gli sganci automatici.
- 2026-12-26 — Corretto Bundle intelligente: whitelist dinamica di più materiali, aggiunta volontaria di nuovi tipi con Shift + click o accovacciandosi; versione 0.6.1 compilata con successo nella run 62, artifact VanillaFixes-b358f15f38e32d808b863d04d5a08df9c8a742b1 pubblicato.
- 2026-12-26 — Whistle & Recall spostato nello stato in forse.
- 2026-12-26 — Pet Boarding scartato: la meccanica vanilla copre già l’imbarco base spingendo il mob.
- 2026-12-26 — Implementato Fletching Table potenziato con GUI Workbench vanilla, frecce incendiarie, congelanti e traccianti; versione 0.7.0 compilata con successo nella run 72, artifact VanillaFixes-af99de69f90791fdf1a22db327a813440d51a27b pubblicato.
- 2026-12-26 — Implementato Leash Persistence con salvataggio su `leashes.yml`, ripristino dopo logout/riavvio/chunk e coordinamento con Leash Recovery; versione 0.8.0 compilata con successo nella run 84, artifact `VanillaFixes-79586e3c7bbe927ab4d0eaf117076c190c6f5fa8` pubblicato.
- 2026-12-26 — Implementato Universal Better Towing: barche e chest boat collegabili a un mob cavalcato tramite guinzaglio, con passeggeri mantenuti e persistenza integrata; versione 0.9.0 compilata con successo nella run 97, artifact `VanillaFixes-3aee0f1684fe38a7d6834c146eb149578a8c328f` pubblicato.
- 2026-12-26 — Universal Better Towing confermato come completato e pronto per il test.
- 2026-12-26 — Boat Stability messo in forse: non verrà implementato finché non emergono desync riproducibili oltre il comportamento vanilla.
- 2026-12-26 — Prossimo plugin selezionato: Mount Sync.
- 2026-12-26 — Implementato Mount Sync con persistenza dei rapporti cavalcatura/veicolo-passeggero su mounts.yml; versione 0.10.0 compilata con successo nella run 107, artifact `VanillaFixes-0d0cb301850080cb8e8bb49ba6023fc250d2e2a8` pubblicato.
- 2026-12-26 — Prossimo plugin selezionato: Minecart Coupling.
- 2026-12-26 — Implementato Minecart Coupling con collegamenti tramite chain di ferro e fisica server-side del convoglio; versione 0.11.0 compilata con successo nella run 118, artifact `VanillaFixes-68546fc5d41a0f806d1007b7f9892ceee772df1f` pubblicato.
- 2026-12-26 — Prossimo plugin selezionato: Leash Chain Physics.
- 2026-12-26 — Implementato Leash Chain Physics con carovane di entità legate e fisica server-side configurabile; versione 0.12.0 compilata con successo nella run 125, artifact `VanillaFixes-ca35aabb22664c1f5df5bdb9b9c7369d99895a3b` pubblicato.
- 2026-12-26 — Prossimo plugin selezionato: Dual Mount.
- 2026-12-26 — Implementato Dual Mount con secondo passeggero controllato e persistenza tramite Mount Sync; versione 0.13.0 compilata con successo nella run 132, artifact `VanillaFixes-3b45f6b1d92accc7d646c0c4fc7c700ba1a2d671` pubblicato.
- 2026-12-26 — Corretto Dual Mount: il secondo giocatore può salire con la normale interazione a mano vuota; sneak non è più obbligatorio per default.
- 2026-12-26 — Modifica Dual Mount compilata con successo nella run 138, artifact `VanillaFixes-019783de5ed0a095a3f9468e490cdc2c9d5272e6` pubblicato.
- 2026-12-26 — Real Wagon rimandato: resta nel backlog approvato, ma verrà affrontato più avanti. Definita la scheda tecnica: due trainanti, due posti anteriori, quattro posteriori e due casse.
- 2026-12-26 — Prossimo plugin selezionato: Portal Convoy.
- 2026-12-26 — Implementato Portal Convoy con sincronizzazione di veicoli, passeggeri e mob legati attraverso i portali; versione 0.14.0 compilata con successo nella run 147, artifact `VanillaFixes-ae2028861ffa6131fd01907ac16be15e2ac7596f` pubblicato.
- 2026-12-26 — Portal Convoy completato; Real Wagon resta rimandato.
- 2026-12-26 — Prossimo plugin selezionato: Pozioni Vanilla Plus. Definita la scheda tecnica: due livelli, ricette, durate, versioni bevibili/splash/lingering e comportamento server-side di Isolamento e Silenzio.
- 2026-12-26 — Implementate le Pozioni Vanilla Plus con ricette di brewing configurabili e compatibilità server-side Java/Geyser; versione 0.15.0 compilata con successo nella run 155.
- 2026-12-26 — Rilevati i conflitti di Sugar e Rabbit’s Foot con ricette vanilla; sostituiti con Amethyst Shard ed Emerald e aggiornata la versione a 0.15.1. Build riuscita nella run 163, artifact `VanillaFixes-4359f0243cd0c0905b4c3a71f1adcca8a3cd5e61`.
- 2026-12-26 — Prossimo plugin selezionato: Lupo Alfa.
- 2026-12-26 — Implementato Lupo Alfa: variante naturale rara con scala 1.20, 20 HP, 6 danni e condivisione del bersaglio tra lupi selvatici vicini; versione 0.16.0 compilata con successo nella run 169, artifact `VanillaFixes-a4aa00a47361f420f8a120aba58e8cbbd94d02b1` pubblicato.
- 2026-12-26 — Lupo Alfa completato e pronto per il test; prossimo plugin selezionato: Mob Nests & Territories.
- 2026-12-26 — Implementato Mob Nests & Territories con marker invisibili persistenti, rinforzi configurabili e condivisione dei bersagli; versione 0.17.0 compilata con successo nella run 175, artifact `VanillaFixes-d750ef98c2776704468676ed33bd18daf494322e` pubblicato.
- 2026-12-26 — Revisione richiesta per Mob Nests & Territories: il marker invisibile non rende la tana riconoscibile e i rinforzi dello stesso tipo non danno una composizione di branco soddisfacente. Il prototipo non è considerato pronto al test e Village Guards viene rimandato.
- 2026-12-26 — Mob Nests & Territories rimosso dal plugin attivo e rimandato: listener, sorgente e configurazione non vengono più inclusi nella build attiva, mentre il prototipo resta nella cronologia Git per una futura riscrittura. Versione 0.18.0 compilata con successo nella run 184, artifact `VanillaFixes-b730e7f3be1e3383fd797820383c5882e1307f5d` pubblicato. Prossimo plugin: Village Guards.
- 2026-12-26 — Village Guards e i sistemi collegati rimandati per una fase futura più calma; prossimo plugin da scegliere. Registrati come moduli di un unico sistema, non come plugin separati. Player Villages escluso dal progetto. Tutti i sei moduli sono stati classificati come da vedere dopo.
- 2026-12-26 — Real Wagon aggiornato su decisione dell’utente: il giocatore sceglie se usare uno o due trainanti davanti; il secondo, se presente, segue sincronizzato.
- 2026-12-26 — Avviata la definizione tecnica crossplay di Real Wagon: prima del codice completo verrà validato un prototipo Java + Geyser/Bedrock su PlayStation, con pack Bedrock server-sent e adapter Geyser separato.
- 2026-12-26 — Avviato il prototipo tecnico Real Wagon: JAR Paper con registro UUID, comando di spawn controllato e modulo Geyser separato con pack Bedrock incorporato. Il prototipo è disattivato di default e non è pronto al test finale.
- 2026-12-26 — Build 0.19.0 aggiornata e riuscita nella run 201 dopo la correzione del mapping Geyser; artifact `VanillaFixes-d0a0e9fa8641625972bf89a0e2cf98d4de856077` pubblicato.
- 2026-12-26 — Corretto il primo spawn del prototipo: il mapping Geyser usa il tipo vanilla riservato `command_block_minecart`, evitando che il registro UUID venga letto dopo il pacchetto di spawn.
- 2026-12-26 — Whistle & Recall e Boat Stability rimossi definitivamente dal progetto e aggiunti agli elementi esclusi.


- 2026-12-26 — Definito il layout del carro completo: due posti anteriori per guidatore e passeggero, due posti posteriori su panche contrapposte (uno di fronte all’altro), quattro giocatori totali; il mockup visivo è solo riferimento estetico e non rappresenta l’implementazione attuale.

- 2026-12-27 — Verificato sulle note ufficiali di Minecraft 26.3 che sella e Name Tag sono già craftabili in vanilla; rimosse dal plugin le ricette duplicate e aggiornata la versione a 0.19.1. La sella usa 3 cuoio + 1 lingotto di ferro, la Name Tag 1 carta + 1 pepita metallica.

- 2026-12-27 — Nuova regola di progetto: verificare sempre la vanilla 26.3 Java/Bedrock e Paper/Geyser prima di proporre o confermare una funzione; non verranno più duplicate funzioni già presenti nel gioco.

- 2026-12-27 — Verificato il panorama dei plugin Paper/Spigot: tombe, tree feller, auto-replant, protezione raccolti, stazioni per carrelli, statistiche animali e pesca hanno già soluzioni dedicate; non vengono aggiunti come doppioni.

- 2026-12-27 — Approvata la nuova area Attività Vanilla Profonde: tiro con l’arco, addestramento delle guardie, gare con cavalli e carri, percorsi di esplorazione con mappe, fiere e mercati temporanei nei villaggi. Tutti i moduli restano da definire e implementare.
- 2026-12-27 — Aggiunta una sezione sperimentale per studiare la possibilità di rendere Nether, End o dimensioni custom oltre Y=256 realmente giocabili da Bedrock su PlayStation; non è una funzione implementata e richiederà un prototipo/fork Geyser separato.
- 2026-12-27 — Approvate nuove direzioni per costruzione, veicoli e crossplay: Canali e chiuse navigabili, Ormeggi e ancore, Stazioni di carico Real Wagon, Build Suite completa, Bedrock Action Layer, Crossplay Compatibility Probe e Fallback automatico Bedrock. Tutte restano da definire e implementare.
- 2026-12-27 — Approvati quattro miglioramenti per mob vanilla esistenti: Dolphin Navigator, Strider Convoy, Bee Pollination e Armadillo Alarm. Restano da definire e implementare, senza nuove entità o modelli.
- 2026-12-27 — Approvati altri sei miglioramenti ai mob vanilla: Bat Echolocation, Pufferfish Sentinels, Polar Bear Families con cavalcatura adulta, Rabbit Burrows, Guardian Ecosystem e Stray Hunter Behavior. La cavalcatura dell’orso richiederà un prototipo di guida Java + PlayStation.

- 2026-12-27 — Approvati undici miglioramenti ai mob vanilla in una fase precedente: Turtle Sanctuary, Witch Hut Life, Axolotl Reef Guardian, Mooshroom Pasture, Ravager Siege, Snow Golem Winterkeeper, Sniffer Garden, Phantom Roosts, Frog Wetlands, Hoglin Herds e Drowned Coastal Patrol.
- 2026-12-27 — Drowned Coastal Patrol rimosso dal progetto su richiesta: non entra più nella roadmap, nella tabella attiva o nei test.

- 2026-12-27 — Pufferfish Sentinels rimosso dal codice, dalla configurazione, dalla checklist e dal backlog attivo dopo revisione: non aggiungeva abbastanza valore al gameplay. La versione di sviluppo passa a 0.19.3 e il modulo non verrà testato.

- 2026-12-27 — Revisione backlog mob: eliminati Strider Convoy, Armadillo Alarm, Rabbit Burrows, Guardian Ecosystem, Turtle Sanctuary, Witch Hut Life, Mooshroom Pasture, Ravager Siege, Snow Golem Winterkeeper e Frog Wetlands. Axolotl Reef Guardian e Sniffer Garden spostati in revisione e non approvati.

- 2026-12-27 — Approvata Allay Logistics Network come idea futura: stazioni note block + chest/barrel registrate senza cartelli, collegamenti espliciti, distanza 256–512 blocchi e relay per tratte lunghe.
- 2026-12-27 — Revisionate le specifiche di Dolphin Navigator, Bee Pollination e Bat Echolocation: il delfino sceglie un leader del gruppo e conduce alla zona configurata più vicina; le api accelerano raccolti e sapling; i pipistrelli usano segnali colorati blu/verde/viola visibili anche a Bedrock.

- 2026-12-27 — Avviata l’implementazione di Dolphin Navigator: destinazioni configurabili con comando admin, selezione del leader del gruppo, giro attorno al leader, guida verso la destinazione più vicina e segnali direzionali server-side. Versione 0.20.0 compilata con successo nella run 228, artifact VanillaFixes-0744d17a56bf49dbe876b5e005c03b1aa4906e56.

- 2026-12-27 — Avviata l’implementazione di Bee Pollination: le api con polline accelerano in modo limitato coltivazioni e sapling vicini, con cooldown e massimo bersagli per viaggio. Versione 0.21.0 compilata con successo nella run 231, artifact VanillaFixes-1a5e60b7fa63b403af399874b0c8aa5c90de0935.

- 2026-12-27 — Implementata Bat Echolocation: segnali DUST blu/verde/viola per grotte, uscite e strutture sotterranee, con suono/actionbar server-side e compatibilità senza resource pack. Versione 0.22.0 compilata con successo nella run 235, artifact `VanillaFixes-fcd2c4e5107fd66a4cdcd2a6ff0ab27bbf5cc88a`.
- 2026-12-27 — Implementati Polar Bear Families e Stray Hunter Behavior: versione 0.24.0 compilata con successo nella run 251, artifact `VanillaFixes-bbf3a1a9132a874813d4ed1aa7cc8ca412da934f`.
- 2026-12-27 — Implementati Phantom Roosts: versione 0.25.0 compilata con successo nella run 259, artifact `VanillaFixes-1342e857e9f832e6b759fa480ed687e7164bd58c`.
- 2026-12-27 — Implementati Hoglin Herds: versione 0.26.0 compilata con successo nella run 265, artifact `VanillaFixes-b6bfd7308c7c0ca0696364d16fd4f0717623802f`.
