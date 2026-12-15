package se.chalmers.team15.game.model.physics;

/**
 * Vector represents a two-dimensional vector using x and y coordinates.
 * It is used to represent both position and direction, as well as
 * movement through velocity calculations.
 */
public class Vector {
    private float x;
    private float y;

    public Vector(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float x() {
        return this.x;
    }

    public float y() {
        return this.y;
    }

    /** In pixels, measured from the top-left corner of the window. */
    public Vector moveBy(Vector velocity, float dt) {
        return new Vector(x + velocity.x() * dt, y + velocity.y() * dt);
    }

    public float getMagnitudeAndNormalize() {
        if (this.x == 0 && this.y == 0) {
            return 0;
        }
        float magnitude = (float) Math.sqrt(Math.pow(this.x, 2) + Math.pow(this.y, 2));
        this.x = x / magnitude;
        this.y = y / magnitude;
        return magnitude;
    }
}
