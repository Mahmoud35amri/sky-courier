package tn.enicar.skycourier.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CompositeTest {

    @Test
    void groupsAndLeavesAreHandledUniformly() {
        GameGroup enemies = new GameGroup("Enemies");
        GameGroup air = new GameGroup("Air squad");
        DataChip a = new DataChip(0, 0);
        DataChip b = new DataChip(40, 0);
        enemies.add(a);
        enemies.add(air);
        air.add(b);

        assertEquals(2, enemies.entities().count(), "les feuilles des sous-groupes sont incluses");
        assertEquals(1, air.entities().count());
        assertEquals(2, enemies.entitiesOf(DataChip.class).count());
    }

    @Test
    void pruneRemovesDestroyedLeavesRecursively() {
        GameGroup root = new GameGroup("Root");
        GameGroup sub = new GameGroup("Sub");
        DataChip kept = new DataChip(0, 0);
        DataChip destroyed = new DataChip(0, 0);
        root.add(sub);
        sub.add(kept);
        sub.add(destroyed);

        destroyed.destroy("test");
        assertEquals(1, root.countAlive());
        root.prune();

        assertEquals(1, sub.getChildren().size());
        assertTrue(sub.getChildren().contains(kept));
        assertTrue(root.getChildren().contains(sub), "un groupe vide ou non reste dans l'arbre");
    }

    @Test
    void leavesRefuseChildren() {
        DataChip leaf = new DataChip(0, 0);
        assertThrows(UnsupportedOperationException.class, () -> leaf.add(new DataChip(1, 1)));
    }

    @Test
    void levelExposesSolidTilesAndWalls() {
        boolean[][] map = {
            {false, false, false},
            {true, true, false},
        };
        Level level = new Level(1, "Test", map, 0, 0);

        assertTrue(level.overlapsSolid(10, Level.TILE + 2, 4, 4), "tuile solide");
        assertFalse(level.overlapsSolid(10, 2, 4, 4), "tuile vide");
        assertTrue(level.overlapsSolid(-10, 0, 4, 4), "mur à gauche de la carte");
        assertFalse(level.overlapsSolid(70, 3 * Level.TILE, 4, 4), "vide sous la carte");
        assertEquals(8, level.getChildren().size(), "8 groupes : terrain, plates-formes dynamiques, puces, bonus, ennemis, projectiles, points de passage, effets");
    }
}
