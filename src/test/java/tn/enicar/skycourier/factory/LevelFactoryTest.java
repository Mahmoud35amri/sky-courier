package tn.enicar.skycourier.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import tn.enicar.skycourier.enemy.Crawler;
import tn.enicar.skycourier.enemy.Enemy;
import tn.enicar.skycourier.world.Checkpoint;
import tn.enicar.skycourier.world.DynamicPlatform;
import tn.enicar.skycourier.world.Level;

class LevelFactoryTest {

    /** Hauteur max franchissable : apex du saut ≈ 3,9 tuiles. */
    private static final int MAX_GAP = 3;

    @Test
    void everyLevelBuildsAPlayableCompositeTree() {
        for (int i = 0; i < LevelFactory.levelCount(); i++) {
            Level level = LevelFactory.create(i);

            assertEquals(17, level.getRows(), "hauteur d'écran");
            assertNotNull(level.getExit());
            assertTrue(level.getCollectibles().countAlive() > 0, "puces");
            assertTrue(level.getPowerUps().countAlive() > 0, "power-ups");
            assertTrue(level.getEnemies().countAlive() > 0, "ennemis");
            assertEquals(2, level.getEnemies().getChildren().size(), "sous-groupes Ground patrol / Air squad");

            int spawnCol = (int) (level.getSpawnX() / Level.TILE);
            int spawnRow = (int) (level.getSpawnY() / Level.TILE);
            assertTrue(level.isSolidTile(spawnCol, spawnRow), "le départ repose sur un toit");
            assertTrue(level.overlapsSolid(level.getExit().getX(), level.getExit().getY() + level.getExit().getHeight() + 1, 1, 1),
                    "la sortie repose sur un toit");

            level.getEnemies().entitiesOf(Crawler.class).forEach(c ->
                    assertTrue(level.overlapsSolid(c.getX(), c.getY() + c.getHeight() + 1, c.getWidth(), 1),
                            c.getName() + " doit être posé sur un toit"));
            assertTrue(level.getCheckpoints().countAlive() > 0, "au moins un point de passage");
            level.getCheckpoints().entitiesOf(Checkpoint.class).forEach(flag ->
                    assertTrue(level.overlapsSolid(flag.getX(), flag.getFootY() + 1, flag.getWidth(), 1),
                            flag.getName() + " doit être planté sur un toit"));
            level.getDynamicPlatforms().entitiesOf(DynamicPlatform.class).forEach(p ->
                    assertFalse(level.overlapsSolid(p.getX(), p.getY(), p.getWidth(), p.getHeight()),
                            p.getName() + " empiète sur le décor"));
            boolean hasBoss = level.getEnemies().entitiesOf(Enemy.class).anyMatch(Enemy::isBoss);
            assertEquals(hasBoss, level.getExit().isLocked(), "seul un boss verrouille la sortie");
            assertGroundGapsAreJumpable(level);
        }
    }

    @Test
    void crawlersNeverWalkOffTheirRoof() {
        Level level = LevelFactory.create(0);
        for (int frame = 0; frame < 1200; frame++) {
            level.update(1 / 60.0);
        }
        for (Enemy crawler : level.getEnemies().entitiesOf(Crawler.class).toList()) {
            assertTrue(level.overlapsSolid(crawler.getX(), crawler.getY() + crawler.getHeight() + 1, crawler.getWidth(), 1),
                    crawler.getName() + " est tombé du toit");
        }
    }

    @Test
    void invalidMapsAreRejectedWithAClearMessage() {
        IllegalStateException missingSpawn = assertThrows(IllegalStateException.class,
                () -> LevelFactory.build(9, "Bad", new String[] {"....E", "#####"}));
        assertTrue(missingSpawn.getMessage().contains("départ"));

        IllegalStateException unknown = assertThrows(IllegalStateException.class,
                () -> LevelFactory.build(9, "Bad", new String[] {"P.?.E", "#####"}));
        assertTrue(unknown.getMessage().contains("'?'"));

        assertThrows(IllegalArgumentException.class, () -> LevelFactory.create(LevelFactory.levelCount()));
    }

    /** Aucune suite de plus de 3 colonnes sans le moindre appui (toit ou passerelle). */
    private static void assertGroundGapsAreJumpable(Level level) {
        int gap = 0;
        for (int col = 0; col < level.getColumns(); col++) {
            boolean footing = false;
            for (int row = 0; row < level.getRows(); row++) {
                footing |= level.isSolidTile(col, row);
            }
            gap = footing ? 0 : gap + 1;
            assertTrue(gap <= MAX_GAP, level.getName() + " : trou trop large en colonne " + col);
        }
    }
}
