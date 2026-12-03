package se.chalmers.team15.game.model;

import java.util.Random;
import se.chalmers.team15.game.model.StatePattern.GameState;
import se.chalmers.team15.game.model.StatePattern.PlayingState;

public class Model {
  private final int MATCH_LENGTH = 180; // 3 min match length

  private final Physics physics;
  private final Score score = new Score();
  private final Timer timer = new Timer(MATCH_LENGTH);

  private final Striker[] players = new Striker[2];

  /* Game starts in PlayingState */
  private GameState state = new PlayingState();

  public Model() {
    players[0] = new Striker(new Vector(1400, 415));
    players[1] = new Striker(new Vector(200, 415));
    physics = new Physics(this);
  }

  public GameState getState() {
    return state;
  }

  public void setState(GameState state) {
    this.state = state;
  }

  public void updateFrame(float dt) {
    state.updateFrame(this, dt);
  }

  public void requestRestart() {
    state.restartRequested(this);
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

  public Striker[] getPlayers() {
    return players;
  }

  public Striker getPlayer2() {
    return players[1];
  }

  public Timer getTimer() {
    return timer;
  }

  private Vector[] inputs = new Vector[2];

  public void setInput(float xVelocity, float yVelocity, int strikernr) {
    this.inputs[strikernr] = new Vector(xVelocity, yVelocity);
  }

  /** Advances the simulation by {@code dt} seconds. */
  public void update(float dt) {
    /* Timer */
    timer.update(dt);
    /* Inputs */
    addInputs(); // V: I don't understand the naming here. Have you defined what an "input" is?
    // Seems to me that this method is really `updatePlayers`.
    /* Physics */
    physics.accurateCollisionsAndMovementWithFriction(dt);
    /* Check goals */
    // V: breaks Law of Demeter
    physics.rink.checkGoals(physics.puck, score);
  }

  private void addInputs() {
    for (int i = 0; i < players.length; i++) {
      float dirX = players[i].getDirection().x();
      float dirY = players[i].getDirection().y();
      float speed = players[i].getSpeed();
      Vector velocity = new Vector(dirX * speed + inputs[i].x(), dirY * speed + inputs[i].y());
      players[i].setSpeed(velocity.getMagnitudeAndNormalize());
      players[i].setDirection(velocity);
    }
  }

  public void startMatch() {

    /* Resets score */
    score.resetScore();

    final float centerY = physics.rink.getCenterY(); // V: breaking Law of Demeter again

    /* Resets puck */
    // V: If you had a `resetPuck` method, you wouldn't even need the comment! That
    // is something you
    // should generally strive for, writing methods with descriptive enough names so
    // that you don't
    // need comments. Comments should explain **why** something is being done, not
    // what is done.
    // V: breaking Law of Demeter again, I'll stop mentioning it from now on..
    physics.puck.setPosition(new Vector(physics.rink.getCenterX(), centerY));
    physics.puck.setSpeed(0);
    // reset speed of strikers?

    /* Resets strikers with random pos */
    // V: should also be a method. This is what we mean by "functional
    // decomposition".
    Random random = new Random();
    float y1 = centerY + random.nextInt(-50, 50);
    float y2 = centerY + random.nextInt(-50, 50);
    float quarter = physics.rink.getWidth() / 4f;
    getPlayer1().setPosition(new Vector(physics.rink.getRight() - quarter, y1));
    getPlayer2().setPosition(new Vector(physics.rink.getLeft() + quarter, y2));

    /* Resets timer, and starts timer */
    timer.resetTimer();
    timer.startTimer();
  }
}
