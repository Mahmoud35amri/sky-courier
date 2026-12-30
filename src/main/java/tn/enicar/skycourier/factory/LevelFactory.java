package tn.enicar.skycourier.factory;

import tn.enicar.skycourier.enemy.Enemy;
import tn.enicar.skycourier.enemy.EnemyType;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.powerup.PowerUpType;
import tn.enicar.skycourier.world.GameGroup;
import tn.enicar.skycourier.world.Level;
import tn.enicar.skycourier.world.Platform;

/**
 * Fabrique de niveaux : transforme une carte texte ({@link LevelMaps}) en arbre
 * <b>Composite</b> ({@link Level} et ses groupes), en déléguant chaque objet à {@link EntityFactory}.
 */
public final class LevelFactory {

    private static final int TILE = Level.TILE;
    private static final char EMPTY = '.';
    private static final char ROOF = '#';
    private static final char GIRDER = '=';
    private static final char SPAWN = 'P';
    private static final char EXIT = 'E';
    private static final char CHIP = 'c';
    private static final char CHECKPOINT = 'F';
    private static final char MOVING = '~';
    private static final char CRUMBLING = 'x';

    private LevelFactory() {
    }

    public static int levelCount() {
        return LevelMaps.ALL.size();
    }

    /**
     * Construit le niveau d'indice {@code index} (0 = premier niveau).
     *
     * @throws IllegalArgumentException si l'indice n'existe pas
     * @throws IllegalStateException    si la carte est invalide (départ/sortie manquant, caractère inconnu)
     */
    public static Level create(int index) {
        if (index < 0 || index >= levelCount()) {
            throw new IllegalArgumentException("Niveau inexistant : " + index + " (0.." + (levelCount() - 1) + ")");
        }
        LevelMaps.Blueprint blueprint = LevelMaps.ALL.get(index);
        return build(index + 1, blueprint.title(), blueprint.map().strip().split("\\R"));
    }

    static Level build(int number, String title, String[] rows) {
        int columns = 0;
        for (String row : rows) {
            columns = Math.max(columns, row.length());
        }
        Grid grid = new Grid(rows, columns);

        Level level = createLevelShell(number, title, grid);
        int platforms = addPlatforms(level, grid);
        addDynamicPlatforms(level, grid);
        GameGroup groundPatrol = new GameGroup("Ground patrol");
        GameGroup airSquad = new GameGroup("Air squad");
        level.getEnemies().add(groundPatrol);
        level.getEnemies().add(airSquad);

        for (int row = 0; row < grid.rows(); row++) {
            for (int col = 0; col < columns; col++) {
                addEntity(level, grid.at(row, col), row, col, groundPatrol, airSquad);
            }
        }
        if (level.getExit() == null) {
            throw new IllegalStateException("Niveau " + number + " : sortie '" + EXIT + "' manquante");
        }
        // Un boss garde la sortie : elle reste verrouillée tant qu'il est en vie.
        level.getEnemies().entitiesOf(Enemy.class).filter(Enemy::isBoss).findFirst().ifPresent(level.getExit()::guardedBy);
        GameLogger.getInstance().level("Level " + number + " \"" + title + "\" built: " + platforms + " platforms, "
                + level.getCollectibles().countAlive() + " chips, " + level.getEnemies().countAlive() + " enemies, "
                + level.getPowerUps().countAlive() + " power-ups, " + level.getCheckpoints().countAlive() + " checkpoints, "
                + level.getDynamicPlatforms().countAlive() + " dynamic platforms");
        return level;
    }

    private static Level createLevelShell(int number, String title, Grid grid) {
        boolean[][] solid = new boolean[grid.rows()][grid.columns()];
        int spawnRow = -1;
        int spawnCol = -1;
        for (int row = 0; row < grid.rows(); row++) {
            for (int col = 0; col < grid.columns(); col++) {
                char c = grid.at(row, col);
                solid[row][col] = c == ROOF || c == GIRDER;
                if (c == SPAWN) {
                    if (spawnRow >= 0) {
                        throw new IllegalStateException("Niveau " + number + " : plusieurs départs '" + SPAWN + "'");
                    }
                    spawnRow = row;
                    spawnCol = col;
                }
            }
        }
        if (spawnRow < 0) {
            throw new IllegalStateException("Niveau " + number + " : départ '" + SPAWN + "' manquant");
        }
        // Point de départ = milieu du bas de la tuile 'P' (les pieds du joueur).
        return new Level(number, title, solid, (spawnCol + 0.5) * TILE, (spawnRow + 1.0) * TILE);
    }

    /**
     * Regroupe les tuiles en plates-formes : une par passerelle, une par toit (du toit jusqu'en bas).
     * shortcut: suppose des immeubles rectangulaires ; gérer des formes libres si un niveau en a besoin.
     */
    private static int addPlatforms(Level level, Grid grid) {
        int count = 0;
        for (int row = 0; row < grid.rows(); row++) {
            int col = 0;
            while (col < grid.columns()) {
                char c = grid.at(row, col);
                boolean roofTop = c == ROOF && grid.at(row - 1, col) != ROOF;
                if (!roofTop && c != GIRDER) {
                    col++;
                    continue;
                }
                int end = col;
                while (end + 1 < grid.columns() && grid.at(row, end + 1) == c
                        && (c == GIRDER || grid.at(row - 1, end + 1) != ROOF)) {
                    end++;
                }
                int depth = c == GIRDER ? 1 : grid.rows() - row;
                Platform.Style style = c == GIRDER ? Platform.Style.GIRDER : Platform.Style.ROOFTOP;
                level.getTerrain().add(new Platform(col * TILE, row * TILE, (end - col + 1) * TILE, depth * TILE, style));
                count++;
                col = end + 1;
            }
        }
        return count;
    }

    /** Une plate-forme dynamique par suite horizontale de '~' (mobile) ou de 'x' (fragile). */
    private static void addDynamicPlatforms(Level level, Grid grid) {
        for (int row = 0; row < grid.rows(); row++) {
            int col = 0;
            while (col < grid.columns()) {
                char c = grid.at(row, col);
                if (c != MOVING && c != CRUMBLING) {
                    col++;
                    continue;
                }
                int end = col;
                while (grid.at(row, end + 1) == c) {
                    end++;
                }
                int tiles = end - col + 1;
                level.getDynamicPlatforms().add(c == MOVING
                        ? EntityFactory.createMovingPlatform(col * TILE, row * TILE, tiles)
                        : EntityFactory.createCrumblingPlatform(col * TILE, row * TILE, tiles));
                col = end + 1;
            }
        }
    }

    private static void addEntity(Level level, char c, int row, int col, GameGroup groundPatrol, GameGroup airSquad) {
        double x = col * TILE;
        double y = row * TILE;
        if (c == EMPTY || c == ROOF || c == GIRDER || c == SPAWN || c == MOVING || c == CRUMBLING) {
            return;
        }
        if (c == CHIP) {
            level.getCollectibles().add(EntityFactory.createChip(x, y));
        } else if (c == CHECKPOINT) {
            level.getCheckpoints().add(EntityFactory.createCheckpoint(x, y));
        } else if (c == EXIT) {
            level.setExit(EntityFactory.createExit(x, y));
        } else if (EnemyType.fromSymbol(c).isPresent()) {
            EnemyType type = EnemyType.fromSymbol(c).get();
            GameGroup squad = type == EnemyType.CRAWLER ? groundPatrol : airSquad;
            squad.add(EntityFactory.createEnemy(type, x, y));
        } else if (PowerUpType.fromSymbol(c).isPresent()) {
            level.getPowerUps().add(EntityFactory.createPowerUp(PowerUpType.fromSymbol(c).get(), x, y));
        } else {
            throw new IllegalStateException("Niveau " + level.getNumber() + " : caractère inconnu '" + c
                    + "' en (ligne " + row + ", colonne " + col + ")");
        }
    }

    /** Carte rectangulaire : les lignes courtes sont complétées par du vide. */
    private record Grid(String[] lines, int columns) {
        int rows() {
            return lines.length;
        }

        char at(int row, int col) {
            if (row < 0 || row >= lines.length || col < 0 || col >= lines[row].length()) {
                return EMPTY;
            }
            return lines[row].charAt(col);
        }
    }
}
