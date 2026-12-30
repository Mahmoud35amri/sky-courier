package tn.enicar.skycourier.powerup;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.stream.Stream;

/**
 * Composant du patron <b>Decorator</b> : les capacités du coursier.
 * <p>
 * {@link BaseAbilities} est le composant concret (aucun bonus) ; chaque power-up est un
 * {@link PowerUpDecorator} qui enveloppe les capacités existantes et en modifie une partie.
 * Les objets sont immuables : retirer un décorateur renvoie une nouvelle chaîne.
 */
public interface PlayerAbilities {

    /** Description de la chaîne, ex. {@code "Courier + SpeedBoost + Shield"}. */
    String describe();

    /** Multiplicateur appliqué à la vitesse de course. */
    double speedMultiplier();

    /** Le coursier peut-il tirer ? */
    boolean canShoot();

    /** Un bouclier peut-il absorber le prochain coup ? */
    boolean hasShield();

    /** Nombre de sauts supplémentaires autorisés en l'air (0 sans bonus). */
    int extraJumps();

    /** Effets visuels additionnels dessinés par-dessus le coursier. */
    void drawEffects(Graphics2D g, Rectangle2D body, int facing, double now);

    /** @return la chaîne sans les décorateurs expirés à l'instant {@code now}. */
    PlayerAbilities expire(double now);

    /** @return la chaîne sans le bouclier le plus externe (celui qui vient d'absorber un coup). */
    PlayerAbilities consumeShield();

    /** Décorateurs actifs, du plus ancien au plus récent (pour le HUD). */
    Stream<PowerUpDecorator> activePowerUps();
}
