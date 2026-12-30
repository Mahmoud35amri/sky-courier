package tn.enicar.skycourier.powerup;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.stream.Stream;

/**
 * Composant concret du patron <b>Decorator</b> : le coursier sans aucun bonus.
 */
public final class BaseAbilities implements PlayerAbilities {

    @Override
    public String describe() {
        return "Courier";
    }

    @Override
    public double speedMultiplier() {
        return 1.0;
    }

    @Override
    public boolean canShoot() {
        return false;
    }

    @Override
    public boolean hasShield() {
        return false;
    }

    @Override
    public int extraJumps() {
        return 0;
    }

    @Override
    public void drawEffects(Graphics2D g, Rectangle2D body, int facing, double now) {
        // aucun effet visuel de base
    }

    @Override
    public PlayerAbilities expire(double now) {
        return this;
    }

    @Override
    public PlayerAbilities consumeShield() {
        return this;
    }

    @Override
    public Stream<PowerUpDecorator> activePowerUps() {
        return Stream.empty();
    }
}
