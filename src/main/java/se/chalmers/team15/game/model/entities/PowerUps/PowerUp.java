package se.chalmers.team15.game.model.entities.PowerUps;

import com.raylib.Raylib.Color;

import se.chalmers.team15.game.model.entities.Power;
import se.chalmers.team15.game.model.entities.Striker;
import se.chalmers.team15.game.model.physics.Vector;

public interface PowerUp {

    void activate(Striker player);

    void deactivate(Striker player);
}
