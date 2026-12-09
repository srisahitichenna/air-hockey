package se.chalmers.team15.game.model.physics;

public interface Movable {

  // Getters
  public Vector getPosition();

  public void setPosition(Vector position);

  public Vector getDirection();

  public void setDirection(Vector direction);

  public float getRadius();

  public float getSpeed();

  public void setSpeed(float newspeed);

  public float getWeight();

  public void setWeight(float newWeight);

  public float getMaxSpeed();

  public void setMaxSpeed(float newMaxSpeed);

  public void reset(float x, float y);
}
