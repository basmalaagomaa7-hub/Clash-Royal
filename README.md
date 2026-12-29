# Clash Royale 2D (Java Swing)

Code generated from `uml/class-diagram-v2.mmd`. The game rules (3:00 match, overtime, bridges, cooldowns) follow `uml/flowchart.mmd`.
Pure Java SE. No libraries. Works on Java 8 or newer.

## Run it

**Option A: double-click / terminal**
- Windows: double-click `run.bat`
- macOS / Linux: `sh run.sh`

**Option B: by hand**
```
javac -d out src/*.java
java -cp out Main
```

**Option C: IntelliJ / NetBeans / Eclipse**
Create an empty Java project, copy all files from `src/` into its `src` folder, and run `Main`.
Put the **`assets` folder in the project's main folder**, next to `src`, not inside it. If it's missing, the game still runs, but with plain circles and no sound.

You need a **JDK** (not only a JRE). Check with `javac -version`.

## How to play
| Action | How |
|---|---|
| Play a card | Drag a card from the bottom onto the field and release it |
| Or | Click a card (or press **1-4**), then click on the field |
| Cancel | **ESC**, or press the same number again |
| Restart after a match | Click, or press **ENTER** |
| Mute / unmute | **M** |

- Troops and buildings can only go on **your half** (below the river). The other half turns red while you hold a card.
- **Fireball** can be dropped anywhere.
- Destroy a princess tower = 1 crown. Destroy the king tower = 3 crowns and you win right away.
- At 0:00 with equal crowns you get **1 minute of overtime with double elixir**.
- Win = +30 trophies, loss = -30. They are saved in `profile.txt`. Change the first line of that file to set your name.
- Every match is added to `match_history.txt`.

## Deck (8 cards)
Knight 3, Archers 3 (x2), Giant 5, Musketeer 4, Skeletons 1 (x3), Skeleton Army 3 (x15), Cannon 3, Fireball 4.

## Graphics and sounds (`assets/`)
All of the art and audio is original. It was drawn and synthesized with the scripts in `tools/`. No files come from Supercell.

- `assets/images/`: troops (`knight_blue.png`, `knight_red.png`, ...), towers, cannon, fireball, explosion, card pictures (`card_*.png`) and the arena background. Unit images are saved at 2x size and drawn at half size.
- `assets/sounds/`: `deploy`, `sword`, `arrow`, `musket`, `tower_shot`, `cannon`, `fireball`, `tower_destroyed`, `invalid`, `overtime`, `victory`, `defeat`, and the looping `music`.

To use your own art or sound, replace a file and keep the same name. Any missing image falls back to the simple drawing, and any missing sound is just silent.

To regenerate or change the assets: `pip install cairocffi numpy`, then
`python3 tools/make_sprites.py assets/images` and `python3 tools/make_sounds.py assets/sounds`.
