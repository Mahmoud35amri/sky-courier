package tn.enicar.skycourier.world;

/**
 * Plate-forme « traversable par-dessous » qui n'est pas dans la grille de tuiles : on s'y pose
 * en tombant dessus, on la traverse en sautant par-dessous. Le {@link Level} la propose au
 * joueur via {@link World#landingPlatform}.
 */
public abstract class DynamicPlatform extends Entity {

    /** Épaisseur visuelle d'une plate-forme dynamique (seul le dessus est solide). */
    public static final int THICKNESS = 14;

    protected DynamicPlatform(double x, double y, double width) {
        super(x, y, width, THICKNESS);
    }

    /** Peut-on s'y poser en ce moment ? (une plate-forme effondrée ne porte plus rien) */
    public abstract boolean isSolid();

    /** Déplacement horizontal pendant la dernière image (le joueur posé dessus est emporté). */
    public double getDeltaX() {
        return 0;
    }

    /** Déplacement vertical pendant la dernière image. */
    public double getDeltaY() {
        return 0;
    }

    /** Appelé à chaque image où le joueur se tient dessus. */
    public void stoodOn() {
    }
}
