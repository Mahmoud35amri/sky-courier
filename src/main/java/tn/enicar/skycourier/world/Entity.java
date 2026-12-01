package tn.enicar.skycourier.world;

import java.awt.geom.Rectangle2D;
import java.util.stream.Stream;
import tn.enicar.skycourier.logging.GameLogger;

/**
 * Feuille du patron <b>Composite</b> : un objet du jeu positionné (ennemi, puce, projectile...).
 * <p>
 * Chaque entité reçoit un identifiant unique ({@code Crawler#3}) pour être suivie dans le log.
 * Sa destruction est tracée ; elle est ensuite retirée de son groupe par {@link GameGroup#prune()}.
 */
public abstract class Entity implements GameComponent {

    private static int nextId = 1;

    private final int id;
    protected double x;
    protected double y;
    protected final double width;
    protected final double height;
    private boolean alive = true;

    protected Entity(double x, double y, double width, double height) {
        this.id = nextId++;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override
    public String getName() {
        return getClass().getSimpleName() + "#" + id;
    }

    /** Par défaut une entité est immobile ; les entités animées redéfinissent cette méthode. */
    @Override
    public void update(double dt, World world) {
    }

    @Override
    public Stream<Entity> entities() {
        return Stream.of(this);
    }

    @Override
    public boolean isAlive() {
        return alive;
    }

    /** Détruit l'entité (une seule fois) et trace l'événement. */
    public void destroy(String reason) {
        if (!alive) {
            return;
        }
        alive = false;
        GameLogger.getInstance().entity("Destroyed " + getName() + " (" + reason + ")");
    }

    public Rectangle2D getBounds() {
        return new Rectangle2D.Double(x, y, width, height);
    }

    public boolean intersects(Rectangle2D other) {
        return getBounds().intersects(other);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getCenterX() {
        return x + width / 2;
    }

    public double getCenterY() {
        return y + height / 2;
    }

    /** Position arrondie au pixel, pour les traces : {@code (352, 266)}. */
    public String position() {
        return "(" + Math.round(x) + ", " + Math.round(y) + ")";
    }
}
