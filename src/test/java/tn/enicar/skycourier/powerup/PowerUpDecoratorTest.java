package tn.enicar.skycourier.powerup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PowerUpDecoratorTest {

    @Test
    void decoratorsStackAndDelegate() {
        PlayerAbilities base = new BaseAbilities();
        PlayerAbilities boosted = new Blaster(new SpeedBoost(new SpeedBoost(base, 0), 0), 0);

        assertEquals("Courier + SpeedBoost + SpeedBoost + Blaster", boosted.describe());
        assertEquals(SpeedBoost.MULTIPLIER * SpeedBoost.MULTIPLIER, boosted.speedMultiplier(), 1e-9);
        assertTrue(boosted.canShoot());
        assertFalse(boosted.hasShield());
        assertEquals(3, boosted.activePowerUps().count());
    }

    @Test
    void decoratingNeverModifiesTheWrappedObject() {
        PlayerAbilities base = new BaseAbilities();
        new Shield(new SpeedBoost(base, 0), 0);

        assertEquals("Courier", base.describe());
        assertEquals(1.0, base.speedMultiplier());
        assertFalse(base.hasShield());
    }

    @Test
    void expiredDecoratorsAreRemovedOthersKept() {
        // SpeedBoost (6 s) appliqué à t=0, Shield (10 s) appliqué à t=1
        PlayerAbilities chain = new Shield(new SpeedBoost(new BaseAbilities(), 0), 1);

        PlayerAbilities atFive = chain.expire(5);
        assertSame(chain, atFive, "rien d'expiré : même objet");

        PlayerAbilities atSeven = chain.expire(7);
        assertEquals("Courier + Shield", atSeven.describe());
        assertEquals(1.0, atSeven.speedMultiplier());
        assertTrue(atSeven.hasShield());
        assertEquals("Courier + SpeedBoost + Shield", chain.describe(), "la chaîne d'origine est intacte");

        assertEquals("Courier", atSeven.expire(11).describe());
    }

    @Test
    void shieldAbsorbsOneHitAndOnlyItIsRemoved() {
        PlayerAbilities chain = new Blaster(new Shield(new SpeedBoost(new BaseAbilities(), 0), 0), 0);

        PlayerAbilities afterHit = chain.consumeShield();

        assertEquals("Courier + SpeedBoost + Blaster", afterHit.describe());
        assertFalse(afterHit.hasShield());
        assertTrue(afterHit.canShoot());
    }

    @Test
    void doubleJumpAddsAnAirJumpUntilItExpires() {
        PlayerAbilities chain = new DoubleJump(new SpeedBoost(new BaseAbilities(), 0), 0);

        assertEquals(0, new BaseAbilities().extraJumps());
        assertEquals(1, chain.extraJumps());
        assertEquals(SpeedBoost.MULTIPLIER, chain.speedMultiplier(), 1e-9, "délègue le reste");
        assertEquals(0, chain.expire(PowerUpType.DOUBLE_JUMP.getDuration() + 1).extraJumps());
    }

    @Test
    void typesCreateTheirDecorator() {
        for (PowerUpType type : PowerUpType.values()) {
            PowerUpDecorator decorator = type.wrap(new BaseAbilities(), 0);
            assertEquals(type, decorator.type());
            assertEquals(type.getDuration(), decorator.remaining(0));
            assertEquals(type, PowerUpType.fromSymbol(type.getSymbol()).orElseThrow());
        }
    }
}
