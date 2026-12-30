# Clash Royale 2D Arena

A Java Swing desktop strategy game. The player deploys cards to control troops and buildings, manages elixir, and tries to destroy the opponent's towers before the match ends.

## Requirements

- Java Development Kit (JDK) 8 or newer
- No external Java libraries are required

Check that Java is installed:

```bash
java -version
javac -version
```

## Run the game

### Windows

Double-click `run.bat`, or run this command from the project folder:

```bat
run.bat
```

### macOS or Linux

```bash
sh run.sh
```

### Compile manually

```bash
javac -d out src/*.java
java -cp out Main
```

## Controls

| Action | Control |
|---|---|
| Select a card | Click a card or press `1`–`4` |
| Deploy a selected card | Click a valid position on your side of the arena |
| Drag and deploy | Drag a card onto the arena and release |
| Cancel selection | `Esc` or press the selected card number again |
| Restart after a match | `Enter` or click the game window |
| Mute or unmute sound | `M` |

Troops and buildings must be deployed on the player's side of the river. Fireball can be used anywhere on the arena.

## Cards

The default deck contains eight cards:

| Card | Elixir | Deployment |
|---|---:|---|
| Knight | 3 | One Knight |
| Archers | 3 | Two Archers |
| Giant | 5 | One Giant |
| Musketeer | 4 | One Musketeer |
| Skeletons | 1 | Three Skeletons |
| Skeleton Army | 3 | Fifteen Skeletons |
| Cannon | 3 | One Cannon |
| Fireball | 4 | One area-damage spell |

## Project structure

- `src/` contains the Java source files.
- `assets/images/` contains the arena, card, troop, and tower images.
- `assets/sounds/` contains the game sound effects and music.
- `tools/` contains scripts used to create the image and sound assets.
- `profile.txt` stores the local player profile.
- `match_history.txt` stores match results.

The game can still run without the image and sound assets, but the display and audio will use their fallback behavior.

## Notes

The troop classes use a shared `Troop` base class. `Giant` uses the building-targeting strategy, the Archers card creates its pair through `ArcherFactory`, and `SkeletonArmy` manages its fifteen `Skeleton` members. The troop hitpoint values follow the project requirements.
