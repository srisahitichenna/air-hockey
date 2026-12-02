package se.chalmers.team15.game.model;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Random;

public class Model {
  private final int MATCH_LENGTH = 180; // 3 min match length

  private float Friktionskoefficient = 0.99f;
  private final Physics physics = new Physics();

  private final Score score = new Score();
  private final Timer timer = new Timer(MATCH_LENGTH);

  private final Striker[] players = new Striker[2];
  private final movable[] objs = new movable[players.length + 1]; // 1 is number of pucks
  
  private Position[] stationarycoords = new Position[4];
  private float[] stationaryverticalwalls = new float[3];
  private float[] stationaryhorizontalwalls = new float[2];

  public Model() {
    players[0] = new Striker(new Position(1400, 415));
    players[1] = new Striker(new Position(200, 415));
    objs[0] = players[0];
    objs[1] = players[1];
    objs[2] = physics.puck;
    stationarycoords[0] = new Position(100, 350);// left top goal corner
    stationarycoords[1] = new Position(100, 550);// left bottom goal corner
    stationarycoords[2] = new Position(1700, 350);// right top goal corner
    stationarycoords[3] = new Position(1700, 550);// right bottom goal corner
    stationaryverticalwalls[0] = 100;// leftwall
    stationaryverticalwalls[1] = 900;// middlewall
    stationaryverticalwalls[2] = 1700;// rightwall
    stationaryhorizontalwalls[0] = 50;// topwall
    stationaryhorizontalwalls[1] = 850;// bottomwall
  }

  public Rink getRink() {
    return physics.rink;
  }

  public Puck getPuck() {
    return physics.puck;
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
    //physics.moveObjects(objs, dt);
    addInputs();
    accurateCollisionsAndMovementWithFriction(dt);
    /* Wall collision */
    //physics.wallCollision(objs, players[0], players[1]);
  
    /* Check goals */
    physics.rink.checkGoals(physics.puck, score);

    /* Striker-Puck collision */
    physics.hitPuck(
        players); // Should be player, not objs, because you only need to check player-puck
    // collision, not puck-puck collision

    /* Friction */
    //physics.friction(objs);

    // put small invisible "striker" on all sharp corners to bounce against
  }

  private void addInputs() {
    for (int i = 0; i < players.length; i++) {
      float dirX = players[i].getDirection().x();
      float dirY = players[i].getDirection().y();
      float speed = players[i].getSpeed();
      Direction velocity = new Direction(dirX * speed + inputs[i].x(), dirY * speed + inputs[i].y());
      players[i].setSpeed(velocity.getMagnitudeAndNormalize());
      players[i].setDirection(velocity);
    }
  }

  public void startMatch() {
    /* Resets score */
    score.resetScore();

    final float centerY = physics.rink.getCenterY();

    /* Resets puck */
    physics.puck.setPosition(new Position(physics.rink.getCenterX(), centerY));
    physics.puck.setSpeed(0);
    // reset speed of strikers?

    /* Resets strikers with random pos */
    Random random = new Random();
    float y1 = centerY + random.nextInt(-50, 50);
    float y2 = centerY + random.nextInt(-50, 50);
    float quarter = physics.rink.getWidth() / 4f;
    getPlayer1().setPosition(new Position(physics.rink.getRight() - quarter, y1));
    getPlayer2().setPosition(new Position(physics.rink.getLeft() + quarter, y2));

    /* Resets timer, and starts timer */
    timer.resetTimer();
    timer.startTimer();
  }
  
}
