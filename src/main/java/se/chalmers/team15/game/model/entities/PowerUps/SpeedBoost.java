package se.chalmers.team15.game.model.entities.PowerUps;

import se.chalmers.team15.game.model.entities.Striker;

/**
 * Power-up that increases a striker's maximum speed when activated.
 * Stores the striker's original maximum speed so it can be restored
 * when the power-up is deactivated.
 */

public class SpeedBoost implements PowerUp {

    private float originalMaxSpeed;

    @Override
    public void activate(Striker player) {
        originalMaxSpeed = player.getMaxSpeed();
        player.setMaxSpeed(originalMaxSpeed + 200);
    }

    @Override
    public void deactivate(Striker player) {
        player.setMaxSpeed(originalMaxSpeed);
    }
}
