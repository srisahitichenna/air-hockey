package se.chalmers.team15.game.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import se.chalmers.team15.game.model.entities.Power;
import se.chalmers.team15.game.model.entities.PowerUps.PowerUpFactory;
import se.chalmers.team15.game.model.entities.Puck;
import se.chalmers.team15.game.model.entities.Striker;
import se.chalmers.team15.game.model.physics.Vector;
import se.chalmers.team15.game.model.scoring.Score;
import se.chalmers.team15.game.model.scoring.Winner;

class ModelTest {
  private static final float TOLERANCE = 0.0001f;

  /*
   * @Test
   * void positionMovesWithVelocityAfterUpdate() {
   * Model model = new Model(new Direction(10f, -20f));
   *
   * model.update(1000);
   * model.update(0.5f);
   *
   * assertEquals(905f, model.getPuck().getPosition().x(), TOLERANCE);
   * assertEquals(440f, model.getPuck().getPosition().y(), TOLERANCE);
   * }
   *
   * @Test
   * void puckPositionStaysWhenVelocityIsZero() {
   * Model model = new Model(new Direction(10f, -20f));
   *
   * model.update(1000f);
   * model.getPuck().setDirection(new Direction(0f, 0f));
   * model.getPuck().setSpeed(0);
   * model.update(0.5f);
   *
   * assertEquals(900f, model.getPuck().getPosition().x(), TOLERANCE);
   * assertEquals(450f, model.getPuck().getPosition().y(), TOLERANCE);
   * }
   */

  @Test
  void TestPlayer1ScoresWhenPuckEntersPlayer2Goal() {
    Rink rink = new Rink(100, 50, 1600, 800, 80);
    Puck puck = new Puck(1700, 450);
    Score score = new Score();

    rink.checkGoals(puck, score);
    assertEquals(1, score.getPlayer1Score());
    assertEquals(0, score.getPlayer2Score());
  }

  @Test
  void TestPlayer2ScoresWhenPuckEntersPlayer1Goal() {
    Rink rink = new Rink(100, 50, 1600, 800, 80);
    Puck puck = new Puck(100, 450);
    Score score = new Score();

    rink.checkGoals(puck, score);
    assertEquals(1, score.getPlayer2Score());
    assertEquals(0, score.getPlayer1Score());
  }

  @Test
  void puckResetAfterGoal() {
    Rink rink = new Rink(100, 50, 1600, 800, 80);
    Puck puck = new Puck(1700, 450);
    Score score = new Score();
    puck.setSpeed(10);

    rink.checkGoals(puck, score);
    assertEquals(900, puck.getPosition().x(), TOLERANCE);
    assertEquals(450, puck.getPosition().y(), TOLERANCE);
    assertEquals(0, puck.getSpeed());
  }

  @Test
  void powerupGivesStrikerSpeed() {
    Power power = PowerUpFactory.createSpeedBoost(500, 300);
    Striker player = new Striker(new Vector(1400, 415));
    float firstSpeed = player.getMaxSpeed();
    power.activate(player);
    assertEquals(firstSpeed + 200, player.getMaxSpeed());
  }

  @Test
  void puckBouncesOffWall() {
    Model model = new Model();
    model.setInput(0, 0, 0);
    model.setInput(0, 0, 1);
    Puck puck = model.getPuck();

    puck.setPosition(new Vector(140, 300));
    puck.setSpeed(10);
    puck.setDirection(new Vector(-1, 0));

    model.update(2f);

    assertTrue(puck.getDirection().x() > 0);
  }

  void powerupGivesStrikerSize() {
    Power power = PowerUpFactory.createSizeBoost(500, 300);
    Striker player = new Striker(new Vector(1400, 415));
    float firstSize = player.getRadius();
    power.activate(player);
    assertEquals(firstSize + 10, player.getRadius());
  }

  @Test
  void puckCollidesWithStriker() {
    Model model = new Model();
    model.setInput(0, 0, 0);
    model.setInput(0, 0, 1);
    Puck puck = model.getPuck();
    puck.setPosition(new Vector(300, 415));
    puck.setSpeed(10);
    puck.setDirection(new Vector(-1, 0));

    model.update(2);

    assertTrue(puck.getDirection().x() > 0);
  }

  @Test
  void player1WinsWhenHavingMoreGoals() {
    Score score = new Score();
    score.increasePlayer1Score();
    score.increasePlayer1Score();
    score.increasePlayer2Score();

    assertEquals(Winner.PLAYER1, score.getWinner());
  }

  @Test
  void player2WinsWhenHavingMoreGoals() {
    Score score = new Score();
    score.increasePlayer2Score();
    score.increasePlayer2Score();
    score.increasePlayer1Score();

    assertEquals(Winner.PLAYER2, score.getWinner());
  }

  @Test
  void strikersDoNotMoveWhenTimerIsFinished() {
    Model model = new Model();
    model.setInput(10, 0, 0);
    model.setInput(10, 0, 1);
    Striker[] players = model.getPlayers();

    model.getTimer().startTimer();
    model.updateFrame(1);
    model.getTimer().update(180);
    model.updateFrame(180);
    Vector player1Position = players[0].getPosition();
    Vector player2Position = players[1].getPosition();
    model.updateFrame(1);

    assertEquals(player1Position, players[0].getPosition());
    assertEquals(player2Position, players[1].getPosition());
  }

  @Test
  void gameEndsWhenTimerEnds() {
    Model model = new Model();
    model.getTimer().startTimer();
    model.getTimer().update(180);
    model.updateFrame(1);

    assertTrue(model.getState().isFinished());
  }
}
