package se.chalmers.team15.game.model.entities;

import se.chalmers.team15.game.model.physics.Movable;
import se.chalmers.team15.game.model.physics.Vector;

/**
 * Represents the puck in the air hockey game.
 * The puck has a position, direction, speed, weight and maximum speed.
 * It implements Movable, allowing it to move according to its direction and
 * speed.
 * The puck can also be reset to a specified position.
 */

public class Puck implements Movable {
  // Variables
  private Vector position;
  private Vector direction = new Vector(0, 0);
  private float speed = 0;
  private float weight = 0.997f;
  private float maxSpeed = 1000f;

  private static final float RADIUS = 30;

  // Making the puck
  public Puck(float xPos, float yPos) {
    this.position = new Vector(xPos, yPos);
  }

  // Getters
  public Vector getPosition() {
    return position;
  }

  public void setPosition(Vector position) {
    this.position = position;
  }

  public Vector getDirection() {
    return direction;
  }

  public void setDirection(Vector direction) {
    this.direction = direction;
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

  public float getSpeed() {
    return speed;
  }

  public void setSpeed(float newSpeed) {
    speed = newSpeed;
  }

  public float getMaxSpeed() {
    return maxSpeed;
  }

  public void setMaxSpeed(float newMaxSpeed) {
    maxSpeed = newMaxSpeed;
  }

  public void reset(float x, float y) {
    setSpeed(0);
    setDirection(new Vector(0, 0));
    setPosition(new Vector(x, y));
  };
}
