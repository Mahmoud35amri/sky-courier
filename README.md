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
  *Blaster* (permet de tirer), *DoubleJump* (un saut supplémentaire en l'air). Chacun ajoute aussi
  un effet visuel sur le coursier.
- **Points de passage** : un drapeau par niveau ; une fois touché, le coursier y réapparaît après
  une chute ou un coup au lieu de repartir du début du niveau.
- **Saut tolérant** : un saut reste possible un court instant après le bord d'un toit, et un appui
  juste avant l'atterrissage est retenu.
- **Ennemis** : *Crawler* (patrouille au sol), *Drone* (vol ondulant) — tous deux éliminables en
  leur sautant dessus — et *Hunter* (sentinelle qui se met à traquer le joueur quand il approche,
  uniquement destructible au Blaster).
- **Score** : puce +100, ennemi écrasé +200, ennemi abattu +200/+300, fin de niveau +500.
- **Écrans** : menu principal, options (difficulté = nombre de vies), pause, game over, victoire.
- **Rendu** : une ambiance par niveau (crépuscule et lune, projecteurs sur les docks, orage avec
  pluie et éclairs), immeubles détaillés, particules, scores flottants et léger tremblement d'écran.
- **Meilleur score** conservé entre les sessions (`~/.sky-courier/highscore.txt`), affiché au menu
  et en fin de partie.
- **Effets sonores** rétro synthétisés au démarrage (`javax.sound`, aucun fichier audio) ; sans
  carte son, le jeu reste simplement muet.
- **Traçabilité** : tous les événements importants sont écrits dans `logs/game.log`.

## Choix du Jeu

Sky Courier reprend la **proposition n° 1 du sujet (§ 3.1, « Platformer »)** : déplacement
horizontal, sauts, collecte d'objets (les puces jouent le rôle des pièces), ennemis, power-ups et
niveaux — avec un univers graphique original (ville de nuit, robot coursier) plutôt qu'un jeu
existant. Les patrons cités pour cette proposition (State, Decorator, Composite, Factory) sont
tous présents, complétés par Strategy et Singleton.

| Critère du § 3.2 | Réponse |
|------------------|---------|
| Faisabilité | 3 niveaux décrits par des cartes texte, rendu Java2D sans dépendance |
| Applicabilité des patterns | 6 patrons, chacun lié à un besoin réel du jeu (voir tableau ci-dessous) |
| Intérêt technique | Décorateurs temporaires et immuables, changement de stratégie à l'exécution, deux machines à états, arbre Composite parcouru par les collisions |
| Originalité | Thème et personnages originaux ; si l'enseignant considère ce thème comme une idée nouvelle, la validation du sujet (§ 10.1) reste à obtenir avant la soutenance |

## Membres du Groupe

- Mahmoud Amri

<!-- Ajoutez ici les autres membres du groupe le cas échéant. -->

## Organisation du Travail

**Composition** : projet réalisé en **travail individuel**, explicitement autorisé par le sujet
(§ 5.1 « Travail individuel : possible mais plus exigeant »). Le membre unique couvre donc les
quatre rôles de la répartition suggérée (§ 5.2) ; si le projet est repris en groupe, chaque rôle
correspond à des paquets distincts, ce qui limite les conflits Git (une branche par rôle) :

| Rôle suggéré par le sujet | Paquets / fichiers | Branches Git correspondantes |
|---------------------------|--------------------|------------------------------|
| Membre 1 — architecture, State, Composite | `core/`, `state/`, `player/`, `world/` | `feature/composite-world`, `feature/player-states`, `feature/game-states` |
| Membre 2 — interface graphique | `ui/` | `feature/swing-ui` |
| Membre 3 — Decorator, Factory, logging | `powerup/`, `factory/`, `logging/` | `feature/logging`, `feature/power-up-decorators`, `feature/enemies-and-factories` |
| Membre 4 — gameplay, logique métier, tests | `enemy/`, `core/CollisionHandler`, `factory/LevelMaps`, `src/test/` | `feature/tutorial-blaster`, `fix/*`, `test/playthrough` |

**Planning suivi** (§ 5.3, condensé) : conception et choix des patrons → logging dès le début
(premier commit fonctionnel) → patrons de base (Composite, Decorator, Strategy/Factory, State)
→ interface graphique → tests de jouabilité et corrections de niveaux → diagramme UML,
README, exemple de log et préparation de la soutenance (`docs/SOUTENANCE.md`).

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
| 2 | **Decorator** (obligatoire) | `powerup/` | `PlayerAbilities` (composant), `BaseAbilities` (composant concret), `PowerUpDecorator` (décorateur abstrait, attribut `wrapped`), `SpeedBoost`, `Shield`, `Blaster`, `DoubleJump` (décorateurs concrets : capacité + effet visuel). Décorateurs **temporaires et immuables** ; application et retrait tracés. |
| 3 | **Composite** (obligatoire) | `world/` | `GameComponent` (composant), `GameGroup` (composite), `Entity` (feuille), `Level` (racine). Un niveau contient les groupes *Terrain*, *Collectibles*, *Power-ups*, *Enemies* (> *Ground patrol* / *Air squad*), *Projectiles*, *Checkpoints*, *Effects* (particules, feuille purement visuelle) : mise à jour, rendu, recherche et nettoyage récursifs. |
| 4 | **Strategy** | `enemy/` | `Enemy` délègue son déplacement à une `MovementStrategy` : `PatrolStrategy`, `HoverStrategy`, `ChaseStrategy`. Le `Hunter` **change de stratégie à l'exécution** (tracé `[AI]`). |
| 5 | **Factory** | `factory/` | `EntityFactory` est le point unique de création des ennemis, power-ups, puces, sorties et projectiles (les clients demandent un *type*, jamais une classe concrète). `LevelFactory` transforme une carte texte en arbre Composite. |
| 6 | **Singleton** | `logging/GameLogger` | Journal unique (idiome *initialization-on-demand holder*, thread-safe sans synchronisation). |

Le diagramme de classes global met chaque patron en évidence (un paquet par patron) :
[`docs/uml/class-diagram.pdf`](docs/uml/class-diagram.pdf),
[`docs/uml/class-diagram.png`](docs/uml/class-diagram.png) (haute résolution, 4237×6230) ou
[`docs/uml/class-diagram.svg`](docs/uml/class-diagram.svg) (zoomable).

## Installation

### Prérequis

- JDK 17 ou supérieur (`java -version`)
- Maven 3.6+ (`mvn -v`)

### Étapes

1. Cloner le dépôt : `git clone https://github.com/Mahmoud35amri/sky-courier.git && cd sky-courier`
   (dépôt privé : l'enseignant doit y être invité comme collaborateur)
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
| Espace / ↑ (ou Z / W) | Sauter — relâcher tôt pour un petit saut ; second appui en l'air avec *DoubleJump* |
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
[2026-12-01 23:59:51] [INFO] Game started (difficulty: EASY, lives: 5)
[2026-12-01 23:59:51] [STATE] Game: MENU -> PLAYING
[2026-12-01 23:59:52] [DECORATOR] Blaster applied to Player (duration: 10.0s) -> Courier + Blaster
[2026-12-01 23:59:53] [STATE] Player: RUNNING -> ATTACKING
[2026-12-01 23:59:53] [ENTITY] Created Projectile#33 at (509, 401) [right]
[2026-12-01 23:59:54] [DECORATOR] SpeedBoost applied to Player (duration: 6.0s) -> Courier + Blaster + SpeedBoost
[2026-12-02 00:00:11] [COLLISION] Player stomped Crawler#32 (+200)
[2026-12-02 00:00:17] [LEVEL] Level changed: 1 -> 2
[2026-12-02 00:00:24] [DECORATOR] Shield removed from Player (expired after 10.0s)
[2026-12-02 00:00:26] [AI] Hunter#50 strategy: HoverStrategy -> ChaseStrategy (player within 229px)
[2026-12-02 00:00:27] [COLLISION] Player hit by Hunter#50 - absorbed by Shield
[2026-12-02 00:00:42] [STATE] Game: PLAYING -> VICTORY
[2026-12-02 00:00:42] [INFO] Final score: 4200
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

Un **exemple de session complète** (lancement → menu → options → niveaux 1, 2 et 3 → victoire →
menu → quitter, 255 lignes) est fourni : [`docs/logs/sample-session.log`](docs/logs/sample-session.log).
Il a été enregistré dans la vraie fenêtre du jeu (boucle Swing, rendu, écouteur clavier) ; les
touches y étaient envoyées par le pilote automatique des tests de jouabilité plutôt que par un
humain, afin d'obtenir une session reproductible qui passe par tous les cas tracés.

## Tests

```bash
mvn test
```

30 tests JUnit couvrent chaque patron : empilement/expiration/immuabilité des décorateurs,
transitions d'états du joueur et du jeu, opérations récursives du Composite, changement de
stratégie du Hunter, validité des cartes (largeur des trous, ennemis posés au sol), format du
fichier de log. **Tests de jouabilité de bout en bout** (`PlaythroughTest`) : un pilote
automatique qui n'agit que par des appuis de touches termine chacun des 3 niveaux, puis une
partie complète en difficulté Normale (3 vies) jusqu'à l'écran de victoire — avec la vraie
physique, les vrais ennemis et les vraies collisions. Les tests tournent sans écran
(`java.awt.headless=true`) et écrivent leur journal dans `target/test-logs/`.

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
    │   ├── core/                  # Game (contexte State), Input, Action, Difficulty, CollisionHandler, HighScore
    │   ├── state/                 # State — écrans : GameState, Screen, Menu/Options/Playing/Paused/GameOver/Victory
    │   ├── player/                # State — joueur : Player, PlayerState, Idle/Running/Jumping/Attacking/Dead
    │   ├── powerup/               # Decorator : PlayerAbilities, BaseAbilities, PowerUpDecorator, SpeedBoost, Shield, Blaster, DoubleJump
    │   ├── world/                 # Composite : GameComponent, GameGroup, Entity, Level, World + feuilles
    │   ├── enemy/                 # Strategy : Enemy, MovementStrategy, Patrol/Hover/Chase, Crawler/Drone/Hunter
    │   ├── factory/               # Factory : EntityFactory, LevelFactory, LevelMaps (cartes des niveaux)
    │   ├── logging/               # Singleton : GameLogger, LogCategory
    │   ├── audio/                 # Sound : effets sonores synthétisés
    │   └── ui/                    # Swing : GameWindow, GamePanel (boucle de jeu), Renderer
    └── test/java/tn/enicar/skycourier/   # un fichier de test par patron
```

Ajouter un niveau = une entrée dans `LevelMaps` ; un power-up = une constante `PowerUpType` + une
classe décorateur ; un ennemi = une classe `Enemy` + un cas dans `EntityFactory` ; un
comportement = une `MovementStrategy`.

## Livrables et Rendu

| Livrable (§ 4.1) | Emplacement |
|------------------|-------------|
| 1. Code source complet | `src/` (Javadoc sur chaque classe, un paquet par patron) |
| 2. Diagramme de classes UML global | `docs/uml/class-diagram.pdf` (+ `.png`, `.svg`, source `.puml`) |
| 3. Dépôt Git | https://github.com/Mahmoud35amri/sky-courier (privé : inviter l'enseignant) |
| 4. Fichier de log | `docs/logs/sample-session.log` (session complète) ; `logs/game.log` à chaque exécution |
| 5. Exécutable | `target/sky-courier.jar` après `mvn clean package`, ou la release GitHub `v1.1.0` |

Archive prête à déposer sur la plateforme pédagogique (code, historique Git complet, JAR,
diagramme, log, README) :

```bash
mvn clean package
mkdir -p dist/rendu
git archive --format=zip -o dist/rendu/sky-courier-source.zip HEAD
git bundle create dist/rendu/sky-courier-historique.bundle --all   # git clone sky-courier-historique.bundle
cp target/sky-courier.jar docs/uml/class-diagram.pdf docs/logs/sample-session.log README.md dist/rendu/
cd dist && python -m zipfile -c Sky-Courier_rendu.zip rendu/
```

## Gestion de Versions

- `main` : version stable ; `develop` : intégration ; `feature/*`, `fix/*`, `docs/*` : une branche
  par fonctionnalité, fusionnée dans `develop` avec `--no-ff` (l'historique reste lisible avec
  `git log --graph --oneline`).
- Messages au format *Conventional Commits* (`feat:`, `fix:`, `docs:`, `chore:`...).

## Captures d'écran

| Menu | Power-up | Blaster (état ATTACKING) |
|------|----------|--------------------------|
| ![Menu](docs/screenshots/01-menu.png) | ![SpeedBoost](docs/screenshots/04-powerup.png) | ![Blaster](docs/screenshots/05-attacking.png) |

| Pause | Changement de niveau | Niveau 3 |
|-------|----------------------|----------|
| ![Pause](docs/screenshots/06-pause.png) | ![Niveau 2](docs/screenshots/07-level2.png) | ![Niveau 3](docs/screenshots/07b-level3.png) |

| Options | Game Over | Victoire |
|---------|-----------|----------|
| ![Options](docs/screenshots/02-options.png) | ![Game over](docs/screenshots/08-game_over.png) | ![Victoire](docs/screenshots/08-victory.png) |
