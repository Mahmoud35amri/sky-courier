package tn.enicar.skycourier.world;

/**
 * Ce qu'une stratégie de déplacement ({@code enemy.MovementStrategy}) a besoin de savoir d'un
 * objet pour le déplacer : sa boîte et un moyen de le bouger. Implémenté par les ennemis et par
 * les plates-formes mobiles, qui partagent ainsi les mêmes stratégies.
 */
public interface Mobile {

    double getX();

    double getY();

    double getWidth();

    double getHeight();

    default double getCenterX() {
        return getX() + getWidth() / 2;
    }

    default double getCenterY() {
        return getY() + getHeight() / 2;
    }

    void moveBy(double dx, double dy);
}
