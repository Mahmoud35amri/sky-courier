package tn.enicar.skycourier.world;

import java.awt.Color;
import java.util.Objects;
import java.util.function.Supplier;
import tn.enicar.skycourier.event.GameEvent;
import tn.enicar.skycourier.event.GameEventListener;

/**
 * Observateur : traduit les événements de jeu en particules, textes flottants et tremblements
 * dans les {@link Effects} du niveau courant.
 */
public final class EffectsListener implements GameEventListener {

    private static final Color CHIP_SPARK = new Color(76, 201, 240);
    private static final Color DEBRIS = new Color(220, 225, 240);
    private static final Color BLAST = new Color(255, 190, 60);
    private static final Color SCORE_TEXT = new Color(255, 236, 160);
    private static final Color DEATH_SPARKS = new Color(255, 159, 28);
    private static final Color SHIELD_SPARKS = new Color(76, 201, 240);
    private static final Color CHECKPOINT_SPARKS = new Color(6, 214, 160);
    private static final Color BOSS_SPARKS = new Color(239, 71, 111);
    private static final Color SLAM_DUST = new Color(200, 205, 225);
    private static final double POPUP_RISE = 10;

    private final Supplier<Effects> currentEffects;

    /** @param currentEffects effets du niveau en cours ({@code null} hors partie) */
    public EffectsListener(Supplier<Effects> currentEffects) {
        this.currentEffects = Objects.requireNonNull(currentEffects, "currentEffects");
    }

    @Override
    public void onEvent(GameEvent e) {
        Effects fx = currentEffects.get();
        if (fx == null) {
            return;
        }
        double x = e.x();
        double y = e.y();
        switch (e.type()) {
            case PLAYER_JUMPED -> fx.dust(x, y, 4);
            case PLAYER_LANDED -> fx.dust(x, y, 8);
            case CHIP_COLLECTED -> {
                fx.burst(x, y, CHIP_SPARK, 10, 150);
                fx.popup("+" + e.points(), x, y - POPUP_RISE, SCORE_TEXT);
            }
            case POWER_UP_TAKEN -> {
                Color tint = e.tint() != null ? e.tint() : SCORE_TEXT;
                fx.burst(x, y, tint, 20, 200);
                fx.popup(e.label(), x, y - POPUP_RISE, tint);
            }
            case ENEMY_STOMPED -> {
                fx.burst(x, y, DEBRIS, 14, 200);
                fx.popup("+" + e.points(), x, y - POPUP_RISE, SCORE_TEXT);
                fx.shake(0.2);
            }
            case ENEMY_SHOT -> {
                fx.burst(x, y, BLAST, 18, 260);
                fx.popup("+" + e.points(), x, y - POPUP_RISE, SCORE_TEXT);
                fx.shake(0.25);
            }
            case SHIELD_ABSORBED -> {
                fx.burst(x, y, SHIELD_SPARKS, 12, 180);
                fx.shake(0.3);
            }
            case PLAYER_DIED -> {
                fx.burst(x, y, DEATH_SPARKS, 28, 300);
                fx.shake(0.7);
            }
            case CHECKPOINT_REACHED -> {
                fx.burst(x, y, CHECKPOINT_SPARKS, 16, 180);
                fx.popup("POINT DE PASSAGE", x, y - POPUP_RISE, CHECKPOINT_SPARKS);
            }
            case BOSS_SLAM -> {
                fx.dust(x - 30, y, 10);
                fx.dust(x + 30, y, 10);
                fx.shake(0.6);
            }
            case BOSS_HIT -> {
                fx.burst(x, y, BOSS_SPARKS, 24, 260);
                fx.popup("+" + e.points(), x, y - POPUP_RISE, SCORE_TEXT);
                fx.shake(0.45);
            }
            case BOSS_DEFEATED -> {
                fx.burst(x, y, BOSS_SPARKS, 40, 340);
                fx.burst(x, y, BLAST, 40, 280);
                fx.burst(x, y, SLAM_DUST, 20, 200);
                fx.popup("+" + e.points(), x, y - POPUP_RISE, SCORE_TEXT);
                fx.shake(1.0);
            }
            case EXIT_OPENED -> {
                fx.burst(x, y, CHECKPOINT_SPARKS, 20, 160);
                fx.popup("SORTIE OUVERTE", x, y - POPUP_RISE, CHECKPOINT_SPARKS);
            }
            default -> {
                // SHOT_FIRED, LEVEL_COMPLETED : aucun effet visuel
            }
        }
    }
}
