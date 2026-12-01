package se.chalmers.team15.game.model;

import java.sql.Time;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class Model {
  private int MATCH_LENGTH = 5; // 3 min match length

  private final Physics physics = new Physics(rink, puck)

  private final Score score = new Score();
  private final Timer timer = new Timer(MATCH_LENGTH);

  private final Striker[] players = new Striker[2];
  private final movable[] objs = new movable[players.length + 1]; // 1 is number of pucks

  public Model() {
    players[0] = new Striker(new Position(1400, 415));
    players[1] = new Striker(new Position(200, 415));
    objs[0] = players[0];
    objs[1] = players[1];
    objs[2] = puck;
  }

  public Rink getRink() {
    return rink;
  }

  public Puck getPuck() {
    return puck;
  }

  public Score getScore() {
    return score;
  }

  public Striker getPlayer1() {
    return players[0];
  }

  public Striker getPlayer2() {
    return players[1];
  }

  /*
   * public void goalRight() {
   * score.addPlayer1();
   * }
   * 
   * public void goalLeft() {
   * score.addPlayer2();
   * }
   */

  public Timer getTimer() {
    return timer;
  }

  private Direction[] inputs = new Direction[2];

  public void setInput(float xVelocity, float yVelocity, int strikernr) {
    this.inputs[strikernr] = new Direction(xVelocity, yVelocity);
  }

  /** Advances the simulation by {@code dt} seconds. */
  public void update(float dt) {

    /* Timer */
    timer.update(dt);

    /* Movement */
    Physics.moveObjects(objs, dt);
    addInputs();

    /* Wall collision */
    Physics.wallCollision(objs);

    /* Check goals */
    checkGoals();

    /* Striker-Puck collision */
    Physics.hitPuck(players); // Should be player, not objs, because you only need to check player-puck
                              // collision, not puck-puck collision

    /* Friction */
    Physics.friction(objs);
  }

  private void addInputs() {
    for (int i = 0; i < players.length; i++) {
      Direction velocity = new Direction(
          players[i].getDirection().x() * players[i].getSpeed() + inputs[i].x(),
          players[i].getDirection().y() * players[i].getSpeed() + inputs[i].y());
      players[i].setSpeed(velocity.getMagnitudeAndNormalize());
      players[i].setDirection(velocity);
    }
  }

  private void checkGoals() {
    Rink.GoalSide goal = rink.checkGoal(
        puck.getPosition()); // use getPuck().getPosition() if you have no `puck` field
    if (goal == Rink.GoalSide.NONE)
      return;

    if (goal == Rink.GoalSide.LEFT)
      score.addPlayer2(); // right player scored
    else
      score.addPlayer1(); // left player scored

    puck.setPosition(new Position(rink.getCenterX(), rink.getCenterY()));
    puck.setSpeed(0);
  }

  public void startMatch() {
    /* Resets score */
    score.resetScore();

    final float centerY = rink.getCenterY();

    /* Resets puck */
    puck.setPosition(new Position(rink.getCenterX(), centerY));
    puck.setSpeed(0);
    // reset speed of strikers?

    /* Resets strikers with random pos */
    Random random = new Random();
    float y1 = centerY + random.nextInt(-50, 50);
    float y2 = centerY + random.nextInt(-50, 50);
    float quarter = rink.getWidth() / 4f;
    getPlayer1().setPosition(new Position(rink.getRight() - quarter, y1));
    getPlayer2().setPosition(new Position(rink.getLeft() + quarter, y2));

    /* Resets timer, and starts timer */
    timer.resetTimer();
    timer.startTimer();
  }

  public Winner getWinner() {
    if (score.getPlayer1Score() == score.getPlayer2Score()) {
      return Winner.DRAW;
    } else if (score.getPlayer1Score() > score.getPlayer2Score()) {
      return Winner.PLAYER1;
    }
    return Winner.PLAYER2;
  }
}
