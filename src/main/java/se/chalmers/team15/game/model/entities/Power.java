package se.chalmers.team15.game.model.entities;

import se.chalmers.team15.game.model.entities.PowerUps.PowerUp;
import se.chalmers.team15.game.model.physics.Vector;

import com.raylib.Raylib.Color;

/**
 * Represents a power-up on the game board.
 * A Power object has a position, color, radius and an associated PowerUp
 * effect.
 * It can activate and deactivate its effect on a striker.
 */

public class Power {
    // Variables
    private Vector position;
    private Color color;
    private float radius;

    private PowerUp powerup;

    public Power(float xPos, float yPos, Color color, float radius, PowerUp powerup) {
        this.position = new Vector(xPos, yPos);
        this.color = color;
        this.radius = radius;
        this.powerup = powerup;
    }

    // Unique functions
    public void activate(Striker player) {
        powerup.activate(player);
    }

    public void deactivate(Striker player) {
        powerup.deactivate(player);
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
        return radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }
}