package se.chalmers.team15.game.model.entities;

import java.util.Random;

import se.chalmers.team15.game.model.physics.Movable;
import se.chalmers.team15.game.model.physics.Vector;

/**
 * Striker
 */

public class Striker implements Movable {
  private Vector position;
  private Vector direction = new Vector(0, 0);
  private float speed = 0;
  private float weight = 1;
  private float maxSpeed = 1000f;

  private float RADIUS = 50;

  public Striker(Vector position) {
    this.position = position;
  }

  public void setPosition(Vector position) {
    this.position = position;
  }

  public void setDirection(Vector direction) {
    this.direction = direction;
  }

  public float getSpeed() {
    return speed;
  }

  public void setSpeed(float newSpeed) {
    speed = newSpeed;
  }

  public Vector getPosition() {
    return position;
  }

  public Vector getDirection() {
    return direction;
  }

  public float getWeight() {
    return weight;
  }

  public void setWeight(float newWeight) {
    weight = newWeight;
  }

  public float getRadius() {
    return RADIUS;
  }

  public void setRadius(float RADIUS) {
    this.RADIUS = RADIUS;
  }

  public float getMaxSpeed() {
    return maxSpeed;
  }

  public void setMaxSpeed(float newMaxSpeed) {
    maxSpeed = newMaxSpeed;
  }

  public void reset(float spawnPos, float centerY) {
    Random random = new Random();
    float offset = centerY + random.nextInt(-50, 50);

    setSpeed(0);
    setDirection(new Vector(0, 0));
    setPosition(new Vector(spawnPos, offset));
    setMaxSpeed(1000);
    setRadius(50);

  };
}
