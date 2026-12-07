package se.chalmers.team15.game.model;

public interface PowerUps {

    public String getColor();

    public void setColor(String color);

    public Float getRadius();

    public void setRadius( );

    public void setPosition();

    public Vector getPosition();

    public void applySpeedBoost();

    public void applySizeBoost();

    public void removePowerUpObject();

    public void setPower();

    public Power getPower();





}
