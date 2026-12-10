package se.chalmers.team15.game.model.entities.PowerUps;

import se.chalmers.team15.game.model.entities.Striker;

public interface PowerUp {

  void activate(Striker player);

  void deactivate(Striker player);
}
