# Checklist di test VanillaFixes

Questa checklist serve per verificare i primi MVP sul server reale Paper/Spigot 26.3.

## Compatibilità crossplay

Ogni sezione va provata sia da Java Edition sia da Bedrock tramite PlayStation/Geyser. Il plugin esegue la logica sul server e non richiede mod installate sul client.

## Installazione

- [ ] Scaricare l'artifact JAR dall'ultima build GitHub Actions.
- [ ] Inserire il JAR nella cartella plugins del server.
- [ ] Riavviare il server.
- [ ] Controllare la console: non devono esserci errori di caricamento.
- [ ] Verificare che il plugin risulti attivo con /plugins.

## Ricette

Da Java Edition e da Bedrock tramite PlayStation/Geyser:

- [ ] Craftare una sella.
- [ ] Craftare una name tag.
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

## Criterio di completamento

I primi MVP saranno considerati pronti per il passaggio successivo solo quando:

- la build GitHub Actions è riuscita;
- i test Java sono completati;
- i test PlayStation Bedrock sono completati;
- eventuali problemi sono registrati nel README e corretti.
