# Blood Offering

A two-player card game played on one computer.
Its main idea is **blood sacrifice**: strong minions need other minions as a cost,
and every hero has a power that sacrifices one of your own minions.

Made for the Programming Methodology course project.
Built with Java 25, Gradle (Kotlin DSL), JavaFX and JUnit 5.

---

## Where to find everything

| What | Where | Notes |
| --- | --- | --- |
| Playable game (JAR) | [`release/progmeth_project-1.0-SNAPSHOT.jar`](release/progmeth_project-1.0-SNAPSHOT.jar) | Runs on Windows with Java 25 |
| Report (user manual + UML + JavaDoc link) | [`docs/report.pdf`](docs/report.pdf) | |
| JavaDoc (website) | https://n0a-0.github.io/progmeth-project/javadoc/ | Served by GitHub Pages |
| JavaDoc (source files) | [`docs/javadoc/`](docs/javadoc/) | Open `docs/javadoc/index.html` after cloning |
| UML class diagrams | [`docs/uml/`](docs/uml/) | 7 images, listed below |
| Source code | [`src/main/java/`](src/main/java/) | Packages `application`, `gui`, `logic` |
| Unit tests (JUnit 5) | [`src/test/java/`](src/test/java/) | 101 tests in 11 classes |
| Build files | `build.gradle.kts`, `settings.gradle.kts`, `gradlew`, `gradlew.bat` | |

### UML images (`docs/uml/`)

| File | Shows |
| --- | --- |
| `01-overview.png` | Packages and how they depend on each other |
| `02-logic-card.png` | `Card` and its subclasses, keywords, triggers |
| `03-logic-character.png` | `GameCharacter`, `Hero`, `Minion`, `HeroPower` and its 4 powers |
| `04-logic-effect.png` | The `Effect` interface and its implementations |
| `05-logic-game.png` | `GameManager`, `Player`, `Deck`, `Hand`, `Board`, `Mana` |
| `06-gui-screen.png` | The GUI screens |
| `07-gui-component.png` | Reusable GUI components |

---

## How to run the game

### Option 1: run the JAR (no IDE needed)

1. Install **Java 25** and check it with `java -version`.
2. Download `release/progmeth_project-1.0-SNAPSHOT.jar` into any folder.
3. Open a terminal in that folder and run:

```
java -jar progmeth_project-1.0-SNAPSHOT.jar
```

JavaFX is already inside the JAR. It is bundled for **Windows only**.

### Option 2: run from source

```
git clone https://github.com/N0a-0/progmeth-project.git
cd progmeth-project
.\gradlew run
```

(On macOS or Linux use `./gradlew run`. The main class is `application.Launcher`.)

### Run the tests

```
.\gradlew test
```

The HTML report is written to `build/reports/tests/test/index.html`.

### Build the JAR again

```
.\gradlew jar
```

The JAR is created in `build/libs/`.

---

## Game rules in short

- Each player picks 1 of 4 heroes and 1 of 2 pre-made decks for that hero (20 cards each).
- Hero starts with 20 HP and can gain Armor.
- Start of game: the first player draws 3 cards, the second draws 4 and gets The Coin.
  Each player may replace cards once (mulligan).
- Mana: start with 1 crystal, +1 each turn up to 10. Mana refills at the start of your turn.
- Hand holds at most 10 cards; an extra drawn card is burned. Drawing from an empty deck loses the game.
- Board holds at most 5 minions. A new minion has Zzz (summoning sickness) and cannot attack that turn,
  unless it has Charge.
- Card types: Minion, Spell, Weapon.
- **Blood cost:** some minions need you to pay mana and also sacrifice a number of your own minions.
- Turn timer: 45 seconds for turns 1-2, then 75 seconds.

| Hero | Hero power | Mana | Effect |
| --- | --- | --- | --- |
| Iron Knight | Blood Bulwark | 1 | Sacrifice a minion, gain Armor equal to its health |
| Flame Mage | Blood Flame | 1 | Sacrifice a minion, deal damage equal to its attack to a target |
| Squealer | Rat Offering | 1 | Sacrifice a minion, summon a 1/1 Rat and draw a card |
| Shadow Hunter | Dark Pact | 0 | Sacrifice a minion, gain 1 mana this turn |

The full user manual with screenshots is in [`docs/report.pdf`](docs/report.pdf).

---

## Project structure

```
progmeth-project/
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew / gradlew.bat
├── release/
│   └── progmeth_project-1.0-SNAPSHOT.jar    # runnable game
├── docs/
│   ├── report.pdf                           # report
│   ├── javadoc/                             # generated JavaDoc (GitHub Pages)
│   └── uml/                                 # UML class diagrams (PNG)
└── src/
    ├── main/java/
    │   ├── application/                     # Launcher (entry point)
    │   ├── gui/                             # JavaFX screens and components
    │   └── logic/                           # game rules, no JavaFX code
    │       ├── card/                        # Card, MinionCard, SpellCard, WeaponCard
    │       ├── character/                   # GameCharacter, Hero, Minion, HeroPower
    │       ├── effect/                      # Effect interface and implementations
    │       └── game/                        # GameManager, Player, Deck, Hand, Board, Mana
    └── test/java/                           # JUnit 5 tests
```

The `logic` package has no JavaFX code, so every game rule can be tested without opening a window.

---

## Object-oriented design (summary)

- **Inheritance:** `Card` is the parent of `MinionCard`, `SpellCard`, `WeaponCard`.
  `GameCharacter` is the parent of `Hero` and `Minion`. `HeroPower` has 4 subclasses.
- **Interface:** `Effect` (17 implementations, combined by `CompositeEffect`), `Damageable`, `Refreshable`.
- **Polymorphism:** `GameManager` calls `card.validate()` / `card.play()`, `power.use()` and `effect.apply()`
  through the parent types and does not check the concrete type.
- **Access modifiers:** game state is `private` and changed only through methods that check the rules.
  `protected` is used for parent constructors and for methods that subclasses override (for example `HeroPower.activate()`).

More detail is in the report.
