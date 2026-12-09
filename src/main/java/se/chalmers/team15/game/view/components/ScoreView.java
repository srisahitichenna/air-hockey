package se.chalmers.team15.game.view.components;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import se.chalmers.team15.game.model.scoring.Score;
import se.chalmers.team15.game.model.Rink;

public class ScoreView {
    private final float offsetX;
    private final float offsetY;

    public ScoreView(float offsetX, float offsetY) {
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }


    public void draw(Score score, Rink rink) {
        String text = score.getPlayer1Score() + " - " + score.getPlayer2Score();
    int fontSize = 50;
    int textWidth = MeasureText(text, fontSize);

    int x = (int) (offsetX + rink.getWidth() / 2f) - textWidth / 2;
    int y = (int) offsetY - 48;

    DrawText(text, x, y, fontSize, GREEN);
  }
}
