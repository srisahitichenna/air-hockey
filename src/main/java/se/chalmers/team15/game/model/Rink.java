package se.chalmers.team15.game.model;

import se.chalmers.team15.game.model.entities.Puck;
import se.chalmers.team15.game.model.physics.Vector;
import se.chalmers.team15.game.model.scoring.Score;

/**
 * Represents the air hockey rink.
 * Stores the rink's dimensions and corner radius, and provides methods
 * for calculating its boundaries and center.
 * Also handles goal detection and updates the score when a goal is made.
 */

public class Rink {
  private final float x;
  private final float y;
  private final float width;
  private final float height;
  private final float cornerRadius;
  private static final float GOAL_HALF_HEIGHT = 100f;

  public enum GoalSide {
    NONE,
    LEFT,
    RIGHT
  }

  public Rink(float x, float y, float width, float height, float cornerRadius) {
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
    this.cornerRadius = cornerRadius;
  }

  public float getWidth() {
    return width;
  }

  public float getHeight() {
    return height;
  }

  public float getCornerRadius() {
    return cornerRadius;
  }

  public float getGoalHalfHeight() {
    return GOAL_HALF_HEIGHT;
  }

  public float getLeft() {
    return x;
  }

  public float getRight() {
    return x + width;
  }

  public float getTop() {
    return y;
  }

  public float getBottom() {
    return y + height;
  }

  public float getCenterX() {
    return x + width / 2f;
  }

  public float getCenterY() {
    return y + height / 2f;
  }

  public GoalSide checkGoal(Vector puck) {
    if (Math.abs(puck.y() - getCenterY()) >= GOAL_HALF_HEIGHT)
      return GoalSide.NONE;

    if (puck.x() <= getLeft())
      return GoalSide.LEFT;
    if (puck.x() >= getRight())
      return GoalSide.RIGHT;
    return GoalSide.NONE;
  }

  public void checkGoals(Puck puck, Score score) {
    GoalSide goal = checkGoal(puck.getPosition());
    if (goal == GoalSide.NONE)
      return;

    if (goal == GoalSide.LEFT)
      score.increasePlayer2Score(); // right player scored
    else
      score.increasePlayer1Score(); // left player scored

    puck.setPosition(new Vector(getCenterX(), getCenterY()));
    puck.setSpeed(0);
  }
}
