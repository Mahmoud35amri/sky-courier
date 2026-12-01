# Sky Courier

Projet du module **Design Patterns** (ENICarthage, 2025-2026) — jeu de plateforme 2D en Java/Swing
construit autour de **6 patrons de conception**.

![Partie en cours](docs/screenshots/03-gameplay.png)

## Description

Vous incarnez un petit robot coursier qui livre des **puces de données** de toit en toit dans une
ville nocturne. Il faut traverser trois niveaux (*Rooftop Run*, *Neon Docks*, *Storm Spire*) en
sautant entre les immeubles, en évitant ou en écrasant les robots de sécurité, et atteindre la
balise **EXIT** de chaque niveau.

- **Power-ups temporaires** cumulables : *SpeedBoost* (vitesse ×1,6), *Shield* (absorbe un coup),
  *Blaster* (permet de tirer). Chacun ajoute aussi un effet visuel sur le coursier.
- **Ennemis** : *Crawler* (patrouille au sol), *Drone* (vol ondulant) — tous deux éliminables en
  leur sautant dessus — et *Hunter* (sentinelle qui se met à traquer le joueur quand il approche,
  uniquement destructible au Blaster).
- **Score** : puce +100, ennemi écrasé +200, ennemi abattu +200/+300, fin de niveau +500.
- **Écrans** : menu principal, options (difficulté = nombre de vies), pause, game over, victoire.
- **Traçabilité** : tous les événements importants sont écrits dans `logs/game.log`.

## Membres du Groupe

- Mahmoud Amri

<!-- Ajoutez ici les autres membres du groupe. -->

## Technologies Utilisées

| Rôle | Choix |
|------|-------|
| Langage | Java 17 (compilé avec `--release 17`, testé avec JDK 25) |
| Interface graphique | Swing / Java2D (intégré au JDK) |
| Logging | `java.util.logging` (intégré au JDK) avec un format personnalisé |
| Build | Maven 3.6+ |
| Tests | JUnit 5 (seule dépendance, portée `test`) |
| Diagramme UML | PlantUML (`docs/uml/class-diagram.puml`) |

Le jeu **n'a aucune dépendance à l'exécution** : le JAR produit tourne avec un simple JRE 17+.

## Design Patterns Implémentés

| # | Patron | Où | Rôle dans le jeu |
|---|--------|----|------------------|
| 1 | **State** (obligatoire) | `state/` — `Game` + `GameState` | Écrans du jeu : `MenuState`, `OptionsState`, `PlayingState`, `PausedState`, `GameOverState`, `VictoryState`. Chaque transition est tracée par `Game.setState()`. |
| 1 | **State** (obligatoire) | `player/` — `Player` + `PlayerState` | États du coursier : `IdleState`, `RunningState`, `JumpingState`, `AttackingState`, `DeadState`. Chaque état gère les touches et ses transitions ; `Player.setState()` les trace. |
| 2 | **Decorator** (obligatoire) | `powerup/` | `PlayerAbilities` (composant), `BaseAbilities` (composant concret), `PowerUpDecorator` (décorateur abstrait, attribut `wrapped`), `SpeedBoost`, `Shield`, `Blaster` (décorateurs concrets : capacité + effet visuel). Décorateurs **temporaires et immuables** ; application et retrait tracés. |
| 3 | **Composite** (obligatoire) | `world/` | `GameComponent` (composant), `GameGroup` (composite), `Entity` (feuille), `Level` (racine). Un niveau contient les groupes *Terrain*, *Collectibles*, *Power-ups*, *Enemies* (> *Ground patrol* / *Air squad*), *Projectiles* : mise à jour, rendu, recherche et nettoyage récursifs. |
| 4 | **Strategy** | `enemy/` | `Enemy` délègue son déplacement à une `MovementStrategy` : `PatrolStrategy`, `HoverStrategy`, `ChaseStrategy`. Le `Hunter` **change de stratégie à l'exécution** (tracé `[AI]`). |
| 5 | **Factory** | `factory/` | `EntityFactory` est le point unique de création des ennemis, power-ups, puces, sorties et projectiles (les clients demandent un *type*, jamais une classe concrète). `LevelFactory` transforme une carte texte en arbre Composite. |
| 6 | **Singleton** | `logging/GameLogger` | Journal unique (idiome *initialization-on-demand holder*, thread-safe sans synchronisation). |

Le diagramme de classes global met chaque patron en évidence (un paquet coloré par patron) :
[`docs/uml/class-diagram.png`](docs/uml/class-diagram.png) (haute résolution, 4237×6230) ou
[`docs/uml/class-diagram.svg`](docs/uml/class-diagram.svg) (zoomable).

## Installation

### Prérequis

- JDK 17 ou supérieur (`java -version`)
- Maven 3.6+ (`mvn -v`)

### Étapes

1. Cloner le dépôt : `git clone <URL-du-dépôt> && cd sky-courier`
2. Compiler, tester et empaqueter : `mvn clean package`
3. Exécuter : `java -jar target/sky-courier.jar`

Variante sans Maven (JDK seul, sans les tests) :

```bash
javac -encoding UTF-8 --release 17 -d out $(find src/main/java -name "*.java")
java -cp out tn.enicar.skycourier.Main
```

## Utilisation

| Touche | Action |
|--------|--------|
| ← → (ou Q / D, A / D) | Courir |
| Espace / ↑ (ou Z / W) | Sauter — relâcher tôt pour un petit saut |
| X (ou Ctrl) | Tirer (si le *Blaster* est actif) |
| Échap / P | Pause / reprendre |
| M (en pause) | Abandonner et revenir au menu |
| ↑ ↓ + Entrée | Naviguer dans les menus |
| ← → (Options) | Changer la difficulté : Facile (5 vies), Normal (3), Difficile (1) |

Le HUD affiche le score, les vies, le temps, le niveau, les puces collectées, **l'état courant du
joueur** (State), les **power-ups actifs avec leur temps restant** et la **chaîne de décorateurs**
(ex. `Courier + Blaster + SpeedBoost`).

## Système de Traçabilité (Logging)

`GameLogger` écrit dans `logs/game.log` (créé à côté du dossier de lancement, en mode ajout) et
recopie chaque ligne sur la console :

```
[2026-12-01 23:41:13] [INFO] Game started (difficulty: EASY, lives: 5)
[2026-12-01 23:41:13] [STATE] Game: MENU -> PLAYING
[2026-12-01 23:41:14] [DECORATOR] Blaster applied to Player (duration: 10.0s) -> Courier + Blaster
[2026-12-01 23:41:15] [STATE] Player: RUNNING -> ATTACKING
[2026-12-01 23:41:15] [ENTITY] Created Projectile#33 at (507, 401) [right]
[2026-12-01 23:41:46] [DECORATOR] Shield removed from Player (expired after 10.0s)
[2026-12-01 23:41:48] [AI] Hunter#52 strategy: HoverStrategy -> ChaseStrategy (player within 229px)
[2026-12-01 23:41:49] [COLLISION] Player hit by Hunter#52 - absorbed by Shield
[2026-12-01 23:42:09] [STATE] Game: PLAYING -> GAME_OVER
[2026-12-01 23:42:09] [INFO] Final score: 3200
```

| Catégorie | Contenu |
|-----------|---------|
| `STATE` | Transitions du jeu (`Game: MENU -> PLAYING`) et du joueur (`Player: IDLE -> RUNNING`), horodatées |
| `DECORATOR` | Type de décorateur, objet décoré, durée, chaîne obtenue ; retrait (expiration, coup absorbé, mort) |
| `ENTITY` | Création (position, type, stratégie) et destruction (raison) de chaque entité |
| `COLLISION` | Puce ramassée, power-up ramassé, ennemi écrasé / abattu, joueur touché |
| `LEVEL` | Construction d'un niveau, fin de niveau, changement de niveau |
| `AI` | Changement de stratégie d'un ennemi |
| `INFO` | Démarrage/fin de l'application et de la partie, vies perdues, difficulté, score final |
| `ERROR` | Erreur inattendue (avec trace de pile) |

Un **exemple de session complète** (menu → options → 3 niveaux → game over → quitter) est fourni :
[`docs/logs/sample-session.log`](docs/logs/sample-session.log).

## Tests

```bash
mvn test
```

26 tests JUnit couvrent chaque patron : empilement/expiration/immuabilité des décorateurs,
transitions d'états du joueur et du jeu, opérations récursives du Composite, changement de
stratégie du Hunter, validité et jouabilité des cartes (largeur des trous, ennemis posés au sol),
format du fichier de log. Les tests tournent sans écran (`java.awt.headless=true`) et écrivent
leur journal dans `target/test-logs/`.

## Diagramme UML

Source : [`docs/uml/class-diagram.puml`](docs/uml/class-diagram.puml). Pour le régénérer :

```bash
java -DPLANTUML_LIMIT_SIZE=16384 -jar plantuml.jar -charset UTF-8 -tpng docs/uml/class-diagram.puml
```

## Structure du Projet

```
sky-courier/
├── pom.xml
├── README.md
├── docs/
│   ├── SOUTENANCE.md              # plan de la soutenance (démo, explications, questions)
│   ├── uml/                       # diagramme de classes (.puml, .png, .svg)
│   ├── logs/sample-session.log    # exemple de session complète
│   └── screenshots/
└── src/
    ├── main/java/tn/enicar/skycourier/
    │   ├── Main.java              # point d'entrée
    │   ├── core/                  # Game (contexte State), Input, Action, Difficulty, CollisionHandler
    │   ├── state/                 # State — écrans : GameState, Screen, Menu/Options/Playing/Paused/GameOver/Victory
    │   ├── player/                # State — joueur : Player, PlayerState, Idle/Running/Jumping/Attacking/Dead
    │   ├── powerup/               # Decorator : PlayerAbilities, BaseAbilities, PowerUpDecorator, SpeedBoost, Shield, Blaster
    │   ├── world/                 # Composite : GameComponent, GameGroup, Entity, Level, World + feuilles
    │   ├── enemy/                 # Strategy : Enemy, MovementStrategy, Patrol/Hover/Chase, Crawler/Drone/Hunter
    │   ├── factory/               # Factory : EntityFactory, LevelFactory, LevelMaps (cartes des niveaux)
    │   ├── logging/               # Singleton : GameLogger, LogCategory
    │   └── ui/                    # Swing : GameWindow, GamePanel (boucle de jeu), Renderer
    └── test/java/tn/enicar/skycourier/   # un fichier de test par patron
```

Ajouter un niveau = une entrée dans `LevelMaps` ; un power-up = une constante `PowerUpType` + une
classe décorateur ; un ennemi = une classe `Enemy` + un cas dans `EntityFactory` ; un
comportement = une `MovementStrategy`.

## Gestion de Versions

- `main` : version stable ; `develop` : intégration ; `feature/*`, `fix/*`, `docs/*` : une branche
  par fonctionnalité, fusionnée dans `develop` avec `--no-ff` (l'historique reste lisible avec
  `git log --graph --oneline`).
- Messages au format *Conventional Commits* (`feat:`, `fix:`, `docs:`, `chore:`...).

## Captures d'écran

| Menu | Power-up | Blaster (état ATTACKING) |
|------|----------|--------------------------|
| ![Menu](docs/screenshots/01-menu.png) | ![SpeedBoost](docs/screenshots/04-powerup.png) | ![Blaster](docs/screenshots/05-attacking.png) |

| Pause | Changement de niveau | Game Over |
|-------|----------------------|-----------|
| ![Pause](docs/screenshots/06-pause.png) | ![Niveau 2](docs/screenshots/07-level2.png) | ![Game over](docs/screenshots/08-game_over.png) |
