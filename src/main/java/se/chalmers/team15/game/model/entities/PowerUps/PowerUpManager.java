package se.chalmers.team15.game.model.entities.PowerUps;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import se.chalmers.team15.game.model.Rink;
import se.chalmers.team15.game.model.entities.Power;
import se.chalmers.team15.game.model.entities.Striker;
import se.chalmers.team15.game.model.physics.Vector;

/**
 * PowerUpManager manages the spawning, collection and removal of power-ups
 * during the game. It periodically spawns random power-ups on the rink,
 * checks for collisions between power-ups and players, and activates
 * collected power-ups.
 */

public class PowerUpManager {

  private final Rink rink;
  private final Striker[] players = new Striker[2];
  private final Random random = new Random();
  private List<Power> powers = new ArrayList<>();

  private static final float SPAWN_MARGIN = 100f;
  private float spawnTimer = 0;
  private float spawnInterval = 10f;

  public PowerUpManager(Rink rink, Striker[] players) {
    this.rink = rink;
    this.players[0] = players[0];
    this.players[1] = players[1];
  }

  public void update(float dt, Striker[] players) {
    spawnTimer += dt;

    if (spawnTimer >= spawnInterval) {
      spawnPowerUp();
      spawnTimer = 0;
    }

    checkPowerUpCollisions(players);
  }

  private void spawnPowerUp() {
    float x_left = random.nextFloat(rink.getLeft() + SPAWN_MARGIN, rink.getCenterX() - SPAWN_MARGIN);
    float x_right = random.nextFloat(rink.getCenterX() + SPAWN_MARGIN, rink.getRight() - SPAWN_MARGIN);

    float x = random.nextBoolean() ? x_left : x_right;

    float y = random.nextFloat(rink.getTop() + SPAWN_MARGIN, rink.getBottom() - SPAWN_MARGIN);
    powers.add(PowerUpFactory.createRandom(x, y));
  }

  public List<Power> getPowers() {
    return powers;
  }

  public void reset() {
    powers.clear();
    spawnTimer = 0;
  }

  public void removePower(Power power) {
    powers.remove(power);
  }

  private void checkPowerUpCollisions(Striker[] players) {
    Iterator<Power> iterator = powers.iterator();

    while (iterator.hasNext()) {
      Power power = iterator.next();

      for (Striker player : players) {
        Vector powerPos = power.getPosition();
        Vector playerPos = player.getPosition();

        float dx = powerPos.x() - playerPos.x();
        float dy = powerPos.y() - playerPos.y();

        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance < power.getRadius() + player.getRadius()) {
          power.activate(player);
          iterator.remove();
          break;
        }
      }
    }
  }
}
