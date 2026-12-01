package tn.enicar.skycourier.state;

import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.core.Input;
import tn.enicar.skycourier.enemy.Enemy;
import tn.enicar.skycourier.player.Player;
import tn.enicar.skycourier.world.Level;

/**
 * Joueur automatique minimal utilisé par les tests de jouabilité : il ne fait qu'appuyer sur
 * les touches (comme un humain), avec les mêmes règles et la même physique que le vrai jeu.
 * Stratégie : courir à droite, sauter devant un trou, un mur ou un ennemi, tirer si armé.
 */
final class AutoPilot {

    private static final double STUCK_DELAY = 1.5;

    private final Game game;
    private final Set<Integer> held = new HashSet<>();
    private double lastX = Double.NaN;
    private double lastProgressTime;

    AutoPilot(Game game) {
        this.game = game;
    }

    /** Décide des touches pour la prochaine image (à appeler avant {@code game.update}). */
    void step() {
        Player player = game.getPlayer();
        Level level = game.getLevel();
        if (player.isDead()) {
            releaseAll();
            return;
        }
        down(KeyEvent.VK_RIGHT);
        if (player.isOnGround() && held.contains(KeyEvent.VK_SPACE)) {
            up(KeyEvent.VK_SPACE); // relâcher pour pouvoir sauter à nouveau
            return;
        }
        double feet = player.getBottom();
        double front = player.getX() + Player.WIDTH;
        double lookAhead = Math.max(22, Math.abs(player.getVelocityX()) * 0.1);
        boolean gap = !level.overlapsSolid(front + lookAhead, feet + 2, 4, 120);
        boolean wall = level.overlapsSolid(front + 2, feet - 28, lookAhead, 24);
        boolean threat = level.getEnemies().entitiesOf(Enemy.class)
                .anyMatch(e -> e.getX() + e.getWidth() > player.getX() && e.getX() - front < 90
                        && Math.abs(e.getCenterY() - (player.getY() + Player.HEIGHT / 2)) < 45);
        if (player.isOnGround() && (gap || wall || threat || isStuck(player))) {
            down(KeyEvent.VK_SPACE);
        }
        if (player.getAbilities().canShoot() && level.getEnemies().entitiesOf(Enemy.class)
                .anyMatch(e -> e.getX() > front && e.getX() - front < 330
                        && Math.abs(e.getCenterY() - (player.getY() + Player.HEIGHT / 2)) < 30)) {
            down(KeyEvent.VK_X);
            up(KeyEvent.VK_X);
        }
    }

    private boolean isStuck(Player player) {
        double now = game.getPlayTime();
        if (Double.isNaN(lastX) || Math.abs(player.getX() - lastX) > 2) {
            lastX = player.getX();
            lastProgressTime = now;
            return false;
        }
        if (now - lastProgressTime > STUCK_DELAY) {
            lastProgressTime = now;
            return true;
        }
        return false;
    }

    private void down(int key) {
        if (held.add(key)) {
            input().keyDown(key);
        }
    }

    private void up(int key) {
        if (held.remove(key)) {
            input().keyUp(key);
        }
    }

    void releaseAll() {
        for (Integer key : Set.copyOf(held)) {
            up(key);
        }
    }

    private Input input() {
        return game.getInput();
    }
}
