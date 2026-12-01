package tn.enicar.skycourier.world;

import java.awt.Graphics2D;
import java.util.List;
import java.util.stream.Stream;

/**
 * Composant du patron <b>Composite</b> : interface commune aux éléments simples du jeu
 * (feuilles : {@link Entity}) et aux groupes d'éléments (composites : {@link GameGroup}, {@link Level}).
 * <p>
 * Le moteur manipule un niveau entier, un groupe d'ennemis ou un ennemi seul de la même façon :
 * {@code update}, {@code render}, {@code entities}... L'approche est « transparente » (GoF) :
 * {@code add}/{@code remove} sont déclarées ici et refusées par les feuilles.
 */
public interface GameComponent {

    String getName();

    /** Fait évoluer le composant de {@code dt} secondes. */
    void update(double dt, World world);

    /** Dessine le composant (coordonnées monde, la caméra est appliquée par l'appelant). */
    void render(Graphics2D g, double time);

    /** Toutes les feuilles contenues (une feuille se renvoie elle-même). */
    Stream<Entity> entities();

    default void add(GameComponent child) {
        throw new UnsupportedOperationException(getName() + " est une feuille : add() impossible");
    }

    default void remove(GameComponent child) {
        throw new UnsupportedOperationException(getName() + " est une feuille : remove() impossible");
    }

    default List<GameComponent> getChildren() {
        return List.of();
    }

    /** Un composant mort est retiré de son parent au prochain {@link #prune()}. */
    default boolean isAlive() {
        return true;
    }

    /** Retire récursivement les composants morts. */
    default void prune() {
    }
}
