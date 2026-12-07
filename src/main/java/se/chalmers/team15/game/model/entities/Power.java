package se.chalmers.team15.game.model.entities;

import se.chalmers.team15.game.model.physics.Vector;

import com.raylib.Raylib.Color;

public class Power {
    // Variables
    private Vector position;
    private Color color;
    private float RADIUS = 30;
    private String power;

    // Making the puck
    public Power(float xPos, float yPos, String power, Color color) {
        this.position = new Vector(xPos, yPos);
        this.power = power;
        this.color = color;
    }

    // Getters
    public Vector getPosition() {
        return position;
    }

    public void setPosition(Vector position) {
        this.position = position;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public float getRadius() {
        return RADIUS;
    }

    public void setRadius(float size) {
        this.RADIUS = size;
    }

    public String getPower() {
        return power;
    }

    public void setPower(String power) {
        this.power = power;
    }

    public void applySpeedBoost(Striker player) {
        player.setSpeed(player.getSpeed() + 200);
    }

    public void removeSpeedBoost(Striker player) {
        player.setSpeed(player.getSpeed() - 200);
    }

    public void applySizeBoost(Striker player) {
        player.setRadius(getRadius() + 50);
    }

    public void removeSizeBoost(Striker player) {
        player.setRadius(getRadius() - 50);
    }
}