package tn.enicar.skycourier.logging;

import java.util.logging.Level;

/**
 * Catégories de traces du jeu.
 * <p>
 * Chaque catégorie est un niveau {@link java.util.logging.Level} personnalisé : son nom
 * apparaît tel quel dans le fichier de log, entre crochets ({@code [STATE]}, {@code [DECORATOR]}...).
 * Les valeurs sont supérieures à {@code INFO} pour ne jamais être filtrées.
 */
public final class LogCategory extends Level {

    /** Transitions d'états du jeu et du joueur. */
    public static final LogCategory STATE = new LogCategory("STATE", 810);
    /** Application et retrait des décorateurs (power-ups). */
    public static final LogCategory DECORATOR = new LogCategory("DECORATOR", 811);
    /** Création et destruction d'entités. */
    public static final LogCategory ENTITY = new LogCategory("ENTITY", 812);
    /** Collisions importantes. */
    public static final LogCategory COLLISION = new LogCategory("COLLISION", 813);
    /** Chargement et changement de niveau. */
    public static final LogCategory LEVEL = new LogCategory("LEVEL", 814);
    /** Changements de stratégie de déplacement des ennemis. */
    public static final LogCategory AI = new LogCategory("AI", 815);
    /** Erreurs inattendues. */
    public static final LogCategory ERROR = new LogCategory("ERROR", 1000);

    private LogCategory(String name, int value) {
        super(name, value);
    }
}
