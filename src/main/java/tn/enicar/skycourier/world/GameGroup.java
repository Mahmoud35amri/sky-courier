package tn.enicar.skycourier.world;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Composite du patron <b>Composite</b> : un groupe nommé de composants (feuilles ou sous-groupes).
 * Chaque opération est simplement propagée aux enfants.
 * <p>
 * Exemples dans le jeu : « Terrain », « Enemies » &gt; « Ground patrol » / « Air squad », « Collectibles ».
 */
public class GameGroup implements GameComponent {

    private final String name;
    private final List<GameComponent> children = new ArrayList<>();

    public GameGroup(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void add(GameComponent child) {
        children.add(Objects.requireNonNull(child, "child"));
    }

    @Override
    public void remove(GameComponent child) {
        children.remove(child);
    }

    @Override
    public List<GameComponent> getChildren() {
        return List.copyOf(children);
    }

    @Override
    public void update(double dt, World world) {
        // Copie : un enfant peut faire apparaître une entité pendant la mise à jour.
        for (GameComponent child : List.copyOf(children)) {
            child.update(dt, world);
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        for (GameComponent child : children) {
            child.render(g, time);
        }
    }

    @Override
    public Stream<Entity> entities() {
        return children.stream().flatMap(GameComponent::entities);
    }

    @Override
    public void prune() {
        children.removeIf(child -> !child.isAlive());
        children.forEach(GameComponent::prune);
    }

    /** @return les feuilles vivantes du sous-arbre ayant le type demandé. */
    public <T extends Entity> Stream<T> entitiesOf(Class<T> type) {
        return entities().filter(Entity::isAlive).filter(type::isInstance).map(type::cast);
    }

    /** @return le nombre de feuilles vivantes du sous-arbre. */
    public long countAlive() {
        return entities().filter(Entity::isAlive).count();
    }
}
