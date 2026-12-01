package tn.enicar.skycourier.world;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Feuille : une portion de toit ou une passerelle. Purement visuelle — les collisions
 * utilisent la grille de tuiles du {@link Level}, construite à partir de la même carte.
 */
public class Platform extends Entity {

    /** Apparence de la plate-forme. */
    public enum Style { ROOFTOP, GIRDER }

    private static final Color ROOF_FILL = new Color(31, 36, 64);
    private static final Color ROOF_EDGE = new Color(76, 201, 240);
    private static final Color ROOF_WINDOW = new Color(255, 209, 102, 70);
    private static final Color GIRDER_FILL = new Color(58, 63, 92);
    private static final Color GIRDER_EDGE = new Color(255, 190, 11);
    private static final Color GIRDER_RIVET = new Color(26, 28, 44);

    private final Style style;

    public Platform(double x, double y, double width, double height, Style style) {
        super(x, y, width, height);
        this.style = style;
    }

    public Style getStyle() {
        return style;
    }

    @Override
    public void render(Graphics2D g, double time) {
        int ix = (int) x;
        int iy = (int) y;
        int w = (int) width;
        int h = (int) height;
        if (style == Style.ROOFTOP) {
            g.setColor(ROOF_FILL);
            g.fillRect(ix, iy, w, h);
            g.setColor(ROOF_WINDOW);
            for (int wx = ix + 6; wx < ix + w - 8; wx += 16) {
                for (int wy = iy + 12; wy < iy + h - 6; wy += 16) {
                    g.fillRect(wx, wy, 6, 8);
                }
            }
            g.setColor(ROOF_EDGE);
            g.fillRect(ix, iy, w, 3);
        } else {
            g.setColor(GIRDER_FILL);
            g.fillRect(ix, iy, w, h);
            g.setColor(GIRDER_EDGE);
            g.fillRect(ix, iy, w, 4);
            g.setColor(GIRDER_RIVET);
            for (int rx = ix + 8; rx < ix + w; rx += 16) {
                g.fillOval(rx - 2, iy + h / 2, 4, 4);
            }
        }
    }
}
