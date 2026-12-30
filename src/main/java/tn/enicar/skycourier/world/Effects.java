package tn.enicar.skycourier.world;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

/**
 * Feuille décorative du Composite : particules (étincelles, poussière, débris), textes flottants
 * ({@code +100}) et tremblement de l'écran. Aucune collision et aucune trace dans le log :
 * ce ne sont pas des entités du jeu.
 */
public final class Effects implements GameComponent {

    private static final double GRAVITY = 700;
    private static final int MAX_PARTICLES = 400;
    /** Décalage maximal de l'écran (px) quand le tremblement est au maximum. */
    private static final double MAX_SHAKE = 8;
    private static final double SHAKE_DECAY = 1.8;
    private static final Color DUST = new Color(200, 205, 225);
    private static final Font POPUP = new Font(Font.SANS_SERIF, Font.BOLD, 13);

    /** Une particule immuable : chaque image en produit une nouvelle version. */
    private record Particle(double x, double y, double vx, double vy, double age, double life,
                            double size, double gravity, Color color, String text) {

        Particle step(double dt) {
            return new Particle(x + vx * dt, y + vy * dt, vx, vy + gravity * dt, age + dt, life,
                    size, gravity, color, text);
        }

        boolean alive() {
            return age < life;
        }
    }

    private final Random random = new Random(7);
    private List<Particle> particles = List.of();
    private double trauma;
    private double clock;

    /** Gerbe d'étincelles dans toutes les directions. */
    public void burst(double x, double y, Color color, int count, double speed) {
        List<Particle> added = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double v = speed * (0.35 + random.nextDouble() * 0.65);
            added.add(new Particle(x, y, Math.cos(angle) * v, Math.sin(angle) * v - speed * 0.3, 0,
                    0.35 + random.nextDouble() * 0.4, 2 + random.nextDouble() * 2.5, GRAVITY, color, null));
        }
        append(added);
    }

    /** Petit nuage de poussière aux pieds (saut, atterrissage). */
    public void dust(double x, double y, int count) {
        List<Particle> added = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double side = i % 2 == 0 ? 1 : -1;
            added.add(new Particle(x + side * 4, y - 2, side * (40 + random.nextDouble() * 70),
                    -20 - random.nextDouble() * 40, 0, 0.25 + random.nextDouble() * 0.2,
                    2 + random.nextDouble() * 2, 120, DUST, null));
        }
        append(added);
    }

    /** Texte qui monte et s'efface (score, nom du bonus). */
    public void popup(String text, double x, double y, Color color) {
        append(List.of(new Particle(x, y, 0, -55, 0, 0.9, 0, 0, color, text)));
    }

    /** Fait trembler l'écran ({@code amount} entre 0 et 1, cumulable). */
    public void shake(double amount) {
        trauma = Math.min(1, trauma + amount);
    }

    public double shakeX() {
        return trauma * trauma * MAX_SHAKE * Math.sin(clock * 61);
    }

    public double shakeY() {
        return trauma * trauma * MAX_SHAKE * Math.cos(clock * 47);
    }

    int particleCount() {
        return particles.size();
    }

    private void append(List<Particle> added) {
        List<Particle> all = Stream.concat(particles.stream(), added.stream()).toList();
        particles = all.size() > MAX_PARTICLES ? all.subList(all.size() - MAX_PARTICLES, all.size()) : all;
    }

    @Override
    public String getName() {
        return "Effects";
    }

    @Override
    public void update(double dt, World world) {
        clock += dt;
        trauma = Math.max(0, trauma - SHAKE_DECAY * dt);
        particles = particles.stream().map(p -> p.step(dt)).filter(Particle::alive).toList();
    }

    @Override
    public void render(Graphics2D g, double time) {
        for (Particle p : particles) {
            int alpha = (int) (255 * Math.max(0, 1 - p.age() / p.life()));
            Color c = p.color();
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
            if (p.text() != null) {
                g.setFont(POPUP);
                FontMetrics metrics = g.getFontMetrics();
                g.drawString(p.text(), (int) (p.x() - metrics.stringWidth(p.text()) / 2.0), (int) p.y());
            } else {
                int s = (int) Math.round(p.size());
                g.fillRect((int) (p.x() - s / 2.0), (int) (p.y() - s / 2.0), s, s);
            }
        }
    }

    @Override
    public Stream<Entity> entities() {
        return Stream.empty();
    }
}
