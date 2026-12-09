package se.chalmers.team15.game.model.entities.PowerUps;

import se.chalmers.team15.game.model.entities.Striker;

public class SpeedBoost implements PowerUp {

    private float originalMaxSpeed;

    @Override
    public void activate(Striker player) {
        originalMaxSpeed = player.getMaxSpeed();
        player.setMaxSpeed(originalMaxSpeed + 1000);
    }

    @Override
    public void deactivate(Striker player) {
        player.setMaxSpeed(originalMaxSpeed);
    }
}
