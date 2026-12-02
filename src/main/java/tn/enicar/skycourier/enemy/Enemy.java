package tn.enicar.skycourier.enemy;

import java.util.Objects;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.world.Entity;
import tn.enicar.skycourier.world.Mobile;
import tn.enicar.skycourier.world.World;

/**
 * Ennemi : feuille du Composite et contexte du patron <b>Strategy</b>.
 * Le déplacement est entièrement délégué à la {@link MovementStrategy} courante.
 */
public abstract class Enemy extends Entity implements Mobile {

    private MovementStrategy strategy;
    private int facing = -1;

    protected Enemy(double x, double y, double width, double height, MovementStrategy strategy) {
        super(x, y, width, height);
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    @Override
    public void update(double dt, World world) {
        think(world);
        strategy.move(this, world, dt);
    }

    /** Point d'extension : un ennemi peut changer de stratégie selon la situation. */
    protected void think(World world) {
    }

    /** Remplace la stratégie à chaud et trace le changement. */
    public final void setStrategy(MovementStrategy next, String reason) {
        GameLogger.getInstance().ai(getName() + " strategy: " + strategy.name() + " -> " + next.name()
                + " (" + reason + ")");
        strategy = Objects.requireNonNull(next, "next");
    }

    public MovementStrategy getStrategy() {
        return strategy;
    }

    /** Utilisé par les stratégies pour déplacer l'ennemi. */
    @Override
    public void moveBy(double dx, double dy) {
        x += dx;
        y += dy;
        if (dx != 0) {
            facing = dx > 0 ? 1 : -1;
        }
    }

    public int getFacing() {
        return facing;
    }

    /** Peut-on éliminer cet ennemi en lui sautant dessus ? */
    public abstract boolean isStompable();

    /**
     * Coup reçu (écrasement ou tir). Par défaut l'ennemi est détruit ; un boss peut encaisser.
     *
     * @return vrai si ce coup le détruit
     */
    public boolean takeHit(String cause) {
        destroy(cause);
        return true;
    }

    /** Un tir peut-il le toucher en ce moment ? (sinon il est dévié) */
    public boolean isVulnerable() {
        return true;
    }

    /** Son contact blesse-t-il le coursier en ce moment ? */
    public boolean isHarmful() {
        return true;
    }

    /** Est-ce un boss (barre de vie, événements dédiés) ? */
    public boolean isBoss() {
        return false;
    }

    /** Points gagnés en éliminant cet ennemi. */
    public abstract int getScoreValue();
}
