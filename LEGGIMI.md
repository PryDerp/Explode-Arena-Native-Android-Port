# Explode Arena per Android — versione 0.13

Remake fan-made, solo per uso personale. Grafica, suoni e musica originali di Infinite Dreams (2005).

Vedi `REVISIONE_013.md` per le correzioni audio/collisioni della 0.13 e le verifiche da fare su Android.

## Come aprirlo
1. Android Studio → **File › Open** → cartella `ExplodeArena`.
2. Se chiede di creare il Gradle wrapper o aggiornare il plugin, accetta.
3. Collega il telefono e premi **Run ▶**.

## Cosa c'è
- **Font originali** estratti da menu.nps/explode.nps (grande dorato e piccolo bianco) per menu, HUD e bottoni.
- **Avventura**: 5 vite, punteggio dei bonus e collezione L-I-F-E (+1 vita, massimo 5), come nel motore originale.
- **Bonus come nell'originale**: probabilità per livello, pesi originali dei tipi, opzione BONUS.
- **Blocchi che ricrescono nelle arene** (lampeggiano prima di tornare), opzione BLOCCHI.
- **Cadenza originale di 32 passi al secondo**: miccia 1,4 s, velocità 64 px/s, bonus velocità 80 px/s (assegnato, non cumulativo), tempo di partita ∞/1/2/3 minuti.
- **Menu originale ricostruito**: splash Element Studio, logo Infinite Dreams, schermata del titolo,
  menu principale e scelta eroe sugli sfondi originali animati (menu.lvl000-020), bomba-cursore
  e illustrazioni grandi dei personaggi nel colore scelto. I testi sono ridisegnati
  (font e testi originali stavano in fonts.dat/locstrings.dat, assenti nel pacchetto).
- **Musica originale**: il modulo contiene 6 brani (menu, 3 temi di gioco, jingle vittoria/sconfitta),
  il tema dipende dal livello (tabella lvltypes).
- **Scelta personaggio**: worker, girl, fatman, skater nei **9 colori originali**
  (palette multicolore ricavate dall'exe: menu.npp, righe 16-24), scelta arena/livello.
- **Multiplayer** con le opzioni del menu originale (ricavate dall'exe):
  - modalità **DEATHMATCH** (round, vince l'ultimo in piedi) o **RUBA BANDIERA** (2 squadre,
    basi originali degli oggetti 64, respawn, si segna portando la bandiera nemica alla propria base);
  - numero di **CPU** (1-3), **livello CPU** (facile/normale/difficile), **tempo** (1-10 min o infinito),
    **vittorie/catture** per vincere il match (1, 3, 5).
  - Ruba bandiera solo nelle 13 arene che hanno le due basi.
- **Avventura** (livelli originali 1-18): raccogli le chiavi numerate (anche nascoste sotto
  i blocchi), apri i cancelli con lo stesso numero e raggiungi il cancello d'uscita.
  Alieni nelle posizioni originali, 3 vite, respawn.
- **Arene** (23 arene originali): partenze originali (2 o 4 giocatori), basi con bandiera, piattaforme rotanti.
- Bomba originale (bomba nera con miccia), esplosioni a croce e a catena, blocchi distruttibili con fumo,
  bonus (bomba in più, fiamma più lunga, velocità), animazioni di morte e respawn.
- Tutti gli effetti sonori originali (bombe, bonus, morti, menu…).
- Tasto Indietro → torna al menu.

## Se qualcosa non torna
- **Niente audio**: controlla il volume multimediale (i tasti volume ora lo regolano anche in gioco).
- **Direzioni del personaggio scambiate**: in `Game.kt` cambia `DIR_GROUP`
  (gruppi di frame 0..7 usati per SU, DESTRA, GIÙ, SINISTRA).
- Errori di compilazione: incolla il messaggio di Android Studio a Claude.

## Non ancora fedele all'originale
- Oggetto 65 (sulle grate dei muri) non ancora identificato.
- Tempi esatti (bombe, velocità) e bonus rari: da ricavare dall'exe nel prossimo passo.
- Menu originali (questi sono ridisegnati per il touch), multiplayer.
- Le regole esatte dell'avventura e i bonus rari (teschio, L-I-F-E, punto interrogativo).

## File
- `Game.kt` — logica: movimento a griglia, bombe, fiamme, bonus, alieni, IA, fine partita
- `GameView.kt` — schermate, HUD, controlli touch, camera
- `Assets.kt` — animazioni, suoni (SoundPool), musica (MediaPlayer)
- `Level.kt` — tile, livelli, griglia collisioni (0 libero, 1 muro, 2 blocco)


Vedi `REVISIONE_09.md` per le modifiche e `docs/` per il dossier del motore originale.
