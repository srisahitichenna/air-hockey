package se.chalmers.team15.game.model.physics;

/**
 * SpinHandler manages the rotational spin of both strikers.
 * It activates spin when a striker collides with another object
 * and gradually decreases the spin over time.
 */
public class SpinHandler {

    private float striker1Spin = 0;
    private float striker2Spin = 0;

    private final Movable[] objects;

    public float getStriker1Spin() {
        return striker1Spin;
    }

    public float getStriker2Spin() {
        return striker2Spin;
    }

    public SpinHandler(Movable[] objects) {
        this.objects = objects;
    }

    public void update(float dt) {
        updateSpin(dt);
    }

    public void activateSpin(Movable obj) {
        float spinMultiplier = 1.1f;

        if (obj == objects[0]) {
            striker1Spin = obj.getSpeed() * spinMultiplier;
        }

        if (obj == objects[1]) {
            striker2Spin = obj.getSpeed() * spinMultiplier;
        }
    }

    private void updateSpin(float dt) {

        striker1Spin *= 0.99;
        striker2Spin *= 0.99;

        if (Math.abs(striker1Spin) < 1f) {
            striker1Spin = 0;
        }

        if (Math.abs(striker2Spin) < 1f) {
            striker2Spin = 0;
        }
    }

    public void resetSpin() {
        striker1Spin = 0;
        striker2Spin = 0;
    }

}
