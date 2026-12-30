package tn.enicar.skycourier.world;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/**
 * Feuille : balise de livraison qui termine le niveau.
 */
public class ExitGate extends Entity {

    public static final int WIDTH = 32;
    public static final int HEIGHT = 64;

    private static final Color FRAME = new Color(6, 214, 160);
    private static final Font LABEL = new Font(Font.SANS_SERIF, Font.BOLD, 10);

    private static final Color LOCKED = new Color(239, 71, 111);

    /** Entité qui garde la sortie (boss), ou {@code null}. */
    private Entity guard;

    public ExitGate(double x, double y) {
        super(x, y, WIDTH, HEIGHT);
    }

    /** La sortie reste verrouillée tant que {@code keeper} est en vie. */
    public void guardedBy(Entity keeper) {
        this.guard = keeper;
    }

    public boolean isLocked() {
        return guard != null && guard.isAlive();
    }

    @Override
    public void render(Graphics2D g, double time) {
        if (isLocked()) {
            renderLocked(g);
            return;
        }
        int alpha = (int) (90 + 60 * Math.sin(time * 4));
        g.setColor(new Color(6, 214, 160, alpha));
        g.fillRect((int) x + 4, (int) y + 4, WIDTH - 8, HEIGHT - 4);
        g.setColor(FRAME);
        g.setStroke(new BasicStroke(3f));
        g.drawRect((int) x + 2, (int) y + 2, WIDTH - 4, HEIGHT - 2);
        g.setStroke(new BasicStroke(1f));
        g.setFont(LABEL);
        g.drawString("EXIT", (int) x + 4, (int) y - 4);
    }

    /** Verrouillée : grille rouge et cadenas. */
    private void renderLocked(Graphics2D g) {
        g.setColor(new Color(LOCKED.getRed(), LOCKED.getGreen(), LOCKED.getBlue(), 50));
        g.fillRect((int) x + 4, (int) y + 4, WIDTH - 8, HEIGHT - 4);
        g.setColor(LOCKED);
        g.setStroke(new BasicStroke(3f));
        g.drawRect((int) x + 2, (int) y + 2, WIDTH - 4, HEIGHT - 2);
        g.setStroke(new BasicStroke(1f));
        for (int bar = (int) y + 12; bar < y + HEIGHT; bar += 12) {
            g.fillRect((int) x + 4, bar, WIDTH - 8, 2);
        }
        g.fillRoundRect((int) x + 10, (int) y + 26, 12, 10, 3, 3);
        g.drawArc((int) x + 11, (int) y + 19, 10, 12, 0, 180);
        g.setFont(LABEL);
        g.drawString("EXIT", (int) x + 4, (int) y - 4);
    }
}
