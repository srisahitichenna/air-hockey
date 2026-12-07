package se.chalmers.team15.game.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import com.raylib.Raylib.Color;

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

  private final RinkView rinkView = new RinkView(); // V: Why not give RinkView the Rink so that you don't have to pass
  // it in
  // every method call?
  private final ScoreView scoreView = new ScoreView(
      rinkView); // V: Just pass in the offsets instead of the whole RinkView. Otherwise, this
  // makes me think that a ScoreView contains a RinkView, which is not the case.
  private final TimerView timerView = new TimerView(rinkView);
  private final WinnerView winnerView;

  public View(Model model, Button playAgainButton) {
    this.model = model;
    this.winnerView = new WinnerView(playAgainButton);
  }

  // V: Good functional decomposition. More methods should look like this.
  public void update() {
    BeginDrawing();
    ClearBackground(BLACK);
    drawMap();
    drawStrikers();
    drawPuck();
    drawPower();
    drawScore();
    drawTimer();
    if (model.getState().isFinished()) {
      drawWinner();
    }
    EndDrawing();
  }

  public void drawMap() {
    rinkView.drawRink(model.getRink());
  }

  private void drawStrikers() {
    Vector position1 = model.getPlayer1().getPosition();
    Vector position2 = model.getPlayer2().getPosition();
    float radius1 = model.getPlayer1().getRadius();
    float radius2 = model.getPlayer2().getRadius();
    DrawCircle(Math.round(position1.x()), Math.round(position1.y()), Math.round(radius1), MAROON);
    DrawCircle(
        Math.round(position1.x()), Math.round(position1.y()), Math.round(radius1 * 0.4), RED);
    DrawCircle(Math.round(position2.x()), Math.round(position2.y()), Math.round(radius2), DARKBLUE);
    DrawCircle(
        Math.round(position2.x()), Math.round(position2.y()), Math.round(radius2 * 0.4), BLUE);
  }

  public void drawPuck() {
    Puck puck = model.getPuck();
    Vector position = puck.getPosition();
    float radius = puck.getRadius();

    DrawCircle(Math.round(position.x()), Math.round(position.y()), Math.round(radius), LIME);
    DrawCircle(Math.round(position.x()), Math.round(position.y()), Math.round(radius * 0.8), GREEN);
  }

  public void drawPower() {
    Power power = model.getPower();
    Vector position = power.getPosition();
    float radius = power.getRadius();
    Color color = power.getColor();

    DrawCircle(Math.round(position.x()), Math.round(position.y()), Math.round(radius), color);

  }

  public void drawScore() {
    scoreView.drawScore(
        model); // V: scoreView.draw(model) would read better. And also, do you really need to
    // give
    // it the whole model?
  }

  public void drawTimer() {
    timerView.drawTimer(model);
  }

  public void drawWinner() {
    winnerView.drawWinner(model);
  }
}
