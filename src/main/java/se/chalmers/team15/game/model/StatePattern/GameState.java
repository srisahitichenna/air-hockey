package se.chalmers.team15.game.model.StatePattern;

import se.chalmers.team15.game.model.Model;

public interface GameState {
  void updateFrame(Model model, float dt);

  void restartRequested(Model model);

  boolean isFinished();
}
