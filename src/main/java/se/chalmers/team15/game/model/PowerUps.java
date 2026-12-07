package se.chalmers.team15.game.model;

import se.chalmers.team15.game.model.entities.Power;
import se.chalmers.team15.game.model.entities.Striker;
import se.chalmers.team15.game.model.physics.Vector;

public interface PowerUps {

    public String getColor();

    public void setColor(String color);

    public Float getRadius();

    public void setRadius(Float radius);

    public Vector getPosition();

    public void setPosition(Vector position);

    public void applySpeedBoost(Striker player);

    public void removeSpeedBoost(Striker player);

    public void applySizeBoost(Striker player);

    public void removeSizeBoost(Striker player);

    public void setPower(Power power);

    public Power getPower();

}
