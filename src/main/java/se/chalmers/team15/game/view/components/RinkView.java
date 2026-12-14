package se.chalmers.team15.game.view.components;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import com.raylib.Raylib;
import se.chalmers.team15.game.model.Rink;

public class RinkView {

    private final Rink rink;

    public RinkView(Rink rink){
        this.rink = rink;
    }

  public float getOffsetX() {
    return (GetScreenWidth() - rink.getWidth()) / 2f;
  }

  public float getOffsetY() {
    return (GetScreenHeight() - rink.getHeight()) / 2f;
  }

  public void drawRink() {
    float left = rink.getLeft();
    float top = rink.getTop();
    float cx = rink.getCenterX();
    float cy = rink.getCenterY();
    float quarter = rink.getWidth() / 4f;

    float roundness = rink.getCornerRadius() / (Math.min(rink.getWidth(), rink.getHeight()) / 2f);

    try (Raylib.Rectangle rec = new Raylib.Rectangle();) {
      rec.x(left).y(top).width(rink.getWidth()).height(rink.getHeight());
      DrawRectangleRounded(rec, roundness, 16, RAYWHITE);
      DrawRectangleRoundedLines(rec, roundness, 16, BLACK);
    }


    /* Middle circle */
    DrawCircle((int) cx, (int) cy, 62, BLUE);
    DrawCircle((int) cx, (int) cy, 60, RAYWHITE);
    DrawCircle((int) cx, (int) cy, 6, RED);

    /* Middle line */
    DrawRectangle((int) cx - 2, (int) top, 4, (int) rink.getHeight(), RED);

    /* Blue lines for quarters */
    DrawRectangle((int) (left + quarter) - 1, (int) top, 2, (int) rink.getHeight(), BLUE);
    DrawRectangle(
        (int) (rink.getRight() - quarter) - 1, (int) top, 2, (int) rink.getHeight(), BLUE);

    /* Goals, half circles */
    float r = rink.getGoalHalfHeight();
    try (Raylib.Vector2 goalPosition = new Raylib.Vector2()){
      DrawRing(goalPosition.x(left).y(cy), r - 1, r + 1, -90, 90, 64, RED);
      DrawRing(goalPosition.x(rink.getRight()).y(cy), r - 1, r + 1, 90, 270, 64, RED);
    }
    DrawRectangle((int) left - 3, (int) (cy - r), 3, (int) (2 * r), RED);
    DrawRectangle((int) rink.getRight(), (int) (cy - r), 3, (int) (2 * r), RED);
  }
}
