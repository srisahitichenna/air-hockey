package se.chalmers.team15.game.model.StatePattern;

import se.chalmers.team15.game.model.Model;

public class FinishedState implements GameState {

  @Override
  public void updateFrame(Model model, float dt) {}

  @Override
  public void restartRequested(Model model) {
    model.startMatch();
    model.setState(new PlayingState());
  }

  @Override
  public Screen screen() {
    return Screen.FINISHED;
  }
}
