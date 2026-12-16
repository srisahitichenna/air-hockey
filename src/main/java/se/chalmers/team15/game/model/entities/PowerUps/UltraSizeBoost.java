package se.chalmers.team15.game.model.entities.PowerUps;

import se.chalmers.team15.game.model.entities.Striker;

/**
 * Power-up that significantly increases a striker's radius when activated.
 * Stores the striker's original radius so it can be restored
 * when the power-up is deactivated.
 */

public class UltraSizeBoost implements PowerUp {

  private float originalRadius;
  private float originalWeight;

  @Override
  public void activate(Striker player) {
    originalRadius = player.getRadius();
    originalWeight = player.getWeight();
    player.setRadius(originalRadius + 30);
    player.setWeight(originalWeight - 0.006f);
  }

  @Override
  public void deactivate(Striker player) {
    player.setRadius(originalRadius);
    player.setWeight(originalWeight);
  }
}
