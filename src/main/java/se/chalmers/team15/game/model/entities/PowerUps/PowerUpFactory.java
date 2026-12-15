package se.chalmers.team15.game.model.entities.PowerUps;

import static com.raylib.Colors.ORANGE;
import static com.raylib.Colors.PINK;
import static com.raylib.Colors.PURPLE;

import java.util.Random;
import se.chalmers.team15.game.model.entities.Power;

/**
 * Factory class responsible for creating power-ups.
 * Provides methods for creating specific power-ups or a randomly
 * selected power-up at a given position.
 */

public class PowerUpFactory {

  private static final Random RANDOM = new Random();

  public static Power createRandom(float x, float y) {
    return switch (RANDOM.nextInt(3)) {
      case 0 -> createSpeedBoost(x, y);
      case 1 -> createUltraSizeBoost(x, y);
      case 2 -> createSizeBoost(x, y);
      default -> throw new IllegalStateException();
    };
  }

  public static Power createSpeedBoost(float xPos, float yPos) {
    return new Power(xPos, yPos, ORANGE, 30, new SpeedBoost());
  }

  public static Power createSizeBoost(float x, float y) {
    return new Power(x, y, PURPLE, 30, new SizeBoost());
  }

  public static Power createUltraSizeBoost(float x, float y) {
    return new Power(x, y, PINK, 30, new UltraSizeBoost());
  }
}
