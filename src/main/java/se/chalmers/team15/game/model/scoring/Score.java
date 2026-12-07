package se.chalmers.team15.game.model.scoring;

public class Score {
  private int player1Score = 0;
  private int player2Score = 0;

  // V: misleading name, `increasePlayer1Score` is more appropriate
  public void increasePlayer1Score() {
    player1Score++;
  }

  public void increasePlayer2Score() {
    player2Score++;
  }

  public void resetScore() {
    player1Score = 0;
    player2Score = 0;
  }

  public int getPlayer1Score() {
    return player1Score;
  }

  public int getPlayer2Score() {
    return player2Score;
  }

  public Winner getWinner() {
    if (getPlayer1Score() == getPlayer2Score()) {
      return Winner.DRAW;
    } else if (getPlayer1Score() > getPlayer2Score()) {
      return Winner.PLAYER1;
    }
    return Winner.PLAYER2;
  }
}
