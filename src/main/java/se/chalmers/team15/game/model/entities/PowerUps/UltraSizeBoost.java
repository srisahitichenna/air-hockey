package se.chalmers.team15.game.model.entities.PowerUps;

import se.chalmers.team15.game.model.entities.Striker;

/**
 * UltraSizeBoost
 */

public class UltraSizeBoost implements PowerUp {

  private float originalRadius;

  @Override
  public void activate(Striker player) {
    originalRadius = player.getRadius();
    player.setRadius(originalRadius + 30);
  }

  @Override
  public void deactivate(Striker player) {
    player.setRadius(originalRadius);
  }
}
