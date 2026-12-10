package se.chalmers.team15.game.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;
import static com.raylib.Raylib.Rectangle;
import static com.raylib.Raylib.Vector2;


import se.chalmers.team15.game.model.Model;
import se.chalmers.team15.game.model.Rink;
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
  private float rotateStriker1;
  private float rotateStriker2;


  public View(Model model, Button playAgainButton) {
    this.model = model;
    this.winnerView = new WinnerView(playAgainButton);
    this.rinkView = new RinkView();

    Rink rink = model.getRink();
    this.scoreView = new ScoreView(rinkView.getOffsetX(rink), rinkView.getOffsetY(rink));
    this.timerView = new TimerView(rinkView);
  }

  public void update() {
    BeginDrawing();
    ClearBackground(BLACK);
    drawMap();
    drawStrikers();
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
    //rotating

      float width1 = radius1 * 0.4f;
      float  height1 = radius1 * 1.5f;

      DrawRectanglePro(
              new Rectangle()
                      .x(position1.x() )
                      .y(position1.y())
                      .width(width1)
                      .height(height1),
              new Vector2().x(width1 / 2).y(height1 / 2),
              rotateStriker1,
              WHITE
      );






    DrawCircle(Math.round(position2.x()), Math.round(position2.y()), Math.round(radius2), DARKBLUE);
    DrawCircle(
        Math.round(position2.x()), Math.round(position2.y()), Math.round(radius2 * 0.4), BLUE);

      float width2 = radius2 * 0.4f;
      float  height2 = radius2 * 1.5f;

      DrawRectanglePro(
              new Rectangle()
                      .x(position2.x() )
                      .y(position2.y() )
                      .width(width2)
                      .height(height2),
              new Vector2().x(width2 / 2).y(height2 / 2),
              rotateStriker2,
              WHITE
      );

      rotateStriker1 += 2;
      rotateStriker2 += 2;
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
