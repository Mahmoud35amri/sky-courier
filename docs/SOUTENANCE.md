# Soutenance technique — Sky Courier

Durée : 15 à 20 minutes. Support : diagramme de classes (`docs/uml/class-diagram.png`),
code source, jeu en exécution.

## 0. Préparation (avant d'entrer)

- [ ] `mvn clean package` passe (30 tests verts) et `java -jar target/sky-courier.jar` démarre.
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
| 11 | Finir le niveau 3 (ou mourir jusqu'au Game Over) ; sinon montrer `docs/logs/sample-session.log` (partie complète jusqu'à la victoire) | `Game: PLAYING -> VICTORY` ou `-> GAME_OVER`, `Final score: ...` |

Si le jeu pose problème le jour J : montrer `docs/screenshots/` et `docs/logs/sample-session.log`,
puis passer directement à l'architecture (FAQ du sujet).

## 2. Explication technique (8-10 min)

### Architecture globale (1 min, sur le diagramme)

Un paquet par responsabilité / par patron : `core` (contexte du jeu), `state`, `player`, `powerup`,
`world`, `enemy`, `factory`, `logging`, `ui`. La logique ne dépend pas de Swing : les états
dessinent via l'interface `state/Screen` implémentée par `ui/Renderer`, d'où des tests sans écran.

Boucle de jeu : `ui/GamePanel.java:71` (`tick`, Timer Swing ~60 FPS) → `Game.update(dt)` →
`state.update(...)` → `PlayingState.update` (`state/PlayingState.java:23`) : joueur, arbre du
niveau, collisions, nettoyage, expiration des power-ups, mort, sortie.

### State — deux fois (2 min)

- **Jeu** : `core/Game.java:48` `setState()` trace la transition puis appelle `enter()`.
  Six états : `MenuState`, `OptionsState`, `PlayingState`, `PausedState`, `GameOverState`,
  `VictoryState`. Exemple : seul `PlayingState` fait avancer l'horloge → la pause gèle
  automatiquement la durée des power-ups.
- **Joueur** : `player/Player.java:84`. Chaque état décide des touches acceptées et de ses
  transitions (`IdleState`, `RunningState`, `JumpingState`, `AttackingState`, `DeadState`).
  Aucun `if (state == ...)` dans `Player`. `AttackingState` n'est accessible que si le
  décorateur Blaster est présent (`canFire()`) : les deux patrons collaborent.

### Decorator (2 min)

- `PlayerAbilities` (composant) ← `BaseAbilities` (composant concret) ← `PowerUpDecorator`
  (décorateur abstrait, attribut `wrapped`) ← `SpeedBoost`, `Shield`, `Blaster`.
- Chaque décorateur ne redéfinit que ce qu'il change (`speedMultiplier`, `hasShield`, `canShoot`)
  et ajoute son **effet visuel** dans `drawEffects` après avoir délégué.
- Décorateurs **temporaires et immuables** : `powerup/PowerUpDecorator.java:77` `expire()`
  reconstruit la chaîne sans les décorateurs expirés (le décorateur expiré trace son retrait) ;
  `powerup/Shield.java:39` : le bouclier le plus externe se retire quand il absorbe un coup.
- Application tracée dans `player/Player.java:245`. Cumul possible : deux SpeedBoost = ×2,56.

### Composite (1,5 min)

- `GameComponent` (composant) ← `GameGroup` (composite) / `Entity` (feuille) ; `Level` est la racine.
- `world/GameGroup.java:45-68` : `update`, `entities` (aplatit l'arbre), `prune` (retire les
  entités détruites) sont récursifs. `CollisionHandler` parcourt `level.getEnemies()` sans savoir
  qu'il contient deux sous-groupes (*Ground patrol*, *Air squad*).
- Approche « transparente » du GoF : `add/remove` sont dans l'interface, les feuilles les refusent.

### Strategy (1 min)

`enemy/Enemy.java:23` : l'ennemi délègue son déplacement à `MovementStrategy`
(`PatrolStrategy`, `HoverStrategy`, `ChaseStrategy`). `enemy/Hunter.java:34` change de stratégie
**pendant la partie** selon la distance au joueur, et le log le montre (`[AI]`).

### Factory (1 min)

`factory/EntityFactory.java:37` : les clients demandent un `EnemyType` ; la fabrique choisit la
classe concrète, la place dans la tuile et lui attribue sa stratégie initiale, puis trace la
création. `factory/LevelFactory.java:37` construit l'arbre Composite à partir d'une carte texte
et rejette les cartes invalides avec un message clair.

### Singleton + système de logging (1 min)

`logging/GameLogger.java:47-54` : idiome *holder* (instance créée au premier appel, thread-safe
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
  (2³ combinaisons pour 3 power-ups, plus le cumul) ; le décorateur compose à l'exécution.
- **Différence State / Strategy ?** Même structure (délégation à un objet interchangeable). En
  State, ce sont les états qui déclenchent les transitions (`IdleState` → `RunningState`) ; en
  Strategy, c'est le contexte (`Hunter.think`) qui choisit l'algorithme, les stratégies ne se
  connaissent pas.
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
| Jeu fonctionnel, démarre sans erreur | `java -jar target/sky-courier.jar` ; `PlaythroughTest` (3 niveaux + victoire) |
| ≥ 4 patterns correctement implémentés | 6 patrons : tableau du README + diagramme |
| Logging des événements requis | `docs/logs/sample-session.log` (STATE, DECORATOR, ENTITY, COLLISION, LEVEL, INFO, AI) |
| Diagramme UML complet et à jour | `docs/uml/class-diagram.png` / `.svg` / `.puml` |
| Historique Git cohérent | `git log --graph --oneline --all` |
| README avec installation et exécution | `README.md` |
| Code commenté et structuré | Javadoc sur chaque classe, un paquet par patron |
| Interface graphique fonctionnelle | `docs/screenshots/` |
