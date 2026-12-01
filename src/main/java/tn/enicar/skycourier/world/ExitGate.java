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

    public ExitGate(double x, double y) {
        super(x, y, WIDTH, HEIGHT);
    }

    @Override
    public void render(Graphics2D g, double time) {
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
}
