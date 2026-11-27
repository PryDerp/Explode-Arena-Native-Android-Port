# Explode Arena | Dossier tecnico del motore originale

**Revisione 1 • 26 novembre 2026**  
Riferimento per la reimplementazione nativa Android, senza modifiche al progetto v0.8.

## 1. Metodo e attendibilità

Fonti primarie: SIS Symbian, EXE Windows CE ARM e sorgenti Android v0.8 forniti dall'utente. Dal SIS sono stati estratti l'E32 ARM e il `data.pak` (409088 byte). Il PAK ha 98 voci; i quattro interi a 32 bit di ciascuna voce dell'indice sono offuscati mediante XOR 0xAAAAAAAA. I byte del payload sono sottoposti a XOR 0xAA prima della decompressione. Per estrarre i blocchi è stato utilizzato un piccolo interprete isolato delle routine ARM originali, non l'avvio del gioco. Il disassemblato Symbian usa indirizzi virtuali con base 0x10000000 e inizio del codice all'offset 0x7c dell'E32. Le risorse decodificate rilevanti sono `explode.nps` (36364 byte), `explodearena.lvltypes.dat` (168 byte) e le tre tabelle `explode.nps.anh.dat`, `and.dat`, `ans.dat`.

**Confermato** = dato letto e associato al suo uso nel codice ARM. **Probabile** = convergenza di indizi, non ancora prova completa. **Ignoto** = non tradurre in regola di gameplay. Gli indirizzi riportati sono riferimenti al disassemblato, non simboli originali. I nomi descrittivi sono attribuiti durante l'analisi. L'EXE CE è una seconda versione di riferimento: contiene nomi di risorse quali `bomby.dat`, `bonusy.dat`, `heroes.dat`, `wybuchy.dat`, `smokes.dat`, ma i valori riportati qui derivano dal SIS, non da una verifica di equivalenza fra le piattaforme.

## 2. Parametri del motore

| Parametro | Symbian | Android v0.8 | Evidenza |
|---|---|---|---|
| Cella | 16 px | 16 px | 0x1002fca4, shift 12 nelle coordinate fisse |
| Coordinate | 8 bit frazionari | float | 0x10036da4–0x10036db8, 0x1002f398–0x1002f3a8 |
| Velocità base | 512 unità fisse = 2 px per update di movimento | 44 px/s | `explode.nps` +0x38; 0x10036e1c–0x10036e24; 0x10038444–0x10038470 |
| Fuse | 45 decrementi logici | 2,5 s | `explode.nps` +0xfe2; 0x1002f4a4–0x1002f4e8; 0x1002f9c4–0x1002f9f4 |
| Capacità bombe iniziale | 1 | 1 | 0x10037df0 |
| Campo portata iniziale | 1 (semantica geometrica da verificare) | 2 celle | 0x10037df4 |
| Vite Avventura | 5 iniziali | 3 | 0x10036cc8–0x10036ccc; decremento in Avventura 0x1003c190–0x1003c1b4 |
| Detonazione manuale | flag e timer sentinella −1 | non implementata | 0x10037c90–0x10037c98; 0x1002f4ec–0x1002f504; stringa `detonate:` |

### Frequenza della simulazione (probabile, non confermata)
Il contatore visualizzato nel HUD viene diviso per 32 tramite `ASR #5`, seguito da sottrazione di 1 e clamp a zero (0x10036bdc–0x10036bf8). La funzione 0x10023434 formatta il tempo in minuti e secondi. Ciò suggerisce 32 unità di contatore per secondo, ma non dimostra ancora la frequenza dell'update bombe o del movimento. **Se** le frequenze coincidono, il fuse è 45/32 = 1,40625 s, e la velocità base 64 px/s. Non sostituire ancora i valori in secondi senza un confronto temporale con il gioco originale o la ricostruzione del loop principale.

Coordinate: `pixel = raw / 256`; `tile = raw >> 12`; `centroPx = tile * 16 + 8`. I campi della posizione usano coordinate fisse. Non è necessario usare fixed-point in Android se il risultato riproduce esattamente le regole, ma un update discreto facilita i test deterministici.

## 3. Bombe e collisioni

Il costruttore di bomba a 0x1002f308 è identificato anche dalla riproduzione dell'effetto sonoro di piazzamento. Il caricatore a 0x10024778–0x10024958 legge i primi cinque blocchi di `explode.nps`; l'ultimo contiene un record bomba, con inizio a 0xfe0. La routine 0x100246f4 restituisce il record indicizzato. I primi campi del record:

| Offset nel record | Tipo | Valore | Significato |
|---|---|---:|---|
| 0 | u16 | 0 | ignoto |
| 2 | u16 | 45 | contatore bomba |
| 4 | u16 | 10 | ignoto (non dichiarare durata fiamma) |
| 8 | u32 | 217 | ignoto |
| 12 | u32 | 3 | ignoto |

Pseudocodice concettuale (non codice originale):

```text
if activeBombs >= maxBombs: reject
if cell occupancy mask prohibits placement: reject
spawn at tile center
counter = 45
if owner.remoteFlag: counter = -1
on bomb update (when global inhibit field is zero):
    if counter > 0: decrement by 1
    if counter == 0: trigger explosion
```

Riferimenti: controllo capacità e occupazione 0x10039a70–0x10039a98, percorso alternativo 0x10039c98–0x10039cac; centratura 0x10039ab0–0x10039ae0; contatore 0x1002f9c4–0x1002f9f4; esplosione 0x1002fa24; riduzione bombe attive del proprietario 0x1002fb28–0x1002fb38. La condizione sul contatore è resa semanticamente: verificare i rami ARM prima di riprodurre ogni valore negativo. Il percorso completo della detonazione manuale non è ancora ricostruito.

La propagazione valuta celle lungo gli assi, usa maschere distinte per gli ostacoli (0x1002fca4–0x1002fcf8) e legge flag del proprietario. Un ciclo confronta la distanza con il campo portata usando un limite esclusivo (0x1002fc84–0x1002fc98); **non** è sufficiente per concludere che il valore iniziale 1 equivalga direttamente a una o zero celle visibili: occorre tracciare anche il generatore effettivo delle fiamme. Non confermati: durata delle fiamme, ritardo a catena, comportamento esatto dei cancelli e delle casse, collisioni dei personaggi e maschere complete. Il porting usa `FLAME_TIME=0.7f`, catena `0.05f`: sono valori del porting, non attestati dal binario.

## 4. Bonus: tabella originale completa

Il quarto blocco di `explode.nps` contiene 16 record. Il costruttore 0x100308e0–0x10030980 legge 5 u16, salta 2 byte e legge due u32. Offset riferiti al buffer già decompresso. Il gestore di raccolta 0x10037b84–0x10037d90 applica il punteggio e smista per effect ID. Flag bit 0: reset degli effetti temporanei prima di applicare il nuovo, copia del contatore di durata nello stato del personaggio. Non assumere che il campo durata sia la vita a terra del bonus o che tutti i record siano temporanei.

| Indice | Offset | ID | Flag | Durata raw | Campo 6 ignoto | Punti | Valore raw | Campo 16 ignoto |
|---:|---|---:|---:|---:|---:|---:|---:|---:|
| 0 | 0xc00 | 0 | 0 | 180 | 0 | 1 | 256 | 256 |
| 1 | 0xc3c | 1 | 0 | 180 | 0 | 1 | 256 | 256 |
| 2 | 0xc80 | 2 | 0 | 180 | 2 | 100 | 256 | 76 |
| 3 | 0xcc4 | 3 | 0 | 180 | 1 | 50 | 256 | 128 |
| 4 | 0xd00 | 4 | 0 | 180 | 2 | 100 | 640 | 76 |
| 5 | 0xd3c | 5 | 1 | 120 | 2 | 0 | 256 | 25 |
| 6 | 0xd78 | 4 | 1 | 180 | 0 | 0 | 384 | 25 |
| 7 | 0xdb4 | 6 | 1 | 180 | 1 | 0 | 256 | 25 |
| 8 | 0xdf4 | 4 | 1 | 180 | 0 | 0 | 768 | 25 |
| 9 | 0xe30 | 7 | 1 | 180 | 3 | 0 | 256 | 25 |
| 10 | 0xe6c | 0 | 0 | 180 | 3 | 500 | 5120 | 25 |
| 11 | 0xea8 | 8 | 1 | 180 | 0 | 0 | 256 | 25 |
| 12 | 0xee4 | 9 | 0 | 180 | 0 | 1 | 0 | 128 |
| 13 | 0xf20 | 9 | 0 | 180 | 0 | 1 | 256 | 128 |
| 14 | 0xf5c | 9 | 0 | 180 | 0 | 1 | 512 | 128 |
| 15 | 0xf98 | 9 | 0 | 180 | 0 | 1 | 768 | 128 |

### Effetti identificati

| ID | Comportamento originale | Stato |
|---:|---|---|
| 0 | incrementa campo portata di `value >> 8` (1 o 20) | confermato; geometria da verificare |
| 1 | incrementa capacità bombe di `value >> 8` (1) | confermato |
| 2 | imposta flag detonazione remota +0x4a | confermato il flag e sentinella timer, percorso comando incompleto |
| 3 | imposta flag +0x4b, letto nella logica movimento/collisione | effetto preciso ignoto |
| 4 | assegna velocità assoluta al campo +0xd0 (640, 384, 768 = 2,5; 1,5; 3 px/update) | confermato |
| 5 | imposta flag +0xea | ignoto |
| 6 | imposta flag +0xe8 | ignoto |
| 7 | imposta flag +0xe9, letto anche durante propagazione | effetto preciso ignoto |
| 8 | imposta +0x4c e azzera +0x2c | ignoto |
| 9 | marca uno di quattro flag, completa la collezione, azzera i quattro flag e aggiunge una vita fino al massimo 5 | confermato; identificazione grafica L-I-F-E probabile |

La velocità del bonus positivo è **assegnata**, non incrementata; il porting aumenta di 8 px/s fino a 80. Il reset 0x10037d98 ripristina la velocità base e azzera vari flag. Punteggio: il campo +8 di ogni record viene aggiunto al contatore del personaggio (0x10037bd8–0x10037bec). Il porting attuale genera tre bonus casuali (probabilità 30%, limite 8 per bombe/portata); non è stata accertata la tabella originale di probabilità o l'eventuale cap di questi due campi. Non sostituire il sistema di spawn con percentuali inventate.

## 5. Livelli e modalità

La risorsa `explodearena.lvltypes.dat` è composta da un u32 LE con valore 41 e da 41 record di quattro byte. I bit del primo byte vengono consultati dal filtro originale (0x100255f8–0x10025808; 0x10025964 e seguenti).

- Bit 0x08: 18 livelli Avventura, indici 0–17 (confermato dal filtro e dal controllo vite).
- Bit 0x02: 13 arene, coincide esattamente con gli indici con basi CTF individuate nel porting; associazione a Rubabandiera ad alta confidenza.
- Bit 0x10 e 0x20: entrambi presenti in tutte le 23 arene, indici 18–40. Non assegnare arbitrariamente un nome distinto a questi bit.
- Bit 0x01 e 0x04: rispettivamente 19 e 18 arene; modalità esatta non ancora identificata.
- Secondo byte: 1 per Avventura, 4 per quasi tutte le arene, 2 negli indici 20 e 38. Possibile limite di partecipanti, da confermare nel codice; non usarlo ancora come cap definitivo. Terzo e quarto byte: significato non stabilito.

| ID (0-based) | Flag hex | Campo 1 | Campo 2 | Campo 3 |
|---:|---|---:|---:|---:|
| 0 | 0x08 | 1 | 3 | 0 |
| 1 | 0x08 | 1 | 3 | 0 |
| 2 | 0x08 | 1 | 3 | 0 |
| 3 | 0x08 | 1 | 1 | 0 |
| 4 | 0x08 | 1 | 1 | 0 |
| 5 | 0x08 | 1 | 1 | 0 |
| 6 | 0x08 | 1 | 2 | 0 |
| 7 | 0x08 | 1 | 2 | 0 |
| 8 | 0x08 | 1 | 2 | 0 |
| 9 | 0x08 | 1 | 2 | 0 |
| 10 | 0x08 | 1 | 0 | 0 |
| 11 | 0x08 | 1 | 0 | 0 |
| 12 | 0x08 | 1 | 0 | 0 |
| 13 | 0x08 | 1 | 0 | 0 |
| 14 | 0x08 | 1 | 3 | 0 |
| 15 | 0x08 | 1 | 2 | 0 |
| 16 | 0x08 | 1 | 0 | 0 |
| 17 | 0x08 | 1 | 1 | 0 |
| 18 | 0x37 | 4 | 0 | 0 |
| 19 | 0x35 | 4 | 0 | 0 |
| 20 | 0x37 | 2 | 0 | 0 |
| 21 | 0x31 | 4 | 0 | 0 |
| 22 | 0x35 | 4 | 0 | 0 |
| 23 | 0x32 | 4 | 0 | 0 |
| 24 | 0x35 | 4 | 0 | 0 |
| 25 | 0x37 | 4 | 0 | 0 |
| 26 | 0x36 | 4 | 0 | 0 |
| 27 | 0x33 | 4 | 0 | 0 |
| 28 | 0x37 | 4 | 0 | 0 |
| 29 | 0x36 | 4 | 0 | 0 |
| 30 | 0x31 | 4 | 0 | 0 |
| 31 | 0x35 | 4 | 0 | 0 |
| 32 | 0x33 | 4 | 0 | 0 |
| 33 | 0x35 | 4 | 0 | 0 |
| 34 | 0x37 | 4 | 0 | 0 |
| 35 | 0x37 | 4 | 0 | 0 |
| 36 | 0x37 | 4 | 0 | 0 |
| 37 | 0x35 | 4 | 1 | 1 |
| 38 | 0x35 | 2 | 1 | 2 |
| 39 | 0x35 | 4 | 0 | 2 |
| 40 | 0x36 | 4 | 1 | 1 |

## 6. Animazioni e audio

`explode.nps.anh.dat` contiene 74 record da 20 byte; `and.dat` contiene 578208 byte e `ans.dat` 664 byte. Il JSON allegato riporta tutte le intestazioni in forma raw e come dieci u16 little-endian. Esempi: record 29 e 33 hanno conteggio 3; record 46–52 hanno conteggio 14; il byte a +14 e quello a +15 sono entrambi 16 in questi esempi (dimensioni coerenti con sprite 16×16). La mappatura completa agli stati e la velocità di playback non sono ancora verificate. Non ricavare durata dividendo il numero di frame per 32 senza tracciare il renderer. Identificati i riferimenti audio di piazzamento e di esplosione; la tabella completa dei trigger resta da ricostruire.

## 7. IA e meccaniche ancora da recuperare

Il porting implementa ricerca dei percorsi BFS, valutazione pericolo e decisioni probabilistiche dipendenti dalla difficoltà. Non è stato dimostrato che l'originale usi BFS o gli stessi intervalli. Non ho ricostruito la macchina a stati dei bot, né i criteri per scegliere bersagli, percorsi di fuga, aggressività, raccolta bonus, cattura bandiere o gestione morte/respawn in CTF. Sono aree da investigare, non specifiche recuperate. Anche il significato dell'oggetto mappa 65 e la posizione esatta delle uscite finali restano da verificare.

## 8. Piano di integrazione per Claude (senza introdurre nuove funzioni)

1. Usare questo dossier e il JSON come riferimento, senza modificare gli asset o il formato delle mappe. Mantenere un commit separato per ogni correzione.
2. Priorità: 5 vite in Avventura, dati dei bonus e reset temporanei; testare la raccolta dei quattro flag, incremento e cap 5. Non implementare ancora gli effetti di ID ignoto come se fossero verificati.
3. Recuperare la cadenza del loop e confrontare durata fuse e attraversamento di una casella con video a tempo noto o gioco originale. Solo dopo cambiare secondi e velocità. Testare i 45 decrementi in una simulazione discreta indipendentemente dal clock.
4. Verificare la geometria della portata iniziale e le collisioni prima di cambiare il campo `range` nel porting. Testare tutte le quattro direzioni con blocchi, casse e cancelli.
5. Tracciare il ramo del comando `detonate:` fino alle bombe del proprietario; quindi implementare la detonazione manuale e i test di isolamento fra giocatori.
6. Mappare i 16 bonus alle animazioni originali e ricostruire le probabilità di spawn; usare i bit originali della tabella livelli per il filtro solo dopo aver identificato le modalità.
7. Non sostituire l'IA esistente senza un confronto riproducibile. Documentare separatamente miglioramenti moderni e comportamento originale.

### Limiti

Analisi statica e decodifica di risorse, non playtest del titolo originale; non è stato eseguito né compilato l'APK. Non è stato modificato alcun file del progetto Android. Il JSON non contiene asset grafici, eseguibili, o una specifica completa del motore. I valori grezzi sono riportati anche quando il loro significato è incerto; le ipotesi non devono diventare costanti definitive. Il dossier è una prima base verificabile, non una ricostruzione esaustiva dell'IA, del multiplayer o del timing.

## 9. Identificazione delle fonti (SHA-256)

- `Explode_Arena-87690-mobiles24.sis`: `2d47263342b3adc72fa9d8c1206bcb00c487adde40e282e6b29c6c813ffa8587`
- `ExplodeArena.exe`: `e9ba22462091df548db630e5afc9b28b55d580fc8ef0decfe167d0c226d46882`
- `ExplodeArena_Android_v08.zip`: `9bbf620b60935900575cd6217b16c119018af32060e3852716100b981f228992`
