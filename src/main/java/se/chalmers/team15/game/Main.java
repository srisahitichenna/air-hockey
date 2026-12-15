package se.chalmers.team15.game;

import static com.raylib.Raylib.*;

import se.chalmers.team15.game.controller.Controller;
import se.chalmers.team15.game.model.Model;
import se.chalmers.team15.game.view.View;
import se.chalmers.team15.game.view.components.Button;

public class Main {
  private static final int SCREEN_WIDTH = 1800;
  private static final int SCREEN_HEIGHT = 900;
  private static final int FRAMES_PER_SECOND = 60;
  private static final String TITLE = "Game";

  public static void main(String[] args) {
    InitWindow(SCREEN_WIDTH, SCREEN_HEIGHT, TITLE);
    SetTargetFPS(FRAMES_PER_SECOND);

    Model model = new Model();

    Button playAgainButton = new Button(800, 600, 200, 60, "Play Again");

    View view = new View(model, playAgainButton);

    Controller controller1 = new Controller(model, 0, KEY_LEFT, KEY_RIGHT, KEY_UP, KEY_DOWN, playAgainButton);
    Controller controller2 = new Controller(model, 1, KEY_A, KEY_D, KEY_W, KEY_S, playAgainButton);

    model.startMatch();

    while (!WindowShouldClose()) {
      float dt = GetFrameTime();
      controller1.update();
      controller2.update();

      model.updateFrame(dt);
      view.update(dt);
    }

    CloseWindow();
  }
}
