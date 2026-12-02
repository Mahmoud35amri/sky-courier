package tn.enicar.skycourier.powerup;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Objects;
import tn.enicar.skycourier.world.Entity;

/**
 * Feuille du Composite : capsule posée dans le niveau. Ramassée, elle applique son
 * décorateur au coursier.
 */
public class PowerUpItem extends Entity {

    public static final int SIZE = 22;

    private static final Color ICON = new Color(11, 16, 38);

    private final PowerUpType type;

    public PowerUpItem(double x, double y, PowerUpType type) {
        super(x, y, SIZE, SIZE);
        this.type = Objects.requireNonNull(type, "type");
    }

    public PowerUpType getType() {
        return type;
    }

    @Override
    public void render(Graphics2D g, double time) {
        int ix = (int) x;
        int iy = (int) (y + Math.sin(time * 4 + x) * 3);
        Color c = type.getColor();
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 70));
        g.fillOval(ix - 5, iy - 5, SIZE + 10, SIZE + 10);
        g.setColor(c);
        g.fillRoundRect(ix, iy, SIZE, SIZE, 8, 8);
        g.setColor(ICON);
        g.setStroke(new BasicStroke(2f));
        switch (type) {
            case SPEED_BOOST -> {
                g.drawPolyline(new int[] {ix + 5, ix + 10, ix + 5}, new int[] {iy + 5, iy + 11, iy + 17}, 3);
                g.drawPolyline(new int[] {ix + 11, ix + 16, ix + 11}, new int[] {iy + 5, iy + 11, iy + 17}, 3);
            }
            case SHIELD -> g.drawOval(ix + 5, iy + 5, SIZE - 10, SIZE - 10);
            case BLASTER -> {
                g.fillRect(ix + 4, iy + 8, 14, 5);
                g.fillRect(ix + 6, iy + 12, 4, 6);
            }
            case DOUBLE_JUMP -> {
                g.drawPolyline(new int[] {ix + 5, ix + 11, ix + 17}, new int[] {iy + 10, iy + 4, iy + 10}, 3);
                g.drawPolyline(new int[] {ix + 5, ix + 11, ix + 17}, new int[] {iy + 17, iy + 11, iy + 17}, 3);
            }
        }
        g.setStroke(new BasicStroke(1f));
    }
}
