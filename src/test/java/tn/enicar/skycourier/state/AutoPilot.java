package tn.enicar.skycourier.state;

import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Optional;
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
 * Face à un boss : s'écarter tant qu'il vise ou plonge, puis lui sauter dessus quand il est assommé.
 */
final class AutoPilot {

    private static final double STUCK_DELAY = 1.5;
    /** Distance horizontale (px) à partir de laquelle le pilote engage le combat contre un boss. */
    private static final double BOSS_RANGE = 480;
    /** S'écarter du boss tant qu'il est plus proche que cela (px). */
    private static final double DODGE_DISTANCE = 130;
    /** Sauter sur le boss assommé à partir de cette distance (px). */
    private static final double POUNCE_DISTANCE = 90;

    private final Game game;
    private final Set<Integer> held = new HashSet<>();
    private double lastX = Double.NaN;
    private double lastProgressTime;
    private int lastDirection = 1;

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
        Optional<Enemy> boss = level.getEnemies().entitiesOf(Enemy.class)
                .filter(Enemy::isBoss)
                .filter(b -> Math.abs(b.getCenterX() - player.getCenterX()) < BOSS_RANGE)
                .findFirst();
        int direction = boss.map(b -> bossDirection(player, level, b)).orElse(1);
        if (direction == 0 && !player.isOnGround()) {
            direction = lastDirection; // jamais lâcher la direction en plein saut
        }
        if (direction != 0) {
            lastDirection = direction;
        }
        steer(direction);
        if (player.isOnGround() && held.contains(KeyEvent.VK_SPACE)) {
            up(KeyEvent.VK_SPACE); // relâcher pour pouvoir sauter à nouveau
            return;
        }
        boolean jump = direction != 0 && obstacleAhead(player, level, direction);
        if (boss.isPresent()) {
            jump |= shouldPounce(player, boss.get());
        } else {
            jump |= threatAhead(player, level) || isStuck(player);
        }
        if (player.isOnGround() && jump) {
            down(KeyEvent.VK_SPACE);
        }
        double front = player.getX() + Player.WIDTH;
        if (player.getAbilities().canShoot() && level.getEnemies().entitiesOf(Enemy.class)
                .anyMatch(e -> e.isVulnerable() && e.getX() > front && e.getX() - front < 330
                        && Math.abs(e.getCenterY() - (player.getY() + Player.HEIGHT / 2)) < 30)) {
            down(KeyEvent.VK_X);
            up(KeyEvent.VK_X);
        }
    }

    /** Assommé : foncer dessus ; sinon s'écarter s'il est trop près, ou attendre. */
    private static int bossDirection(Player player, Level level, Enemy boss) {
        double dx = boss.getCenterX() - player.getCenterX();
        if (boss.isVulnerable()) {
            return Math.abs(dx) < 4 ? 0 : (int) Math.signum(dx);
        }
        if (Math.abs(dx) >= DODGE_DISTANCE) {
            return 0;
        }
        int away = dx > 0 ? -1 : 1;
        return groundAhead(player, level, away) ? away : -away; // acculé : passer sous lui
    }

    private static boolean shouldPounce(Player player, Enemy boss) {
        return boss.isVulnerable() && Math.abs(boss.getCenterX() - player.getCenterX()) < POUNCE_DISTANCE;
    }

    private static boolean obstacleAhead(Player player, Level level, int direction) {
        double feet = player.getBottom();
        double lookAhead = Math.max(22, Math.abs(player.getVelocityX()) * 0.1);
        double front = direction > 0 ? player.getX() + Player.WIDTH : player.getX();
        boolean gap = !groundAhead(player, level, direction);
        boolean wall = direction > 0
                ? level.overlapsSolid(front + 2, feet - 28, lookAhead, 24)
                : level.overlapsSolid(front - 2 - lookAhead, feet - 28, lookAhead, 24);
        return gap || wall;
    }

    private static boolean groundAhead(Player player, Level level, int direction) {
        double lookAhead = Math.max(22, Math.abs(player.getVelocityX()) * 0.1);
        double probe = direction > 0 ? player.getX() + Player.WIDTH + lookAhead : player.getX() - lookAhead - 4;
        return level.overlapsSolid(probe, player.getBottom() + 2, 4, 120);
    }

    private static boolean threatAhead(Player player, Level level) {
        double front = player.getX() + Player.WIDTH;
        return level.getEnemies().entitiesOf(Enemy.class)
                .anyMatch(e -> e.getX() + e.getWidth() > player.getX() && e.getX() - front < 90
                        && Math.abs(e.getCenterY() - (player.getY() + Player.HEIGHT / 2)) < 45);
    }

    private void steer(int direction) {
        if (direction > 0) {
            up(KeyEvent.VK_LEFT);
            down(KeyEvent.VK_RIGHT);
        } else if (direction < 0) {
            up(KeyEvent.VK_RIGHT);
            down(KeyEvent.VK_LEFT);
        } else {
            up(KeyEvent.VK_LEFT);
            up(KeyEvent.VK_RIGHT);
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
