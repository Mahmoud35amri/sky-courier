package tn.enicar.skycourier.powerup;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;
import tn.enicar.skycourier.logging.GameLogger;

/**
 * Décorateur abstrait du patron <b>Decorator</b>.
 * <p>
 * Il <i>est</i> des {@link PlayerAbilities} et <i>possède</i> des {@link PlayerAbilities}
 * ({@link #wrapped}) : par défaut chaque méthode délègue à l'objet enveloppé ; les décorateurs
 * concrets redéfinissent uniquement ce qu'ils modifient. Chaque power-up est temporaire :
 * {@link #expire(double)} le retire de la chaîne (et le trace) une fois sa durée écoulée.
 */
public abstract class PowerUpDecorator implements PlayerAbilities {

    protected final PlayerAbilities wrapped;
    private final double appliedAt;

    protected PowerUpDecorator(PlayerAbilities wrapped, double appliedAt) {
        this.wrapped = Objects.requireNonNull(wrapped, "wrapped");
        this.appliedAt = appliedAt;
    }

    /** Type de power-up représenté (durée, couleur, symbole). */
    public abstract PowerUpType type();

    /** Recrée ce décorateur autour d'une autre chaîne, en gardant son heure d'application. */
    protected abstract PowerUpDecorator rewrap(PlayerAbilities inner);

    /** Nom affiché dans les traces : le nom de la classe ({@code SpeedBoost}, {@code Shield}...). */
    public String label() {
        return getClass().getSimpleName();
    }

    public double duration() {
        return type().getDuration();
    }

    public double getAppliedAt() {
        return appliedAt;
    }

    public double remaining(double now) {
        return Math.max(0, appliedAt + duration() - now);
    }

    @Override
    public String describe() {
        return wrapped.describe() + " + " + label();
    }

    @Override
    public double speedMultiplier() {
        return wrapped.speedMultiplier();
    }

    @Override
    public boolean canShoot() {
        return wrapped.canShoot();
    }

    @Override
    public boolean hasShield() {
        return wrapped.hasShield();
    }

    @Override
    public int extraJumps() {
        return wrapped.extraJumps();
    }

    @Override
    public void drawEffects(Graphics2D g, Rectangle2D body, int facing, double now) {
        wrapped.drawEffects(g, body, facing, now);
    }

    @Override
    public PlayerAbilities expire(double now) {
        PlayerAbilities inner = wrapped.expire(now);
        if (remaining(now) <= 0) {
            GameLogger.getInstance().decorator(
                    label() + " removed from Player (expired after " + seconds(duration()) + ")");
            return inner;
        }
        return inner == wrapped ? this : rewrap(inner);
    }

    @Override
    public PlayerAbilities consumeShield() {
        PlayerAbilities inner = wrapped.consumeShield();
        return inner == wrapped ? this : rewrap(inner);
    }

    @Override
    public Stream<PowerUpDecorator> activePowerUps() {
        return Stream.concat(wrapped.activePowerUps(), Stream.of(this));
    }

    /** Formate une durée pour les traces : {@code 6.0s}. */
    public static String seconds(double value) {
        return String.format(Locale.ROOT, "%.1fs", value);
    }
}
