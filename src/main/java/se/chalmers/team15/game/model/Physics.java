package se.chalmers.team15.game.model;

public class Physics {

    private final Rink rink = new Rink(100, 50, 1600, 800, 80);
    final float centerY = rink.getCenterY();
    private final Puck puck = new Puck(900, centerY);

    public Physics(Rink rink, Puck puck) {
        this.rink = rink;
        this.puck = puck;
    }

    /*
     * Functions that should be in this file:
     * 
     * Movement based:
     * 1. MoveObjects
     * 2. Friction
     * 
     * Collision based:
     * 2. WallCollision
     * 3. HitPuck
     */

    private <T extends movable> void moveObjects(T[] objects, float dt) {
        final float maxSpeed = 1000f;
        for (int i = 0; i < objects.length; i++) { // 1 is number of pucks
            objects[i].setPosition(
                    objects[i]
                            .getPosition()
                            .moveBy(
                                    new Direction(
                                            objects[i].getDirection().x() * objects[i].getSpeed(),
                                            objects[i].getDirection().y() * objects[i].getSpeed()),
                                    dt));
            if (objects[i].getSpeed() > maxSpeed) {
                objects[i].setSpeed(maxSpeed);
            }
        }
    }

    private <T extends movable> void friction(T[] objects) {
        for (int i = 0; i < objects.length; i++) {
            objects[i].setSpeed(objects[i].getSpeed() * 0.99f * objects[i].getWeight());
        }
    }

    private <T extends movable> void wallCollision(T[] objects) {
        final float topwall = rink.getTop();
        final float bottomwall = rink.getBottom();
        final float leftwall = rink.getLeft();
        final float rightwall = rink.getRight();
        final float middlewall = rink.getCenterX();
        final float centerY = rink.getCenterY();
        final float goalHalf = rink.getGoalHalfHeight();

        for (int i = 0; i < objects.length; i++) {
            float x = objects[i].getPosition().x();
            float y = objects[i].getPosition().y();
            float dirX = objects[i].getDirection().x();
            float dirY = objects[i].getDirection().y();
            float radius = objects[i].getRadius();

            boolean puckInGoal = objects[i] instanceof Puck && Math.abs(y - centerY) < goalHalf;

            if (y <= topwall + radius) {
                objects[i].setDirection(new Direction(dirX, Math.abs(dirY)));
                objects[i].setPosition(new Position(x, topwall + radius));
            } else if (y >= bottomwall - radius) {
                objects[i].setDirection(new Direction(dirX, Math.abs(dirY) * -1));
                objects[i].setPosition(new Position(x, bottomwall - radius));
            }

            if (x <= leftwall + radius && !puckInGoal) {
                objects[i].setDirection(new Direction(Math.abs(dirX), dirY));
                objects[i].setPosition(new Position(leftwall + radius, y));
            } else if (x >= rightwall - radius && !puckInGoal) {
                objects[i].setDirection(new Direction(Math.abs(dirX) * -1, dirY));
                objects[i].setPosition(new Position(rightwall - radius, y));
            }

            if (x >= middlewall - radius && objects[i].equals(getPlayer2())) {
                objects[i].setDirection(new Direction(Math.abs(dirX) * -1, dirY));
                objects[i].setPosition(new Position(middlewall - radius, y));
            } else if (x <= middlewall + radius && objects[i].equals(getPlayer1())) {
                objects[i].setDirection(new Direction(Math.abs(dirX), dirY));
                objects[i].setPosition(new Position(middlewall + radius, y));
            }
        }
    }

    private <T extends movable> void hitPuck(T[] strikers) {
        for (int i = 0; i < strikers.length; i++) {
            final float xdiff = strikers[i].getPosition().x() - puck.getPosition().x();
            final float ydiff = strikers[i].getPosition().y() - puck.getPosition().y();

            if (Math.sqrt(xdiff * xdiff + ydiff * ydiff) <= strikers[i].getRadius() + puck.getRadius()) {

                Direction newDirection = new Direction(-xdiff, -ydiff);

                if (newDirection.getMagnitudeAndNormalize() == 0) {
                    continue;
                }

                puck.setDirection(newDirection);
                puck.setSpeed(puck.getSpeed() + 70);
            }
        }
    }

}
