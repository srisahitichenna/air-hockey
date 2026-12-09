package se.chalmers.team15.game.model.entities.PowerUps;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Iterator;

import se.chalmers.team15.game.model.entities.Power;
import se.chalmers.team15.game.model.entities.Striker;
import se.chalmers.team15.game.model.physics.Vector;
import se.chalmers.team15.game.model.entities.Power;

import se.chalmers.team15.game.model.Rink;

public class PowerUpManager {

    public PowerUpManager(Rink rink, Striker[] players) {
        this.rink = rink;
        this.players[0] = players[0];
        this.players[1] = players[1];

    }

    private List<Power> powers = new ArrayList<>();

    private float spawnTimer = 0;
    private float spawnInterval = 10f;

    private final Random random = new Random();
    private final Rink rink;
    private final Striker[] players = new Striker[2];

    public void update(float dt, Striker[] players) {
        spawnTimer += dt;

        if (spawnTimer >= spawnInterval) {
            int dice = random.nextInt(1, 3);
            if (dice == 1) {
                spawnSpeedPowerUp();
            }
            if (dice == 2) {
                spawnSizePowerUp();
            }
            spawnTimer = 0;
        }

        checkPowerUpCollisions(players);
    }

    public List<Power> getPowers() {
        return powers;
    }

    public void reset() {
        powers.clear();
        spawnTimer = 0;
    }

    int minX = 200;
    int maxX = 1600;
    int minY = 200;
    int maxY = 750;

    private void spawnSpeedPowerUp() {
        float xPos = random.nextInt(minX, maxX);
        float yPos = random.nextInt(minY, maxY);

        Power power = PowerUpFactory.createSpeedBoost(xPos, yPos);
        powers.add(power);
    }

    private void spawnSizePowerUp() {

        float xPos = random.nextInt(minX, maxX);
        float yPos = random.nextInt(minY, maxY);

        Power power = PowerUpFactory.createSizeBoost(xPos, yPos);
        powers.add(power);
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
