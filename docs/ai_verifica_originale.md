# Explode Arena – verifica del pathfinder, costi, stallo e PRNG

Base di confronto: Android v0.34. Fonti: SIS Symbian originale (stream zlib a 0x62619, offset codice 124, VA 0x10000000) ed EXE Windows CE (.text VA 0x11000, offset file 0x400). Le parole ARM del disassemblato allegato sono state confrontate con i byte dei due file. Le routine sono state testate con un interprete ARM isolato e strutture di memoria sintetiche, non eseguendo il gioco completo.

## Pathfinder
- Symbian 0x1000112c–0x10001a0c, CE 0x12260 e blocchi successivi fino a 0x135e4 (CE contiene anche varianti della ricerca).
- Griglia: nodo di 24 byte, indicizzato row-major. Predecessore x/y a +0/+2 (16 bit), puntatore cella originale +4, flag ricerca +8, priorità +0xc, costo cumulativo +0x10, euristica +0x14.
- Flag di ricerca separati dai flag della cella: 1 = chiuso, 2 = escluso, 4 = aperto. Inizializzazione a 0x10000188; aggiunta alla lista aperta a 0x10001a10; rimozione a 0x10001abc (sostituzione con ultimo elemento). In CE 0x111cc inizializza i nodi, e 0x12c3c è il ramo di inserimento.
- A* pesato: h = 5*(abs(x-targetX)+abs(y-targetY)), priorità = g+h+penalità direzionale. La penalità 60 non è sommata al costo g cumulativo; è applicata alla priorità in base al valore della funzione virtuale direzione. Mappatura dei valori in Symbian: 0 penalizza alto, 1 basso, 2 sinistra, 3 destra; valori diversi non applicano la penalità. Non è ancora verificato se il valore rappresenti orientamento corrente, opposto o stato di movimento.
- Ordine dei vicini: sinistra, destra, alto, basso (Symbian). Minimo stretto nella lista aperta; parità conserva il primo nell'ordine corrente, alterato dalla rimozione con scambio. I nodi già visitati possono essere aggiornati se il costo cumulativo migliora. Uscita anticipata alla scoperta della destinazione: non è A* canonico ottimale.
- Se origine = destinazione, restituisce 2 con percorso di una cella; successo restituisce 1, fallimento 0. Il percorso memorizza coordinate da destinazione verso origine; il controller cerca il prossimo passo e comanda il movimento fino al centro della cella (16*cella+8).

## Costi
Routine principale Symbian 0x10036890, CE 0x29a68. Wrapper AI Symbian 0x10002350, CE 0x135e8.

    if (flags & 0x01) return 100
    if (flags & actorMask) return 8
    if (flags & 0x10) return 10
    return 1

Routine alternativa Symbian 0x100368c8, CE 0x29a98:

    if (flags & 0x01) return 100
    if (flags & 0x02) return 40
    if (flags & 0x10) return 10
    return 1

I test della propagazione in 0x1002fcc0–0x1002fcf4 distinguono flag 1 (ostacolo solido) e 2 (ostacolo distruttibile con eccezione del potenziamento). 0x10 è marcato nella proiezione della propagazione (0x1002fdd8 → 0x10035b4c), 0x20 è impostato/rimosso da oggetti di tipo 67 (effetti delle esplosioni; 0x10040a48, 0x10040b54, 0x10040af8). La corrispondenza completa del flag 0x04 e della maschera del personaggio con tutti i tipi di oggetto resta da verificare. Non utilizzare il costo 100 per rendere attraversabile un muro: esclusione e costo sono concetti distinti. La maschera actor è letta a +0x2c Symbian e +0x28 CE.

## Stallo
- Contatore per controller: +0x218 Symbian, +0x118 CE.
- Preparazione griglia standard: <=90 esclude flag 0x31 (1|16|32), >90 esclude 0x21 (1|32). Riferimenti: Symbian 0x10000220–0x100002b0, CE 0x11268–0x112f0. Verificati dinamicamente con celle di flag singolo, ai valori 90 e 91.
- Variante di griglia (stato flag +0x9fc = 1): esclude 0x25 | actorMask; 0x10000308–0x1000037c, CE 0x11328–0x11398. Non si tratta della stessa regola standard.
- Incremento su fallimento del metodo virtuale di selezione del passo (0x100009ac–0x100009bc, 0x10000a04–0x10000a10; analoghi rami). Reset dopo richiesta bomba, es. 0x100008ac–0x100008b0. Un contatore >154 è azzerato al passaggio nella routine di fine aggiornamento (0x100010c8–0x100010d4; CE 0x12218–0x12220). Con >90 anche il ramo di fuga cambia (0x10000674–0x1000067c).
- Reset casuale quando si invoca la routine 0x100003cc/0x113d0: byte PRNG >= soglia, 64/128/224 per difficoltà 0/1/2. Percentuali teoriche su byte uniforme: 75%/50%/12,5% per chiamata, non per frame. Il contatore non è un timer di secondi: cresce quando fallisce la decisione e non necessariamente a ogni aggiornamento globale.
- Da verificare tutte le condizioni di invocazione/reset, e gli stati di movimento per i vari controller.

## PRNG
LCG su parola a 32 bit, overflow modulo 2^32: state = state*20077 + 12345. Equivalente 0x4e6d e 0x3039. Restituisce la nuova parola intera, non il classico rand() a 15 bit. Symbian 0x1000dcb8–0x1000dce0, stato +0x364; CE 0x4f1d0–0x4f1f0, stato +0x4f4. Setter Symbian 0x1000dce4, CE 0x4f1f4. Entrambe le inizializzazioni scrivono 0x1234 e subito dopo sovrascrivono il seed con il risultato di una chiamata esterna (Symbian 0x1000dcec, CE 0x4f1fc); origine precisa di tale risultato non risolta. Il ramo CTF usa state & 255. Il seed e l'ordine delle chiamate sono essenziali per replicare una partita; la v0.34 usa Kotlin Random, con generatore loot separato. Non sostituire indiscriminatamente i generatori prima di tracciare il consumo del PRNG.

Kotlin equivalente, overflow Int intenzionale:

```kotlin
class OriginalRandom(seed: Int) {
    var state: Int = seed
        private set
    fun nextWord(): Int {
        state = state * 20077 + 12345
        return state
    }
    fun nextByte(): Int = nextWord() and 0xff
}
```

## Test e limiti
Per ciascun binario: 5 seed * 1000 chiamate PRNG = 5000; 256 flag * 256 maschere = 65536 casi di costo principale; 256 casi costo alternativo. Quattro casi di percorso confrontati tra i binari (griglia sintetica 7x7, 4 passi liberi/flag 4, 6 passi per evitare una cella flag 16 o muro, maschera standard). Ulteriori quattro prove della routine Symbian con i valori direzionali 0..3 e quattro prove delle maschere anti-stallo 90/91. Le prove dei costi sono exhaustive sugli input byte, non un playtest; le prove di percorso non coprono tutti i livelli o l'intero comportamento della CPU.

La v0.34 è stata ispezionata ma non modificata: BFS, temporizzazione thinkT, probabilità Kotlin e escapeDirection rimangono in uso. Prima dell'integrazione, mappare le celle e gli stati dinamici originali, integrare il controller per passi e verificare i casi di bombe/bonus/respawn e tutte le modalità. Non è ancora una decodifica integrale dell'IA.
