# Présentation technique — Sky Courier

La validation se fait par une **vidéo de 5 à 6 minutes** et un formulaire (section suivante). Les
sections 0 à 3 détaillent chaque point pour une présentation orale de 15 à 20 minutes et servent de
fiche de révision. Support : diagramme de classes (`docs/uml/class-diagram.png`), code source, jeu
en exécution.

## Vidéo de validation (viser 5 min 30)

| Temps | Contenu |
|-------|---------|
| 0:00 – 0:30 | Présentation de l'équipe et du jeu |
| 0:30 – 1:30 | Démonstration, avec le log en direct à côté du jeu (étapes 2 à 6 et boss, section 1) |
| 1:30 – 4:45 | State, Decorator, Composite, Strategy : pour chacun, le problème, le code, le bénéfice (~50 s) |
| 4:45 – 5:30 | Collaboration entre patrons (boss : State + Strategy + Observer), exemple d'extension, conclusion |

- [ ] Voix réelle des membres de l'équipe : une narration générée par IA ou une vidéo muette est refusée.
- [ ] Durée entre 5 et 6 minutes.
- [ ] Google Drive, « Tous les utilisateurs disposant du lien — Lecteur », lien testé en navigation privée.

## 0. Préparation

- [ ] `mvn clean package` passe (63 tests verts) et `java -jar target/sky-courier.jar` démarre.
- [ ] Le diagramme `docs/uml/class-diagram.svg` est ouvert dans le navigateur (zoomable).
- [ ] L'IDE est ouvert sur les fichiers cités ci-dessous.
- [ ] Un second terminal suit le log en direct :
      `Get-Content logs/game.log -Wait -Tail 5` (PowerShell) ou `tail -f logs/game.log`.

## 1. Démonstration (5-7 min)

| Étape | À montrer | Ce que le log affiche |
|-------|-----------|-----------------------|
| 1 | Menu, puis **Options** : passer en Facile | `[STATE] Game: MENU -> OPTIONS`, `[INFO] Difficulty set to EASY` |
| 2 | **Démarrer** : bandeau « NIVEAU 1 » | `[INFO] Game started`, `[ENTITY] Created ...`, `[LEVEL] Level 1 ... built` |
| 3 | Courir, sauter : regarder « ÉTAT » dans le HUD | `[STATE] Player: IDLE -> RUNNING -> JUMPING` |
| 4 | Ramasser le **Blaster** (à côté du départ), tirer avec X | `[DECORATOR] Blaster applied ...`, `Player: RUNNING -> ATTACKING`, `Created Projectile#..` |
| 5 | Ramasser le **SpeedBoost** sur la passerelle : traînée verte, chaîne `Courier + Blaster + SpeedBoost` en bas de l'écran | `[DECORATOR] SpeedBoost applied ... -> Courier + Blaster + SpeedBoost` puis `removed (expired after 6.0s)` |
| 6 | Écraser un Crawler | `[COLLISION] Player stomped Crawler#..`, `[ENTITY] Destroyed ... (stomped)` |
| 7 | **Pause** (Échap) : le compteur des power-ups est figé | `Game: PLAYING -> PAUSED -> PLAYING` |
| 8 | Prendre le **Shield**, se faire toucher : la bulle disparaît | `Player hit by ... - absorbed by Shield`, `Shield removed (absorbed a hit)` |
| 9 | Atteindre EXIT : niveau 2 | `[LEVEL] Level 1 completed`, `Level changed: 1 -> 2` |
| 10 | Approcher un **Hunter** (niveau 2) : il fonce sur le joueur | `[AI] Hunter#.. strategy: HoverStrategy -> ChaseStrategy` |
| 11 | Niveau 4 : le **Warden** vise, plonge, puis reste assommé ; le toucher à ce moment-là, trois fois | `[STATE] Warden#..: AIMING -> SLAM -> STUNNED`, `[AI] Warden#.. strategy: ...`, `Level 4 exit unlocked` |
| 12 | Finir le niveau 4 (ou mourir jusqu'au Game Over) ; sinon montrer `docs/logs/sample-session.log` (partie complète jusqu'à la victoire) | `Game: PLAYING -> VICTORY` ou `-> GAME_OVER`, `Final score: ...` |

Si le jeu pose problème le jour J : montrer `docs/screenshots/` et `docs/logs/sample-session.log`,
puis passer directement à l'architecture (FAQ du sujet).

## 2. Explication technique (8-10 min)

### Architecture globale (1 min, sur le diagramme)

Un paquet par responsabilité / par patron : `core` (contexte du jeu), `state`, `player`, `powerup`,
`world`, `enemy`, `boss`, `platform`, `event`, `factory`, `logging`, `audio`, `ui`. La logique ne dépend pas de Swing : les états
dessinent via l'interface `state/Screen` implémentée par `ui/Renderer`, d'où des tests sans écran.

Boucle de jeu : `ui/GamePanel` (`runLoop()` cadence les images, `tick()` s'exécute dans le thread Swing) → `Game.update(dt)` →
`state.update(...)` → `PlayingState.update` (`state/PlayingState`) : joueur, arbre du
niveau, collisions, nettoyage, expiration des power-ups, mort, sortie.

### State — trois fois (2 min)

- **Jeu** : `core/Game.setState()` trace la transition puis appelle `enter()`.
  Six états : `MenuState`, `OptionsState`, `PlayingState`, `PausedState`, `GameOverState`,
  `VictoryState`. Exemple : seul `PlayingState` fait avancer l'horloge → la pause gèle
  automatiquement la durée des power-ups.
- **Joueur** : `player/Player.setState()`. Chaque état décide des touches acceptées et de ses
  transitions (`IdleState`, `RunningState`, `JumpingState`, `AttackingState`, `DeadState`).
  Aucun `if (state == ...)` dans `Player`. `AttackingState` n'est accessible que si le
  décorateur Blaster est présent (`canFire()`) : les deux patrons collaborent.
- **Boss** : `boss/Warden.setPhase()`. Trois phases (`AimingPhase` → `SlamPhase` → `StunnedPhase`)
  décident de sa vulnérabilité et de sa dangerosité ; à l'entrée, chacune lui donne aussi sa
  stratégie de déplacement (State + Strategy).

### Decorator (2 min)

- `PlayerAbilities` (composant) ← `BaseAbilities` (composant concret) ← `PowerUpDecorator`
  (décorateur abstrait, attribut `wrapped`) ← `SpeedBoost`, `Shield`, `Blaster`,
  `DoubleJump`.
- Chaque décorateur ne redéfinit que ce qu'il change (`speedMultiplier`, `hasShield`, `canShoot`,
  `extraJumps`)
  et ajoute son **effet visuel** dans `drawEffects` après avoir délégué.
- Décorateurs **temporaires et immuables** : `powerup/PowerUpDecorator.expire()`
  reconstruit la chaîne sans les décorateurs expirés (le décorateur expiré trace son retrait) ;
  `powerup/Shield.consumeShield()` : le bouclier le plus externe se retire quand il absorbe un coup.
- Application tracée dans `player/Player.applyPowerUp()`. Cumul possible : deux SpeedBoost = ×2,56.

### Composite (1,5 min)

- `GameComponent` (composant) ← `GameGroup` (composite) / `Entity` (feuille) ; `Level` est la racine.
- `world/GameGroup` : `update`, `entities` (aplatit l'arbre), `prune` (retire les
  entités détruites) sont récursifs. `CollisionHandler` parcourt `level.getEnemies()` sans savoir
  qu'il contient deux sous-groupes (*Ground patrol*, *Air squad*).
- Approche « transparente » du GoF : `add/remove` sont dans l'interface, les feuilles les refusent.

### Strategy (1 min)

`enemy/Enemy.update()` : l'ennemi délègue son déplacement à `MovementStrategy`
(`PatrolStrategy`, `HoverStrategy`, `ChaseStrategy`, `TrackStrategy`, `DiveStrategy`,
`StillStrategy`). `enemy/Hunter.think()` change de stratégie
**pendant la partie** selon la distance au joueur, et le log le montre (`[AI]`).
Les stratégies déplacent un `Mobile`, pas un `Enemy` : `platform/MovingPlatform` les réutilise.

### Observer (1 min)

`event/EventBus` (sujet) diffuse des `GameEvent` immuables. Deux observateurs, abonnés dans le
constructeur de `Game` : `audio/SoundListener` (sons) et `world/EffectsListener` (particules, scores
flottants). Le joueur, les collisions et le boss publient sans savoir qui écoute ; un observateur en
échec est tracé et n'arrête pas la partie.

### Factory (1 min)

`factory/EntityFactory.createEnemy()` : les clients demandent un `EnemyType` ; la fabrique choisit la
classe concrète, la place dans la tuile et lui attribue sa stratégie initiale, puis trace la
création. `factory/LevelFactory.create()` construit l'arbre Composite à partir d'une carte texte
et rejette les cartes invalides avec un message clair. C'est une **fabrique simple** (méthodes
statiques paramétrées), pas le *Factory Method* du GoF.

### Singleton + système de logging (1 min)

`logging/GameLogger.getInstance()` : idiome *holder* (instance créée au premier appel, thread-safe
sans `synchronized`). `java.util.logging` avec des niveaux personnalisés (`LogCategory`) pour
obtenir exactement `[date heure] [CATEGORIE] message`. Fichier en ajout + écho console ; si le
fichier est inaccessible, le jeu continue avec la console.

### Défis rencontrés et solutions (1 min)

| Défi | Solution |
|------|----------|
| Retirer un power-up *au milieu* d'une chaîne de décorateurs | Décorateurs immuables + `rewrap()` : `expire()` reconstruit la chaîne sans muter l'objet décoré |
| Tester la logique sans écran | Interface `Screen` entre états et Swing ; tests en mode headless |
| Collisions fiables (pas de traversée de mur) | Grille de tuiles, résolution axe X puis axe Y, pas de temps plafonné (`MAX_DT`) |
| Niveaux jouables | Test de carte (largeur des trous, ennemis posés au sol, départ, sortie) + `PlaythroughTest` : un pilote automatique, uniquement par touches, termine chaque niveau et une partie complète. Il a révélé un saut impossible au niveau 3 (corrigé : `fix/level3-main-path`) |
| Log lisible | Identifiant par entité (`Crawler#3`), raison de chaque destruction/retrait |

## 3. Questions probables (5 min)

- **Pourquoi pas une sous-classe `PlayerWithShieldAndSpeed` ?** Explosion combinatoire
  (2⁴ combinaisons pour 4 power-ups, plus le cumul) ; le décorateur compose à l'exécution.
- **Différence State / Strategy ?** Même structure (délégation à un objet interchangeable). En
  State, ce sont les états qui déclenchent les transitions (`IdleState` → `RunningState`) ; en
  Strategy, c'est le contexte (`Hunter.think`) qui choisit l'algorithme, les stratégies ne se
  connaissent pas.
- **Fabrique simple ou Factory Method ?** Fabrique simple : un `switch` sur `EnemyType` dans une
  méthode statique. Le Factory Method délègue la création à des sous-classes ; ici, une seule
  famille d'entités et aucune variante de fabrique, donc une hiérarchie n'apporterait rien.
- **Pourquoi un Observer plutôt que des appels directs ?** Sans lui, `Player` et `CollisionHandler`
  dépendraient du son et des particules. Ajouter une réaction = un `GameEventListener` de plus.
- **Le décorateur modifie-t-il le joueur de base ?** Non : `PowerUpDecoratorTest` vérifie que la
  chaîne d'origine reste intacte après `expire()` et que `BaseAbilities` n'est jamais changé.
- **Pourquoi un Singleton pour le log ?** Un seul fichier, un seul format, accès depuis tout le
  code sans le passer en paramètre. Limite assumée : état global → les tests redirigent le
  fichier par la propriété `skycourier.log`.
- **Ajouter un power-up ?** C'est ce qui a été fait pour le « double saut » : une constante
  `PowerUpType.DOUBLE_JUMP` + une classe `DoubleJump extends PowerUpDecorator` + une méthode
  `extraJumps()` dans `PlayerAbilities`. `Player` ne change pas pour l'application/expiration
  (principe ouvert/fermé) ; il compte seulement les sauts faits en l'air.
- **Ajouter un niveau ?** Une entrée dans `LevelMaps` ; `LevelFactoryTest` vérifie qu'il est valide.
- **Pourquoi Swing et pas JavaFX ?** Intégré au JDK (aucune dépendance), suffisant pour du 2D
  en Java2D, et la logique est isolée derrière `Screen` : changer de framework ne toucherait que `ui/`.

## Correspondance avec la checklist du sujet (annexe A)

| Point | Où le vérifier |
|-------|----------------|
| Jeu fonctionnel, démarre sans erreur | `java -jar target/sky-courier.jar` ; `PlaythroughTest` (4 niveaux + victoire) |
| ≥ 4 patterns correctement implémentés | 7 patrons : tableau du README + diagramme |
| Logging des événements requis | `docs/logs/sample-session.log` (STATE, DECORATOR, ENTITY, COLLISION, LEVEL, INFO, AI) |
| Diagramme UML complet et à jour | `docs/uml/class-diagram.png` / `.svg` / `.puml` |
| Historique Git cohérent | `git log --graph --oneline --all` |
| README avec installation et exécution | `README.md` |
| Code commenté et structuré | Javadoc sur chaque classe, un paquet par patron |
| Interface graphique fonctionnelle | `docs/screenshots/` |
