package se.chalmers.team15.game.model;

import se.chalmers.team15.game.model.entities.Power;
import se.chalmers.team15.game.model.entities.Puck;
import se.chalmers.team15.game.model.entities.Striker;
import se.chalmers.team15.game.model.physics.Movable;
import se.chalmers.team15.game.model.physics.SpinHandler;
import se.chalmers.team15.game.model.entities.PowerUps.PowerUpManager;
import se.chalmers.team15.game.model.physics.CollisionHandler;
import se.chalmers.team15.game.model.physics.Vector;
import se.chalmers.team15.game.model.scoring.Score;
import se.chalmers.team15.game.model.state.GameState;
import se.chalmers.team15.game.model.state.PlayingState;

public class Model {
  private final int MATCH_LENGTH = 180; // 3 min match length

  private final CollisionHandler collisionhandler;
  private final SpinHandler spinHandler;
  private final Score score = new Score();
  private final Timer timer = new Timer(MATCH_LENGTH);

  private final Rink rink = new Rink(100, 50, 1600, 800, 80);
  private final Puck puck = new Puck(900, rink.getCenterY());
  private Power power;
  private final PowerUpManager PowerUpManager;

  private final Striker[] players = new Striker[2];

  /* Game starts in PlayingState */
  private GameState state = new PlayingState();

  public Model() {
    players[0] = new Striker(new Vector(1400, 415));
    players[1] = new Striker(new Vector(200, 415));
    Movable[] objs = new Movable[players.length + 1]; // 1 is number of pucks
    objs[0] = players[0];
    objs[1] = players[1];
    objs[2] = puck;
    spinHandler = new SpinHandler(objs);
    collisionhandler = new CollisionHandler(objs, puck, rink, spinHandler);
    PowerUpManager = new PowerUpManager(rink, players);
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

  public CollisionHandler getCollisionHandler() {
    return collisionhandler;
  }

  public SpinHandler getSpinHandler() {
    return spinHandler;
  }

  public Rink getRink() {
    return rink;
  }

  public Puck getPuck() {
    return puck;
  }

  public Power getPower() {
    return power;
  }

  public PowerUpManager getPowerUpManager() {
    return PowerUpManager;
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

    /* Game Loop */
    timer.update(dt);
    updatePlayers();
    collisionhandler.update(dt);
    PowerUpManager.update(dt, players);
    rink.checkGoals(puck, score);
  }

  private void updatePlayers() {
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

    score.resetScore();

    final float centerY = rink.getCenterY();
    final float centerX = rink.getCenterX();

    puck.reset(centerX, centerY);

    players[0].reset(1350, centerY);
    players[1].reset(450, centerY);

    PowerUpManager.reset();
    spinHandler.resetSpin();

    timer.resetTimer();
    timer.startTimer();
  }
}
