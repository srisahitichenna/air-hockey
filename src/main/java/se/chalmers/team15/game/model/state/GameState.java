package se.chalmers.team15.game.model.state;

import se.chalmers.team15.game.model.Model;

public interface GameState {
  void updateFrame(Model model, float dt);

  void restartRequested(Model model);

  boolean isFinished();
}
