package se.chalmers.team15.game.model.entities.PowerUps;

import static com.raylib.Colors.ORANGE;
import static com.raylib.Colors.PURPLE;

import se.chalmers.team15.game.model.entities.Power;

public class PowerUpFactory {

    public static Power createSpeedBoost(float xPos, float yPos) {
        return new Power(xPos, yPos, ORANGE, 30, new SpeedBoost());
    }

    public static Power createSizeBoost(float x, float y) {
        return new Power(x, y, PURPLE, 30, new SizeBoost());
    }
}
