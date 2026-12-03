package se.chalmers.team15.game.model.StatePattern;

import se.chalmers.team15.game.model.Model;

public class PlayingState implements GameState {

  @Override
  public void updateFrame(Model model, float dt) {
    model.getTimer().update(dt);
    if (model.getTimer().isFinished()) {
      model.setState(new FinishedState());
      return;
    }
    model.update(dt);
  }

  @Override
  public void restartRequested(Model model) {}

  @Override
  public Screen screen() {
    return Screen.PLAYING;
  }
}
