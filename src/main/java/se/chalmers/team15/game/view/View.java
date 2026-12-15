package se.chalmers.team15.game.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import com.raylib.Raylib.Rectangle;
import com.raylib.Raylib.Vector2;

import se.chalmers.team15.game.model.Model;
import se.chalmers.team15.game.model.entities.Power;
import se.chalmers.team15.game.model.entities.Puck;
import se.chalmers.team15.game.model.physics.Vector;
import se.chalmers.team15.game.view.components.Button;
import se.chalmers.team15.game.view.components.RinkView;
import se.chalmers.team15.game.view.components.ScoreView;
import se.chalmers.team15.game.view.components.TimerView;
import se.chalmers.team15.game.view.components.WinnerView;

// V: This reads very nicely
public class View {
  private final Model model;

  private final RinkView rinkView;
  private final ScoreView scoreView;
  private final TimerView timerView;
  private final WinnerView winnerView;
  private float striker1Spin = 0;
  private float striker2Spin = 0;

  public View(Model model, Button playAgainButton) {
    this.model = model;
    this.winnerView = new WinnerView(playAgainButton);
    this.rinkView = new RinkView(model.getRink());

    this.scoreView = new ScoreView(rinkView.getOffsetX(), rinkView.getOffsetY());
    this.timerView = new TimerView(rinkView);
  }

  public void update(float dt) {
    BeginDrawing();
    ClearBackground(BLACK);
    drawMap();
    drawStrikers(dt);
    drawPuck();
    drawPowers();
    drawScore();
    drawTimer();
    if (model.getState().isFinished()) {
      drawWinner();
    }
    EndDrawing();
  }

  public void drawMap() {
    rinkView.drawRink();
  }

  private void drawStrikers(float dt) {
    Vector position1 = model.getPlayer1().getPosition();
    Vector position2 = model.getPlayer2().getPosition();
    float radius1 = model.getPlayer1().getRadius();
    float radius2 = model.getPlayer2().getRadius();

    // First striker
    DrawCircle(Math.round(position1.x()), Math.round(position1.y()), Math.round(radius1), MAROON);
    DrawCircle(
        Math.round(position1.x()), Math.round(position1.y()), Math.round(radius1 * 0.4), RED);

    // rotation
    float width1 = radius1 * 0.4f;
    float height1 = radius1 * 1.5f;
    try (Rectangle rec1 = new Rectangle(); Vector2 pivot1 = new Vector2();) {
      DrawRectanglePro(
          rec1
              .x(position1.x())
              .y(position1.y())
              .width(width1)
              .height(height1),
          pivot1
              .x(width1 / 2)
              .y(height1 / 2),
          striker1Spin,
          RED);

      // Second striker
      DrawCircle(Math.round(position2.x()), Math.round(position2.y()), Math.round(radius2), DARKBLUE);
      DrawCircle(
          Math.round(position2.x()), Math.round(position2.y()), Math.round(radius2 * 0.4), BLUE);

      // rotation
      float width2 = radius2 * 0.4f;
      float height2 = radius2 * 1.5f;
      try (Rectangle rec2 = new Rectangle(); Vector2 pivot2 = new Vector2();) {
        DrawRectanglePro(
            rec2
                .x(position2.x())
                .y(position2.y())
                .width(width2)
                .height(height2),
            pivot2
                .x(width2 / 2)
                .y(height2 / 2),
            striker2Spin,
            BLUE);

        striker1Spin += model.getSpinHandler().getStriker1Spin() * dt;
        striker2Spin += model.getSpinHandler().getStriker2Spin() * dt;
      }
    }
  }

  public void drawPuck() {
    Puck puck = model.getPuck();
    Vector position = puck.getPosition();
    float radius = puck.getRadius();

    DrawCircle(Math.round(position.x()), Math.round(position.y()), Math.round(radius), LIME);
    DrawCircle(Math.round(position.x()), Math.round(position.y()), Math.round(radius * 0.8), GREEN);
  }

  public void drawPowers() {
    for (Power power : model.getPowerUpManager().getPowers()) {

      Vector position = power.getPosition();

      DrawCircle(
          Math.round(position.x()), Math.round(position.y()), power.getRadius(), power.getColor());
    }
  }

  public void drawScore() {
    scoreView.draw(model.getScore(), model.getRink());
  }

  public void drawTimer() {
    timerView.drawTimer(model);
  }

  public void drawWinner() {
    winnerView.drawWinner(model);
  }
}
