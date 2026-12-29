# Checklist di test VanillaFixes

Questa checklist serve per verificare i moduli pronti sul server reale Paper/Spigot 26.3.

## Compatibilità crossplay

Ogni sezione va provata sia da Java Edition sia da Bedrock tramite PlayStation/Geyser. Il plugin esegue la logica sul server e non richiede mod installate sul client.

## Installazione

- [ ] Scaricare l'[artifact 0.40.0 della run 468](https://api.github.com/repos/Cescolone/VanillaFixes-Minecraft-Plugins-/actions/artifacts/18176766695/zip).
- [ ] Inserire il JAR nella cartella plugins del server.
- [ ] Riavviare il server.
- [ ] Controllare la console: non devono esserci errori di caricamento.
- [ ] Verificare che il plugin risulti attivo con /plugins.

## Ricette

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

Le ricette di sella e Name Tag sono vanilla in Minecraft 26.3 e non vengono testate come aggiunte del plugin.

- [ ] Craftare elmo, corazza, gambali e stivali in chainmail.
- [ ] Craftare armature del cavallo in pelle, ferro, oro e diamante.
- [ ] Verificare che gli oggetti ottenuti siano utilizzabili normalmente.
- [ ] Verificare che una ricetta disattivata in config non sia più disponibile.
- [ ] Modificare config.yml e usare /vanillafixes reload.
- [ ] Verificare che il reload non duplichi né lasci ricette obsolete.

## Campfire Rest

- [ ] Accendere un campfire.
- [ ] Restare entro 5 blocchi e verificare la rigenerazione lenta.
- [ ] Allontanarsi e verificare che l'effetto scada.
- [ ] Spegnere il campfire e verificare che non venga applicato l'effetto.
- [ ] Ripetere il test con un soul campfire.
- [ ] Verificare che un effetto di rigenerazione più forte non venga sostituito.
- [ ] Verificare il comportamento da PlayStation Bedrock tramite Geyser.

## Goat Horn di gruppo

- [ ] Usare un Goat Horn da Java.
- [ ] Verificare che il suono arrivi al giocatore che lo usa.
- [ ] Verificare che un giocatore entro il raggio configurato senta il suono.
- [ ] Verificare che un giocatore oltre il raggio non senta il suono.
- [ ] Verificare il cooldown del corno.
- [ ] Ripetere il test da PlayStation Bedrock tramite Geyser.
- [ ] Verificare che /vanillafixes reload applichi un nuovo raggio e cooldown.

## Doppie porte e cancelli sincronizzati

- [ ] Posizionare due porte dello stesso materiale una accanto all'altra.
- [ ] Aprire una porta e verificare che si apra anche l'altra.
- [ ] Chiudere una porta e verificare che si chiuda anche l'altra.
- [ ] Ripetere il test con fence gate dello stesso materiale.
- [ ] Verificare che porte o cancelli di materiale diverso non vengano sincronizzati.
- [ ] Verificare che le porte funzionino cliccando sulla parte superiore e inferiore.
- [ ] Ripetere il test da PlayStation Bedrock tramite Geyser.
- [ ] Verificare che /vanillafixes reload applichi il nuovo delay.

## Bundle intelligente

- [ ] Inserire un primo tipo di oggetto in un bundle vuoto.
- [ ] Inserire un secondo, terzo e quarto tipo compatibile.
- [ ] Verificare che tutti i tipi già presenti vengano accettati.
- [ ] Provare ad aggiungere normalmente un tipo non ancora presente.
- [ ] Verificare che il nuovo tipo venga rifiutato senza perdita di oggetti.
- [ ] Aggiungere volontariamente il nuovo tipo con Shift + click oppure mentre si è accovacciati.
- [ ] Verificare che il quinto tipo venga aggiunto alla whitelist del bundle.
- [ ] Inserire nuovamente il quinto tipo senza Shift e verificare che venga accettato.
- [ ] Verificare il messaggio configurabile.
- [ ] Estrarre oggetti e verificare che la whitelist continui a funzionare.
- [ ] Ripetere tutti i casi principali da PlayStation Bedrock tramite Geyser.
- [ ] Verificare che /vanillafixes reload applichi il messaggio aggiornato.

## Fletching Table potenziato

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Interagire con un fletching table e verificare che si apra la GUI con griglia 3x3 e slot risultato in stile crafting vanilla.
- [ ] Inserire flint, stick e feather nella colonna centrale e creare frecce normali.
- [ ] Chiudere la GUI con materiali inseriti e verificare che gli ingredienti tornino correttamente.
- [ ] Creare frecce incendiarie con 8 frecce e 1 fire charge.
- [ ] Verificare che una freccia incendiaria appicchi il fuoco al bersaglio.
- [ ] Creare frecce congelanti con 8 frecce e 1 packed ice.
- [ ] Verificare che una freccia congelante applichi Slowness al bersaglio.
- [ ] Creare frecce traccianti con 8 frecce e 1 glow ink sac.
- [ ] Verificare che una freccia tracciante applichi Glowing al bersaglio.
- [ ] Usare Shift + click sul risultato e verificare la produzione rapida finché gli ingredienti bastano.
- [ ] Verificare che un risultato non compatibile con il cursore non duplichi né perda oggetti.
- [ ] Modificare ingredienti, quantità o durata in config.yml e usare /vanillafixes reload.
- [ ] Verificare che una freccia disattivata in config non sia più disponibile.
- [ ] Ripetere tutti i casi principali da PlayStation Bedrock tramite Geyser.

## Real Wagon — prototipo crossplay

Il prototipo è disattivato di default e non rappresenta ancora il carro completo. Prima del test bisogna:

- [ ] Impostare `real-wagon-prototype.enabled: true` in `config.yml`.
- [ ] Riavviare Paper dopo aver installato il JAR VanillaFixes.
- [ ] Installare il JAR `geyser-extension-0.19.1.jar` nella cartella `extensions` di Geyser.
- [ ] Verificare che l’estensione registri il pack Bedrock senza errori.
- [ ] Usare `/vanillafixes wagon-prototype spawn` da Java.
- [ ] Verificare il command block minecart di fallback e il nome del prototipo da Java.
- [ ] Verificare che il carro venga renderizzato dal pack Bedrock su PlayStation.
- [ ] Far salire il primo giocatore e verificare il sedile del guidatore.
- [ ] Far salire il secondo giocatore e verificare il sedile del passeggero.
- [ ] Verificare il movimento su una ferrovia vanilla.
- [ ] Scaricare e ricaricare il chunk.
- [ ] Riconnettersi con Java e PlayStation.
- [ ] Attraversare un portale e controllare che il prototipo resti presente.
- [ ] Se il pack o il mapping falliscono su PlayStation, fermare lo sviluppo del carro completo e registrare il problema nel README.

## Mob Nests & Territories — rimandato

Non testare questa funzione nella build attiva: il prototipo è stato escluso dal caricamento del plugin e verrà riscritto più avanti con tane visibili e composizioni miste.

## Lupo Alfa

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Impostare temporaneamente `alpha-wolf.natural-spawn-chance: 1.0` su un server di test e usare `/vanillafixes reload`.
- [ ] Far generare naturalmente un nuovo lupo e verificare che diventi Lupo Alfa.
- [ ] Verificare che un lupo ottenuto con uovo, comando o allevamento non diventi alpha automaticamente.
- [ ] Verificare scala circa 1,20 volte quella di un lupo normale.
- [ ] Verificare nome visibile, 20 punti vita massimi e danno aumentato.
- [ ] Far attaccare l’alpha a un bersaglio e verificare che i lupi selvatici vicini entro il raggio condividano il bersaglio.
- [ ] Verificare che lupi addomesticati o seduti non vengano trascinati nel branco.
- [ ] Riavviare il server o scaricare il chunk e verificare che l’alpha conservi ruolo e attributi.
- [ ] Ripetere i casi principali da PlayStation Bedrock tramite Geyser.
- [ ] Ripristinare la probabilità configurata e usare `/vanillafixes reload`.

## Pozioni Vanilla Plus

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Verificare che il plugin si avvii senza errori con vanilla-plus-potions.enabled attivo.
- [ ] Preparare una Awkward Potion e ottenere Fretta I con Amethyst Shard.
- [ ] Verificare Fretta I bevibile: Haste I per 3:00.
- [ ] Usare Glowstone Dust e verificare Fretta II: Haste II per 1:30.
- [ ] Usare Redstone Dust e verificare le durate prolungate: 8:00 al livello I e 4:00 al livello II.
- [ ] Trasformare una pozione in splash con Gunpowder e verificarne la durata al 75%.
- [ ] Trasformare una splash in lingering con Dragon's Breath e verificarne la durata al 25%.
- [ ] Verificare che una splash potion si rompa all'impatto e applichi subito l'effetto alle entità vicine.
- [ ] Verificare che una lingering potion crei una nuvola persistente e riapplichi l'effetto alle entità che entrano nell'area.
- [ ] Verificare le durate splash al 75% e lingering al 25% rispetto alla forma bevibile.
- [ ] Preparare Isolamento I con Obsidian e verificare il raggio di 8 blocchi.
- [ ] Verificare Isolamento II: raggio di 16 blocchi e rimozione dei bersagli ostili già agganciati.
- [ ] Preparare Silenzio I con Echo Shard e verificare che le vibrazioni originate dal giocatore siano bloccate entro 8 blocchi.
- [ ] Verificare Silenzio II entro 16 blocchi.
- [ ] Preparare Fortuna migliorata I e II con Emerald e Glowstone Dust.
- [ ] Verificare Luck I e Luck II in situazioni che usano la fortuna.
- [ ] Provare tutte le varianti bevibili, splash e lingering.
- [ ] Verificare che gli oggetti restino utilizzabili senza mod o resource pack.
- [ ] Ripetere tutti i casi principali da PlayStation Bedrock tramite Geyser.
- [ ] Modificare durate, ingredienti o raggi in config.yml e usare /vanillafixes reload.
- [ ] Verificare che il reload sostituisca le ricette senza duplicarle o lasciarne di obsolete.

## Scortecciatura tramite crafting — pronta al test

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

La funzione usa la GUI crafting vanilla del server: non apre finestre custom e non richiede mod o resource pack client.

- [ ] Inserire un tronco/legno non scortecciato e un’ascia nella griglia crafting.
- [ ] Verificare che compaia il corrispondente tronco/legno scortecciato.
- [ ] Provare Oak, Spruce, Birch, Jungle, Acacia, Dark Oak, Mangrove, Cherry e Pale Oak.
- [ ] Provare Crimson Stem/Hyphae e Warped Stem/Hyphae.
- [ ] Provare ascia di legno, pietra, ferro, oro, diamante e netherite.
- [ ] Fare click sinistro normale sul risultato e verificare una sola scortecciatura.
- [ ] Verificare che venga consumato un solo tronco/legno e che l’ascia perda durabilità secondo la logica vanilla.
- [ ] Ripetere con un’ascia già danneggiata.
- [ ] Ripetere con asce incantate e verificare che gli incantesimi restino sull’ascia.
- [ ] Verificare Unbreaking usando più scortecciature e controllando la durabilità effettiva, senza assumere una perdita obbligatoria a ogni operazione.
- [ ] Tenere premuto Shift e fare click sinistro sul risultato.
- [ ] Verificare che il batch continui finché ci sono legna, spazio nell’inventario e durabilità disponibile.
- [ ] Riempire l’inventario e verificare che il batch si fermi senza perdere la legna nella griglia.
- [ ] Usare un’ascia quasi rotta, avviare il batch e verificare che l’ultima legna valida venga lavorata, l’ascia sparisca quando si rompe e la legna rimanente resti nella griglia.
- [ ] Inserire una nuova ascia e verificare che il crafting riprenda senza dover ricreare la ricetta.
- [ ] Provare la ricetta in una griglia 2×2 e in una crafting table 3×3.
- [ ] Inserire oggetti estranei o due asce e verificare che il risultato non venga prodotto.
- [ ] Verificare che non venga aperta una GUI custom e che non serva un resource pack.
- [ ] Ripetere i casi principali con un giocatore Bedrock su PlayStation tramite Geyser.
- [ ] Verificare da PlayStation la visualizzazione del risultato, il click sinistro normale e Shift + click sinistro.
- [ ] Disattivare `crafting-strip-wood.enabled`, usare `/vanillafixes reload` e verificare che le ricette spariscano.
- [ ] Riattivare la funzione, usare `/vanillafixes reload` e verificare che le ricette tornino senza duplicati.

## Termiche naturali per Elytra — pronta al test

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Installare l’artifact della build 0.40.0 e verificare che il plugin si avvii senza errori.
- [ ] Indossare un’Elytra e planare vicino a un campfire acceso.
- [ ] Verificare che il campfire spento non generi alcuna spinta.
- [ ] Verificare la corrente vicino a un soul campfire acceso.
- [ ] Verificare la corrente vicino a lava e magma block.
- [ ] Allontanarsi dalla sorgente e verificare che la spinta diminuisca fino a sparire.
- [ ] Verificare che l’effetto funzioni solo mentre il giocatore plana.
- [ ] Verificare che non si attivi senza Elytra, a piedi o in volo creativo.
- [ ] Controllare particelle e suoni vanilla vicino alla sorgente.
- [ ] Verificare che il giocatore non venga teletrasportato e che fireworks/Elytra restino utilizzabili.
- [ ] Ripetere i casi principali con un giocatore Bedrock su PlayStation tramite Geyser.
- [ ] Modificare i valori in `elytra-thermals`, usare `/vanillafixes reload` e verificare il nuovo comportamento.
- [ ] Disattivare `elytra-thermals.enabled`, ricaricare e verificare che il modulo si fermi.

## Catene arrampicabili+ — pronta al test

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Installare l’artifact della build 0.32.0 e verificare che il plugin si avvii senza errori.
- [ ] Costruire una colonna verticale di due `IRON_CHAIN` ancorata sopra a un blocco solido.
- [ ] Costruire una colonna verticale di due `HANGING_ROOTS` sotto a un blocco solido e verificare che funzioni come corda.
- [ ] Collegare segmenti `IRON_CHAIN` e `HANGING_ROOTS` nella stessa colonna e verificare la salita continua.
- [ ] Avvicinarsi alla colonna e tenere premuto avanti: verificare la salita.
- [ ] Tenere premuto salto: verificare la salita.
- [ ] Usare sneak: verificare la discesa.
- [ ] Rilasciare gli input verticali e verificare che il giocatore resti fermo sulla catena.
- [ ] Provare una singola catena isolata e verificare che non sia scalabile.
- [ ] Provare una colonna non ancorata sopra e verificare che resti decorativa quando `require-top-anchor: true`.
- [ ] Provare catene orizzontali e verificare che non attivino la scalata.
- [ ] Provare un singolo `HANGING_ROOTS` isolato e verificare che non sia scalabile.
- [ ] Verificare che la colonna non venga modificata o consumata.
- [ ] Ripetere i casi principali con un giocatore Bedrock su PlayStation tramite Geyser.
- [ ] Modificare velocità, lunghezza minima, ancoraggio e `rope-materials` in `climbable-chains`, poi usare `/vanillafixes reload`.
- [ ] Disattivare `climbable-chains.enabled`, ricaricare e verificare che catene e corde tornino decorative.

## Mount Sync
## Portal Convoy

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Legare uno o più animali al giocatore.
- [ ] Mettere un giocatore in una barca o chest boat con passeggeri.
- [ ] Attraversare un portale Nether con veicolo, passeggeri e mob legati.
- [ ] Verificare che il veicolo e i passeggeri già trasferiti non vengano duplicati.
- [ ] Verificare che i mob legati rimasti nel mondo di origine vengano trasferiti.
- [ ] Ripetere il test con una cavalcatura e un secondo giocatore tramite Dual Mount.
- [ ] Verificare che i legami dei guinzagli restino attivi dopo il passaggio.
- [ ] Ripetere il test con un portale End.
- [ ] Provare più entità legate nello stesso convoglio.
- [ ] Verificare il comportamento quando un plugin o un evento annulla il passaggio.
- [ ] Modificare portal-convoy.enabled o max-companions e usare /vanillafixes reload.
- [ ] Ripetere tutti i casi principali da PlayStation Bedrock tramite Geyser.

## Dual Mount

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Far salire il primo giocatore su una cavalcatura compatibile.
- [ ] Far avvicinare un secondo giocatore e interagire normalmente a mano vuota.
- [ ] Verificare che il secondo giocatore venga aggiunto senza espellere il primo.
- [ ] Verificare che il primo giocatore continui a controllare la cavalcatura.
- [ ] Verificare il movimento con entrambi i giocatori a bordo.
- [ ] Smontare volontariamente il secondo giocatore.
- [ ] Verificare che il primo giocatore resti a bordo.
- [ ] Scaricare e ricaricare il chunk con due giocatori presenti.
- [ ] Riavviare il server con due giocatori sulla cavalcatura e verificare Mount Sync.
- [ ] Modificare require-sneak, max-passengers o max-distance.
- [ ] Usare /vanillafixes reload e verificare l’applicazione della configurazione.
- [ ] Ripetere tutti i casi principali da PlayStation Bedrock tramite Geyser.

## Leash Chain Physics

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Legare tre o più animali allo stesso giocatore.
- [ ] Muoversi con il giocatore e verificare che gli animali seguano come carovana.
- [ ] Verificare che gli animali mantengano una distanza ordinata senza teletrasporti.
- [ ] Legare più entità a un recinto e verificare il comportamento della carovana.
- [ ] Ripetere il test con una barca o chest boat collegata a un mob tramite Universal Better Towing.
- [ ] Verificare che i passeggeri delle barche restino a bordo.
- [ ] Provare collegamenti diretti tra entità e verificare che il follower segua il detentore.
- [ ] Modificare desired-distance, pull-strength e max-pull-speed.
- [ ] Usare /vanillafixes reload e verificare l’applicazione dei parametri.
- [ ] Staccare manualmente un’entità e verificare che non venga più trascinata.
- [ ] Scaricare e ricaricare il chunk con la carovana presente.
- [ ] Ripetere tutti i casi principali da PlayStation Bedrock tramite Geyser.

## Minecart Coupling

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Posizionare due carrelli sulla stessa ferrovia.
- [ ] Tenere una chain di ferro e cliccare il primo carrello.
- [ ] Cliccare il secondo carrello e verificare il messaggio di collegamento.
- [ ] Verificare che una chain di ferro venga consumata.
- [ ] Spingere il primo carrello e verificare che il secondo venga trainato.
- [ ] Collegare un terzo carrello formando una catena.
- [ ] Verificare che tutto il convoglio mantenga le distanze senza teletrasporti improvvisi.
- [ ] Scaricare e ricaricare il chunk con il convoglio presente.
- [ ] Verificare che i collegamenti restino attivi.
- [ ] Riavviare il server con il convoglio presente e verificare il ripristino.
- [ ] Fare Shift + click con una chain di ferro su un carrello collegato.
- [ ] Verificare che i collegamenti vengano rimossi e le chain di ferro restituite.
- [ ] Distruggere un carrello e verificare che il collegamento venga pulito.
- [ ] Modificare minecart-coupling.enabled o i parametri fisici e usare /vanillafixes reload.
- [ ] Ripetere tutti i casi principali da PlayStation Bedrock tramite Geyser.


Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Far salire un player su una cavalcatura e verificare che resti passeggero.
- [ ] Far salire un mob o un secondo passeggero su un veicolo compatibile.
- [ ] Verificare che più livelli di passeggeri restino collegati.
- [ ] Smontare volontariamente e verificare che il rapporto venga rimosso.
- [ ] Far salire nuovamente il passeggero e scaricare il chunk.
- [ ] Ricaricare il chunk e verificare il ripristino del passeggero.
- [ ] Riavviare il server con cavalcatura/veicolo e passeggeri presenti.
- [ ] Verificare che il rapporto venga ripristinato dopo il riavvio.
- [ ] Uccidere la cavalcatura o il passeggero e verificare la pulizia del record.
- [ ] Verificare il file mounts.yml nella cartella del plugin.
- [ ] Modificare mount-sync.enabled e usare /vanillafixes reload.
- [ ] Ripetere tutti i casi principali da PlayStation Bedrock tramite Geyser.

## Universal Better Towing

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Addomesticare o predisporre un mob cavalcabile controllato dal giocatore.
- [ ] Salire sul mob e applicare un guinzaglio a una barca vuota.
- [ ] Verificare che il guinzaglio venga trasferito al mob e che la barca venga trainata.
- [ ] Ripetere il test con una chest boat.
- [ ] Inserire uno o più passeggeri nella barca e verificare che restino a bordo durante il traino.
- [ ] Verificare il comportamento con più barche collegate allo stesso mob.
- [ ] Verificare che una barca collegata senza essere in sella al mob resti invariata.
- [ ] Verificare che il traino non avvenga quando il giocatore è a piedi.
- [ ] Attraversare terreni diversi e verificare che la barca non perda i passeggeri.
- [ ] Scaricare e ricaricare il chunk con mob e barca collegati.
- [ ] Riavviare il server con il traino attivo e verificare il ripristino del legame.
- [ ] Staccare manualmente il guinzaglio e verificare che non resti un collegamento fantasma.
- [ ] Ripetere tutti i casi principali da PlayStation Bedrock tramite Geyser.
- [ ] Modificare universal-better-towing.enabled e usare /vanillafixes reload.

## Leash Persistence

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Legare un animale a un giocatore o a un recinto.
- [ ] Uscire dal server e rientrare.
- [ ] Verificare che il legame venga ripristinato senza perdere il guinzaglio.
- [ ] Riavviare il server con l’animale legato.
- [ ] Verificare che il legame venga ripristinato dopo il riavvio.
- [ ] Scaricare il chunk allontanandosi e ricaricarlo tornando indietro.
- [ ] Verificare che il legame resti presente dopo il caricamento del chunk.
- [ ] Ripetere il test con più animali legati allo stesso giocatore.
- [ ] Ripetere il test con un guinzaglio collegato a un recinto.
- [ ] Staccare manualmente un animale e verificare che la persistenza venga rimossa.
- [ ] Verificare che Leash Recovery restituisca un solo guinzaglio dopo lo sgancio manuale.
- [ ] Uccidere un animale legato e verificare che il record venga rimosso senza errori.
- [ ] Modificare leash-persistence.enabled e usare /vanillafixes reload.
- [ ] Ripetere i casi principali da PlayStation Bedrock tramite Geyser.

## Leash Recovery

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Legare un animale a un recinto e staccarlo manualmente.
- [ ] Verificare che venga restituito esattamente un guinzaglio nell'inventario.
- [ ] Ripetere il test su un animale addomesticato.
- [ ] Ripetere il test su una carovana con più animali legati, uno alla volta.
- [ ] Riempire l'inventario e verificare che il guinzaglio cada ai piedi del giocatore senza sparire.
- [ ] Provocare uno sgancio automatico per distanza e verificare che il guinzaglio cada a terra.
- [ ] Verificare lo sgancio dopo logout del detentore e controllare che il guinzaglio non vada perso.
- [ ] Verificare che un evento annullato da un altro plugin non generi un guinzaglio extra.
- [ ] Modificare leash-recovery.enabled e usare /vanillafixes reload.
- [ ] Ripetere tutti i casi principali da PlayStation Bedrock tramite Geyser.


## Specifiche di test future — Dolphin, Bee e Bat

Scortecciatura tramite crafting, Termiche naturali per Elytra, Catene arrampicabili, Allay Logistics Network, Allay Logistics Interdimensionale Overworld/Nether, Dolphin Navigator, Bee Pollination, Bat Echolocation, Polar Bear Families, Stray Hunter Behavior, Phantom Roosts e Hoglin Herds sono pronti per il test pratico. La build 0.32.0 è riuscita nella run 314; resta da eseguire il test aggregato su Java e Bedrock/PlayStation tramite Geyser.

### Dolphin Navigator

- [ ] Usare `/vanillafixes dolphin-destination set porto` in una zona d’acqua e verificare `/vanillafixes dolphin-destination list`.
- [ ] Provare con un gruppo di almeno due giocatori Java.
- [ ] Interagire con il delfino usando merluzzo o salmone crudo e verificare che il pesce venga consumato.
- [ ] Verificare che il delfino scelga un solo giocatore come leader.
- [ ] Verificare che giri attorno al leader prima di partire.
- [ ] Verificare che conduca tutto il convoglio verso la zona-obiettivo configurata più vicina.
- [ ] Verificare che una destinazione in un altro mondo non venga scelta.
- [ ] Verificare `/vanillafixes dolphin-destination remove porto` e il messaggio quando non esistono destinazioni.
- [ ] Ripetere con giocatori Java e Bedrock/PlayStation nello stesso gruppo.

### Bee Pollination

- [ ] Creare un campo con coltivazioni e sapling vicino a fiori/alveari.
- [ ] Installare la build con bee-pollination.enabled attivo e verificare che il plugin si avvii senza errori.
- [ ] Verificare che un’ape torni con polline dopo aver visitato un fiore.
- [ ] Verificare che una visita con polline acceleri la crescita dei raccolti.
- [ ] Verificare che una visita con polline acceleri anche la crescita dei sapling.
- [ ] Verificare cooldown, limite del bonus e assenza di crescita istantanea.
- [ ] Verificare che non vengano creati oggetti né bonemeal.
- [ ] Ripetere il caso con un giocatore Bedrock/PlayStation presente.

### Bat Echolocation

- [ ] Installare la build 0.22.0 con bat-echolocation.enabled attivo e verificare che il plugin si avvii senza errori.
- [ ] Verificare il segnale blu per grotta o grande cavità.
- [ ] Verificare il segnale verde per uscita naturale o superficie raggiungibile.
- [ ] Verificare il segnale viola per struttura o punto d’interesse sotterraneo.
- [ ] Controllare che i segnali DUST colorati siano visibili anche su PlayStation tramite Geyser.
- [ ] Verificare che suono e actionbar corrispondano al colore del segnale.
- [ ] Verificare che nessun segnale mostri minerali attraverso i muri.



### Polar Bear Families

- [ ] Preparare un orso polare adulto e un cucciolo in un ambiente di test.
- [ ] Verificare che il cucciolo non possa essere addomesticato o cavalcato.
- [ ] Dare tre pesci crudi configurati all'orso adulto e verificare il progresso dell'addomesticamento.
- [ ] Verificare che l'orso addomesticato conservi proprietario e nome dopo chunk unload e riavvio.
- [ ] Salire con la mano vuota senza usare una sella.
- [ ] Guidare l'orso con WASD e salto da Java Edition.
- [ ] Verificare che la velocità a terra resti quella normale configurata.
- [ ] Entrare in acqua con il grizzly/orso polare e verificare il bonus predefinito del 20%.
- [ ] Modificare `polar-bear.water-riding-speed-multiplier`, usare `/vanillafixes reload` e verificare il nuovo valore.
- [ ] Verificare movimento, rotazione e salto da Bedrock/PlayStation tramite Geyser.
- [ ] Verificare che un giocatore non proprietario non possa montare l'orso.
- [ ] Con il proprietario già a bordo, far salire un secondo giocatore a mano vuota tramite Dual Mount.
- [ ] Verificare che il secondo giocatore resti passeggero e che il proprietario resti l'unico controllore.
- [ ] Verificare che il proprietario possa scendere con il comando di discesa vanilla.
- [ ] Posizionare un cucciolo vicino ad adulti selvatici e verificare che gli adulti restino nella famiglia.
- [ ] Attaccare un cucciolo e verificare la reazione difensiva degli adulti vicini.
- [ ] Verificare che gli orsi selvatici possano inseguire salmoni entro il raggio configurato.
- [ ] Verificare che un orso addomesticato non attacchi giocatori come un orso selvatico.
- [ ] Verificare che il sistema non richieda mod o resource pack e ripetere i casi principali su PlayStation.

### Stray Hunter Behavior

- [ ] Preparare un gruppo di Stray in un bioma freddo e verificare che il plugin si avvii senza errori.
- [ ] Verificare che uno Stray scelga un giocatore entro il raggio configurato.
- [ ] Verificare che gli Stray vicini condividano lo stesso bersaglio e attacchino come branco.
- [ ] Verificare che un colpo ricevuto da uno Stray attivi la reazione dei compagni vicini.
- [ ] Verificare il bonus di movimento nei biomi freddi.
- [ ] Verificare che fuori dai biomi freddi il bonus venga rimosso.
- [ ] Verificare che le frecce di lentezza vanilla continuino a funzionare senza duplicazioni del plugin.
- [ ] Verificare il comportamento con require-cold-ground: true su neve, ghiaccio e powder snow.
- [ ] Modificare raggio, moltiplicatore e biomi in config.yml e usare /vanillafixes reload.
- [ ] Ripetere i casi principali con un giocatore Bedrock/PlayStation tramite Geyser.

### Phantom Roosts

- [ ] Posizionarsi su una torre o rovina con spazio libero sopra e usare /vanillafixes phantom-roost set rovina.
- [ ] Verificare che venga piazzato un falò delle anime visibile come marker.
- [ ] Verificare /vanillafixes phantom-roost list e la persistenza in phantom-roosts.yml.
- [ ] Far comparire phantom vicino al roost e verificare che restino associati all'area.
- [ ] Verificare che un phantom senza bersaglio venga richiamato verso il roost.
- [ ] Rompere il falò delle anime e verificare il messaggio di neutralizzazione.
- [ ] Verificare che la generazione naturale dei phantom sia soppressa nell'area per la durata configurata.
- [ ] Verificare che il roost neutralizzato non riattivi il comportamento dopo reload o riavvio.
- [ ] Ripetere i casi principali con un giocatore Bedrock/PlayStation tramite Geyser.

### Hoglin Herds

- [ ] Preparare almeno tre Hoglin in una Crimson Forest e verificare che il plugin si avvii senza errori.
- [ ] Verificare che il branco scelga un solo capobranco persistente.
- [ ] Verificare che i bersagli vengano condivisi tra i membri vicini.
- [ ] Attaccare un Hoglin e verificare la reazione coordinata del branco.
- [ ] Avvicinare warped fungus, un portale Nether o un respawn anchor.
- [ ] Verificare che l'intero branco fugga nella stessa direzione.
- [ ] Verificare che la fuga vanilla individuale resti attiva senza duplicazioni evidenti.
- [ ] Verificare che il branco mantenga la formazione quando non sta combattendo.
- [ ] Modificare raggi e velocità in config.yml e usare /vanillafixes reload.
- [ ] Ripetere i casi principali con un giocatore Bedrock/PlayStation tramite Geyser.

## Allay Logistics Network e tratta interdimensionale

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

La parte base dell’Allay resta vanilla. Il plugin aggiunge il trasporto esplicito dell’intero contenuto tra stazioni; non servono cartelli, mod client, resource pack o comandi per i giocatori.

- [ ] Posizionare un Note Block con una Chest, Trapped Chest, Copper Chest o Barrel direttamente sotto.
- [ ] Creare una chest doppia e verificare che una sola stazione legga l’inventario completo.
- [ ] Provare Copper Chest normale, exposed, weathered, oxidized e varianti waxed come sorgente e destinazione.
- [ ] Con mano vuota fare Shift + click destro sul Note Block e verificare il messaggio di registrazione/selezione.
- [ ] Registrare una seconda stazione e fare Shift + click destro su di essa per collegarla alla sorgente.
- [ ] Verificare che un Note Block senza contenitore resti vanilla e non venga registrato.
- [ ] Mettere nella sorgente materiali diversi, con stack di dimensioni diverse.
- [ ] Assegnare due o più Allay alla stessa tratta A → B.
- [ ] Verificare che ogni Allay prenda stack diversi senza duplicazioni.
- [ ] Verificare che tutti gli Allay consegnino a B e tornino vuoti ad A.
- [ ] Lasciare la sorgente vuota e verificare che gli Allay restino entro 5 blocchi da A.
- [ ] Aggiungere nuovi oggetti ad A e verificare che gli Allay ripartano automaticamente.
- [ ] Spostare manualmente un Allay inattivo oltre 5 blocchi e verificare che rientri verso A.
- [ ] Verificare che un Allay assegnato non segua il giocatore quando è inattivo.
- [ ] Riempire la destinazione e verificare che i corrieri si fermino senza perdere o duplicare il carico.
- [ ] Rompere Note Block o contenitore e verificare che la stazione/rotta venga rimossa senza errori.
- [ ] Scaricare il chunk di sorgente o destinazione e verificare la pausa sicura; ricaricarlo e verificare la ripresa.
- [ ] Riavviare il server e verificare che stazioni e collegamenti restino presenti in allay-logistics.yml.

### Overworld ↔ Nether

- [ ] Posizionare una stazione A vicino a un portale Nether nell’Overworld.
- [ ] Posizionare una stazione B vicino al portale corrispondente nel Nether.
- [ ] Collegare A a B con Shift + click e verificare il messaggio di tratta tramite portali vanilla.
- [ ] Verificare che il collegamento venga rifiutato se una delle due stazioni non ha un portale entro il raggio configurato.
- [ ] Mettere oggetti diversi nella chest A e verificare che l’Allay raggiunga il portale.
- [ ] Verificare che il carico resti nell’inventario dell’Allay durante il passaggio di dimensione.
- [ ] Verificare la consegna nella chest B del Nether.
- [ ] Verificare il ritorno vuoto dell’Allay al portale e poi alla stazione A.
- [ ] Lasciare il portale o la destinazione non disponibili e verificare la pausa senza perdita del carico.
- [ ] Ripetere il test con due o più Allay sulla stessa tratta Overworld → Nether.
- [ ] Verificare che la tratta non tenti di trasferire oggetti da B verso A.
- [ ] Ripetere tutti i casi principali con un giocatore Bedrock su PlayStation tramite Geyser.
- [ ] Verificare che inventari, portali, messaggi e interazioni restino utilizzabili da Java e PlayStation.

## Wolf Armor Enchanting

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Installare l'artifact della build 0.34.0 e verificare che il plugin si avvii senza errori.
- [ ] Ottenere una Wolf Armor vanilla e inserirla nella normale enchanting table.
- [ ] Verificare che la GUI sia quella vanilla e che compaiano tre offerte quando ci sono candidati validi.
- [ ] Ripetere con zero, pochi e quindici bookshelf per verificare che le offerte restino coerenti con il livello della tavola.
- [ ] Verificare le offerte vanilla per Protection, Fire Protection, Blast Protection, Thorns, Unbreaking e Mending.
- [ ] Verificare che Binding Curse e Vanishing Curse possano comparire solo quando `allow-curses: true`.
- [ ] Verificare che con `allow-curses: false` le due maledizioni non vengano offerte né trasferite.
- [ ] Verificare che Projectile Protection, Feather Falling, Respiration, Aqua Affinity, Depth Strider, Frost Walker, Swift Sneak e Soul Speed non vengano proposti.
- [ ] Incantare la Wolf Armor dalla tavola e verificare che l’incantesimo venga realmente applicato all’oggetto.
- [ ] Inserire Wolf Armor + libro incantato nella normale incudine e verificare il trasferimento dell’incantesimo.
- [ ] Provare più incantesimi nello stesso libro e verificare che vengano trasferiti quelli compatibili e rifiutati quelli senza senso o in conflitto.
- [ ] Verificare i conflitti Protection/Fire Protection/Blast Protection come nella vanilla.
- [ ] Verificare l’aumento di livello combinando un livello uguale nell’incudine, senza superare il livello massimo vanilla.
- [ ] Verificare Unbreaking e Thorns sul lupo in combattimento.
- [ ] Verificare Fire Protection e Blast Protection senza aspettarsi una seconda riduzione del danno già assorbito dalla Wolf Armor, ma controllando i loro effetti secondari vanilla.
- [ ] Verificare Mending secondo il comportamento vanilla: l’armatura non deve ripararsi automaticamente mentre è indossata dal lupo; provare il recupero quando l’oggetto è tenuto dal giocatore.
- [ ] Verificare Binding Curse e Vanishing Curse con i loro comportamenti vanilla, senza effetti custom.
- [ ] Modificare `wolf-armor-enchanting.enabled`, `enchanting-table`, `anvil` e `supported-enchantments`, poi usare `/vanillafixes reload`.
- [ ] Ripetere tutti i casi principali con un giocatore Bedrock su PlayStation tramite Geyser, controllando GUI, offerte, incudine e oggetto risultante.

## Experience Bottle Plus

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Installare l'artifact della build 0.35.0 e verificare che il plugin si avvii senza errori.
- [ ] Ottenere una Bottle o’ Enchanting vanilla e lanciarla su un blocco vicino.
- [ ] Verificare che l’oggetto, la traiettoria, le particelle blu e le sfere XP restino vanilla.
- [ ] Raccogliere l’esperienza e verificare che ogni bottiglia rilasci un valore casuale compreso tra 16 e 32 XP.
- [ ] Lanciare molte bottiglie e verificare che il valore non scenda sotto 16 né superi 32.
- [ ] Verificare che il trade del chierico resti invariato e che il plugin non cambi prezzo o quantità venduta.
- [ ] Verificare il passaggio di livello usando una sequenza di bottiglie, compresi i livelli 30, 50 e 100.
- [ ] Modificare `experience-bottle.minimum-experience` e `maximum-experience`, poi usare `/vanillafixes reload`.
- [ ] Disattivare `experience-bottle.enabled`, ricaricare e verificare che torni la resa vanilla.
- [ ] Ripetere i casi principali con un giocatore Bedrock su PlayStation tramite Geyser, controllando lancio, particelle, sfere XP, livello e inventario.

## Grizzly Bears — sperimentale PlayStation-first

Questo modulo richiede sia il plugin Paper sia l’estensione Geyser compilata dall’artifact. Deve restare disattivato nel server principale finché i test Bedrock non sono completati.

- [ ] Installare l'artifact della build 0.36.0 e verificare che plugin ed estensione Geyser siano presenti senza errori.
- [ ] Lasciare `grizzly-bears.enabled: false` e verificare che il server continui ad avviarsi normalmente.
- [ ] In un server di test impostare `grizzly-bears.enabled: true`, riavviare e verificare che il modulo si abiliti.
- [ ] Restare in Taiga abbastanza a lungo e verificare che il grizzly possa comparire senza comandi.
- [ ] Concedere `vanillafixes.testing` solo all'admin tester e usare `/vanillafixes grizzly-test spawn family` per il collaudo rapido di adulto + cucciolo; verificare che un giocatore normale riceva un rifiuto.
- [ ] Ripetere il comando con `adult` e `cub`, verificando che sia chiaramente uno strumento di test e non una meccanica disponibile ai giocatori.
- [ ] Verificare che un gruppo naturale possa comprendere un adulto e uno o più cuccioli.
- [ ] Verificare che gli animali siano internamente `POLAR_BEAR`, con hitbox, famiglia, cuccioli, danni e interazioni coerenti con il modulo Polar Bear Families.
- [ ] Avvicinarsi a un grizzly selvatico e verificare che mantenga l’aggressività dell’orso polare, soprattutto quando è vicino a un cucciolo.
- [ ] Verificare che il primo e il secondo pesce non rendano subito il grizzly innocuo: il giocatore deve poter essere attaccato fino al completamento dell’addomesticamento.
- [ ] Dopo il terzo merluzzo/salmone, verificare che il grizzly non attacchi il proprietario e mantenga la difesa della famiglia secondo il comportamento approvato.
- [ ] Dopo l'implementazione del breeding, dare un merluzzo crudo o salmone crudo a ciascuno di due grizzly adulti addomesticati dello stesso proprietario e verificare l'ingresso in love mode.
- [ ] Verificare che il cucciolo erediti automaticamente proprietario, tag grizzly e compatibilità Bedrock, senza richiedere tre pesci per un nuovo addomesticamento.
- [ ] Verificare che il nome server-side sia `Grizzly` per l’adulto e `Cucciolo di grizzly` per il cucciolo.
- [ ] Abilitare `natural-spawn: true` e controllare che lo spawn avvenga solo in TAIGA, OLD_GROWTH_PINE_TAIGA, OLD_GROWTH_SPRUCE_TAIGA e SNOWY_TAIGA.
- [ ] Verificare che lo spawn naturale resti raro e non riempia il server di entità.
- [ ] Collegarsi da Java senza resource pack e registrare il comportamento previsto: l’orso resta visivamente quello vanilla, non un’entità rotta.
- [ ] Collegarsi da PlayStation tramite Geyser con l’estensione installata e verificare texture marrone, modello, animazioni, adulto e cucciolo.
- [ ] Verificare movimento, attacco, famiglia, cavalcatura senza sella, bonus acqua del 20% e doppia mount da PlayStation, senza desync o crash.
- [ ] Riavviare server e Geyser con un grizzly presente e verificare che il registro `plugins/VanillaFixes/grizzly-entities.txt` venga riletto.
- [ ] Togliere temporaneamente l’estensione Geyser, lasciare il plugin Paper attivo e verificare il fallback sicuro all’orso polare vanilla.
- [ ] Modificare i biomi, `spawn-cubs`, nomi e `natural-spawn`, poi usare `/vanillafixes reload`; il comando `grizzly-test` deve restare riservato agli admin e nessun giocatore normale deve poter generare un grizzly.
- [ ] Ripetere il test con due giocatori Java e due Bedrock/PlayStation nello stesso gruppo.

## Bear Fishing Expedition

Questo modulo richiede l'artifact 0.37.0 del plugin Paper. Non usa resource pack né GUI custom; il test su PlayStation passa dalla normale connessione Geyser.

- [ ] Installare l'artifact 0.37.0 e verificare che il plugin si avvii senza errori.
- [ ] Preparare un orso polare adulto addomesticato e, quando disponibile, un grizzly adulto addomesticato con un tratto d'acqua raggiungibile entro `water-radius`.
- [ ] Verificare che il giocatore debba restare entro `owner-max-distance` (12 blocchi) per impartire l'ordine.
- [ ] Fare un click destro normale con merluzzo o salmone e verificare che il click resti disponibile per addomesticamento/love mode: non deve partire la spedizione.
- [ ] Tenere premuto Shift e fare click destro con merluzzo crudo o salmone crudo sull'orso libero e verificare che venga consumato un solo pesce, salvo modalità Creativa.
- [ ] Verificare che senza acqua raggiungibile entro 24 blocchi orizzontali e 8 verticali il pesce non venga consumato e compaia il messaggio di avviso.
- [ ] Verificare che un percorso impossibile venga rifiutato prima del consumo del pesce.
- [ ] Verificare che l'orso raggiunga fisicamente la fonte d'acqua, senza teletrasporto, e che resti in zona per circa 25 secondi.
- [ ] Verificare che il server usi le loot table vanilla della pesca: tre estrazioni indipendenti, con risultati fish/junk/treasure coerenti con l'open water; nessun loot custom.
- [ ] Verificare che dopo la pesca l'orso torni fisicamente dal proprietario e lasci i tre risultati a terra vicino a lui, anche quando alcuni risultati coincidono.
- [ ] Bloccare il percorso verso l'acqua e verificare l'annullamento dopo 60 secondi con restituzione del pesce nell'inventario o a terra.
- [ ] Verificare il cooldown predefinito di 120 secondi e il messaggio con il tempo rimanente.
- [ ] Verificare che un orso con un passeggero o già in veicolo rifiuti la spedizione senza consumare il pesce.
- [ ] Modificare `water-radius`, `expedition-duration-seconds`, `cooldown-seconds` e `return-distance`, poi usare `/vanillafixes reload` e verificare i nuovi valori.
- [ ] Ripetere tutti i casi principali con un giocatore Bedrock su PlayStation tramite Geyser, controllando interazione Shift, messaggi, movimento dell'orso, drop e assenza di desync/crash.

## Parrot Sentinella — messaggi Creeper, build 0.38.2

- [ ] Installare l'artifact 0.38.2 e verificare che il plugin si avvii senza errori.
- [ ] Addomesticare un pappagallo, tenerlo sulla spalla e mettere un Creeper alle spalle del proprietario entro 12 blocchi.
- [ ] Verificare che l’allarme richieda linea libera e un Creeper in avvicinamento, ignitando o con il proprietario come bersaglio.
- [ ] Verificare che in chat compaia una delle cinque frasi approvate: “Creeper alle spalle!”, “SSSS… quello verde è troppo vicino!”, “Girati, esplosivo dietro di te!”, “BOOM? Io non resterei qui!” oppure “Attenzione: faccia verde sospetta in avvicinamento!”.
- [ ] Applicare una Name Tag al pappagallo e verificare che il messaggio usi il nome personalizzato.
- [ ] Verificare che il proprietario riceva sempre il messaggio.
- [ ] Mettere un altro giocatore entro 32 blocchi dal proprietario e verificare che lo riceva.
- [ ] Mettere un giocatore oltre il raggio e verificare che non lo riceva.
- [ ] Verificare che il messaggio non sia un broadcast globale e che il cooldown anti-spam funzioni.
- [ ] Modificare `critical-creeper-chat-enabled`, `critical-creeper-chat-radius`, `critical-creeper-chat-format` e la lista `critical-creeper-chat-messages`, poi usare `/vanillafixes reload`.
- [ ] Ripetere tutti i casi principali da PlayStation Bedrock tramite Geyser, controllando caratteri accentati, nome del pappagallo e destinatari.

## Happy Ghast Extra Seats — build 0.38.0

Testare da Java e da Bedrock tramite PlayStation/Geyser. Il modulo non richiede pack o oggetti custom.

- [ ] Installare l'artifact 0.38.0 e controllare che il plugin si avvii senza errori.
- [ ] Preparare un Happy Ghast harnessed con i quattro passeggeri vanilla.
- [ ] Far salire il quinto, sesto, settimo e ottavo giocatore con l'interazione normale.
- [ ] Verificare che il primo giocatore resti il pilota e che gli altri sette siano passeggeri.
- [ ] Verificare che le sedute aggiuntive seguano il ghast in volo senza cadute o teletrasporti visibili.
- [ ] Far scendere ogni passeggero con il dismount vanilla e verificare che la seduta invisibile venga rimossa.
- [ ] Provare disconnessione, rientro, chunk unload/reload e morte del ghast: nessuna seduta deve restare orfana.
- [ ] Impostare `max-passengers` a 5 e verificare che il sesto giocatore riceva solo un actionbar privato e non salga.
- [ ] Ripetere il ciclo completo con i giocatori Bedrock su PlayStation e registrare visibilità, posizione e dismount.

## Happy Ghast Aerial Boat Passenger — build 0.38.0

- [ ] Mettere un giocatore in una barca e due giocatori in una chest boat nei limiti vanilla.
- [ ] Collegare il veicolo a un Happy Ghast harnessed tramite guinzaglio e verificare che resti trainato.
- [ ] Verificare che il passeggero non venga espulso durante salita, discesa, rotazione e movimento del ghast.
- [ ] Controllare che la barca continui ad avere la capienza vanilla e che non vengano creati posti extra.
- [ ] Premere Shift per uscire volontariamente e verificare che il plugin non faccia rientrare il giocatore.
- [ ] Rimuovere il guinzaglio, distruggere il veicolo e scaricare il chunk: nessun passeggero deve essere duplicato o perso.
- [ ] Verificare la compatibilità con Universal Better Towing già attivo, senza doppio leash o movimento in conflitto.
- [ ] Ripetere il test con Java e PlayStation/Geyser, compresa una chest boat con due giocatori.

## Copper Golem Logistics+ — build 0.38.0

Il modulo estende soltanto i contenitori extra: la gestione vanilla delle chest normali resta a Minecraft.

- [ ] Installare la build 0.38.0 e verificare che un Copper Golem continui a smistare normalmente verso le chest vanilla.
- [ ] Dare al golem un oggetto e predisporre un barrel vuoto in un chunk caricato.
- [ ] Verificare che il barrel vuoto accetti il primo tipo e che un barrel con altro materiale venga ignorato.
- [ ] Ripetere con shulker box posizionata, chest boat ferma e chest minecart fermo.
- [ ] Verificare che chest boat e chest minecart in movimento, con passeggeri o collegati ad altro veicolo vengano ignorati.
- [ ] Riempire quasi completamente una destinazione e verificare che gli eventuali resti restino nella mano del golem senza perdita.
- [ ] Provare più contenitori nella stessa area e verificare la priorità al più vicino entro 64 blocchi orizzontali e 16 verticali.
- [ ] Portare temporaneamente il raggio a 96×24 in config e verificare che il limite massimo funzioni senza errori.
- [ ] Scaricare il chunk del contenitore durante il percorso e verificare l’annullamento sicuro.
- [ ] Modificare `horizontal-radius`, `vertical-radius`, `max-targets-per-scan` e i flag `containers.*`, poi usare `/vanillafixes reload`.
- [ ] Ripetere i casi principali con un giocatore Bedrock su PlayStation tramite Geyser.

## Aurora nei biomi freddi — build 0.38.1

- [ ] Entrare di notte in Snowy Plains, Ice Spikes, Snowy Taiga, Grove, Snowy Slopes, Frozen Peaks o Jagged Peaks.
- [ ] Attendere un evento e verificare fasce sottili verdi, blu e viola sopra il giocatore, senza nastri enormi o cielo coperto.
- [ ] Restare all’aperto durante l’evento e verificare Visione notturna I senza particelle o icone aggiuntive invasive.
- [ ] Restare coinvolti per circa 10 secondi e verificare la rigenerazione minima di mezzo cuore, senza superare la vita massima.
- [ ] Restare sotto l’Aurora per circa 15 secondi e verificare Velocità I temporanea.
- [ ] Restare sotto l’Aurora per circa 30 secondi e verificare che Fortuna I possa arrivare raramente, senza essere garantita a ogni evento.
- [ ] Entrare sotto un tetto o in una grotta e verificare che non si accumulino nuovi effetti.
- [ ] Verificare il suono ambientale leggero e che non compaia alcun messaggio globale in chat.
- [ ] Controllare che l’effetto sia visibile ai giocatori vicini e che non richieda resource pack.
- [ ] Verificare che di giorno, fuori dai biomi configurati e nel Nether/End non venga generata l’Aurora.
- [ ] Ricaricare la configurazione con `/vanillafixes reload` e provare colori, durata, probabilità e biomi modificati.
- [ ] Ripetere da PlayStation/Geyser verificando particelle, suono e assenza di crash o desync.
- [ ] Modificare `aurora-blessing.*`, usare `/vanillafixes reload` e verificare che gli effetti siano configurabili senza riavvio.

## Vele e vento — build 0.39.0, sperimentale

- [ ] Installare l'artifact 0.40.0 e verificare che il plugin si avvii senza errori.
- [ ] Tenere un banner e fare Shift + click destro su una barca vuota: verificare che il banner venga consumato e la vela venga montata.
- [ ] Ripetere con una chest boat e verificare che la funzione sia disponibile anche lì.
- [ ] Salire sulla barca a vela e verificare le particelle di vento visibili soltanto al passeggero.
- [ ] Mettere un altro giocatore vicino alla barca ma non a bordo e verificare che non veda le particelle del vento.
- [ ] Mettere un secondo giocatore nella chest boat a vela e verificare che entrambi i passeggeri vedano le particelle.
- [ ] Usare una barca normale accanto alla barca a vela e verificare che non riceva particelle, bonus di velocità o limitazioni.
- [ ] Verificare che il vento cambi lentamente direzione e che le folate mostrino chiaramente il verso.
- [ ] Provare vento favorevole e contrario, pioggia e temporale; verificare che la velocità cambi senza teletrasporti o desync.
- [ ] Collegare una barca a vela a un guinzaglio e verificare che Universal Better Towing resti il sistema di controllo senza conflitti.
- [ ] Fare Shift + click destro a mano vuota sulla barca a vela e verificare che il banner ritorni nell’inventario o a terra.
- [ ] Distruggere la barca a vela e verificare che il banner venga restituito senza duplicazioni.
- [ ] Scaricare e ricaricare il chunk con la barca a vela presente e verificare persistenza, vela e particelle.
- [ ] Ripetere tutti i casi da PlayStation Bedrock tramite Geyser: velocità, visibilità privata delle particelle, banner e assenza di crash.
- [ ] Modificare i valori `sailing-boats.*` e usare `/vanillafixes reload` per verificare la configurabilità.

## Criterio di completamento

I primi MVP saranno considerati pronti per il passaggio successivo solo quando:

- la build GitHub Actions è riuscita;
- i test Java sono completati;
- i test PlayStation Bedrock sono completati;
- eventuali problemi sono registrati nel README e corretti.
