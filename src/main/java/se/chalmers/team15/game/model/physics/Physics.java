package se.chalmers.team15.game.model.physics;

import java.util.Comparator;
import java.util.PriorityQueue;

import se.chalmers.team15.game.model.Rink;
import se.chalmers.team15.game.model.entities.Puck;

// V: This really needs a docstring. What responsibilities does this class have? That should also be
// reflected in its name. Is it a `CollisionHandler`?

/**
 * Physics handles the collsions between movable objects.
 */

public class Physics {
    private final float frictionCoefficient = 0.997f;

    private float striker1Spin = 0;
    private float striker2Spin = 0;

    public final Rink rink;
    public final Puck puck;

    private final Movable[] objects;
    private Vector[] corners = new Vector[4];
    private float[] verticalWalls = new float[3];
    private float[] horizontalWalls = new float[4];

    public Physics(Movable[] objects, Puck puck, Rink rink) {
        this.objects = objects;
        this.puck = puck;
        this.rink = rink;

        verticalWalls[0] = rink.getLeft(); // leftWall
        verticalWalls[1] = rink.getCenterX(); // middleWall
        verticalWalls[2] = rink.getRight(); // rightWall
        horizontalWalls[0] = rink.getTop(); // topWall
        horizontalWalls[1] = rink.getBottom(); // bottomWall
        horizontalWalls[2] = rink.getCenterY() - rink.getGoalHalfHeight(); // topGoalWall
        horizontalWalls[3] = rink.getCenterY() + rink.getGoalHalfHeight(); // bottomGoalWall

        corners[0] = new Vector(verticalWalls[0], horizontalWalls[2]); // left top goal corner
        corners[1] = new Vector(verticalWalls[0], horizontalWalls[3]); // left bottom goal corner
        corners[2] = new Vector(verticalWalls[2], horizontalWalls[2]); // right top goal corner
        corners[3] = new Vector(verticalWalls[2], horizontalWalls[3]); // right bottom goal corner
    }

    public Rink getRink() {
        return rink;
    }

    public Puck getPuck() {
        return puck;
    }

    public float getStriker1Spin() {
        return striker1Spin;
    }

    public float getStriker2Spin() {
        return striker2Spin;
    }

    private void moveObjects(double dt) {
        for (int i = 0; i < objects.length; i++) {
            Vector pos = objects[i].getPosition();
            float dirX = objects[i].getDirection().x();
            float dirY = objects[i].getDirection().y();
            float speed = objects[i].getSpeed();
            objects[i].setPosition(pos.moveBy(new Vector(dirX * speed, dirY * speed), (float) dt));
        }
    }

    private void friction() {
        for (int i = 0; i < objects.length; i++) {
            if (objects[i].getSpeed() > objects[i].getMaxSpeed())
                objects[i].setSpeed(objects[i].getMaxSpeed());
            else
                objects[i].setSpeed(objects[i].getSpeed() * frictionCoefficient * objects[i].getWeight());
        }
    }

    private record CollisionPair(Movable o1, Movable o2, Vector pos, Float xory, Collision collisionType,
            double percentage) {
    }

    private PriorityQueue<CollisionPair> pqueue = new PriorityQueue<>(
            Comparator.comparingDouble(entry -> entry.percentage()));

    public void update(float dt) {
        double maxFrameFraction = 1; // used to limit calculations to within the current frame
        checkForCollisions(maxFrameFraction, dt); // predicts and adds all next collissions within this frame to a
                                                  // priorityqueue
        while (!pqueue.isEmpty()) { // ends collission logic when all collissions this frame have occured
            CollisionPair pair = pqueue.remove(); // takes earliest collission predicted
            double frameFraction = pair.percentage(); // how much of the frame passes before the collission should
                                                      // happen
            maxFrameFraction -= frameFraction; // from now on searching within the rest of the frame
            moveObjects(dt * frameFraction); // move objects to the point of collission
            doCollisions(pair); // changes objects's directions and speeds accurately based on conditions during
                                // collission
            pqueue.clear(); // clear queue to search for next collission with the last one in mind
            checkForCollisions(maxFrameFraction, dt); // predicts and adds all next collissions within this frame to a
                                                      // priorityqueue
        }
        moveObjects(dt * maxFrameFraction); // moves objects the rest of the frame where no collissions occur
        friction(); // applies friction to slow down all objects after they have moved
        updateSpin(dt);
    }

    private void checkForCollisions(double maxFrameFraction, float dt) { // splits prediction between collission types
        checkMovingCollision(maxFrameFraction, dt);
        checkCornerCollision(maxFrameFraction, dt);
        checkVerticalWallCollision(maxFrameFraction, dt);
        checkHorizontalWallCollision(maxFrameFraction, dt);
    }

    private void checkMovingCollision(double maxFrameFraction, float dt) {
        for (int i = 0; i < objects.length; i++) {
            for (int j = i + 1; j < objects.length; j++) {
                float xPos1 = objects[i].getPosition().x();
                float yPos1 = objects[i].getPosition().y();
                float vectorX1 = objects[i].getDirection().x();
                float vectorY1 = objects[i].getDirection().y();
                float magnitude = objects[i].getSpeed();
                float radius = objects[i].getRadius();
                float vectorX2 = objects[j].getDirection().x();
                float vectorY2 = objects[j].getDirection().y();
                float magnitude2 = objects[j].getSpeed();
                float xPos2 = objects[j].getPosition().x();
                float yPos2 = objects[j].getPosition().y();
                float radius2 = objects[j].getRadius();
                double C = Math.pow((xPos2 - xPos1), 2) + Math.pow((yPos2 - yPos1), 2)
                        - Math.pow((radius + radius2), 2);
                double approaching = (xPos2 - xPos1) * (vectorX2 * magnitude2 - vectorX1 * magnitude)
                        + (yPos2 - yPos1) * (vectorY2 * magnitude2 - vectorY1 * magnitude);
                double frameFraction = -1;
                if (C <= 0) {
                    if (approaching < 0)
                        frameFraction = 0;
                } else {
                    double A = Math.pow((vectorX2 * magnitude2 * dt - vectorX1 * magnitude * dt), 2)
                            + Math.pow((vectorY2 * magnitude2 * dt - vectorY1 * magnitude * dt), 2);
                    if (A != 0) {
                        double B = 2 * (xPos2 - xPos1) * (vectorX2 * magnitude2 * dt - vectorX1 * magnitude * dt)
                                + 2 * (yPos2 - yPos1) * (vectorY2 * magnitude2 * dt - vectorY1 * magnitude * dt);
                        double discriminant = Math.pow(B, 2) - 4 * A * C;
                        if (discriminant >= 0) {
                            double fraction = (-B - Math.sqrt(discriminant)) / (2 * A);
                            if (fraction <= maxFrameFraction && fraction >= 0) // collission must be within this frame
                                frameFraction = fraction;

                        }
                    }
                }
                if (frameFraction >= 0) { // if equation calculated: add collission to queue
                    pqueue.add(new CollisionPair(objects[i], objects[j], null, null, Collision.MOVING, frameFraction));
                } // C, A and B are from the quadratic formula and calculated in order,
            } // checking that they have valid values each time.
        } // The entire equation calculates the fraction of how much of the movement
    } // that is supposed to happen this frame is needed for a collission to occur
      // between two moving objects

    public void checkCornerCollision(double maxFrameFraction, float dt) {
        for (int i = 0; i < objects.length; i++) {
            for (int j = 0; j < corners.length && i == 2; j++) {
                float xPos1 = objects[i].getPosition().x();
                float yPos1 = objects[i].getPosition().y();
                float vectorX = objects[i].getDirection().x();
                float vectorY = objects[i].getDirection().y();
                float magnitude = objects[i].getSpeed();
                float radius = objects[i].getRadius();
                float xPos2 = corners[j].x();
                float yPos2 = corners[j].y();
                double C = Math.pow((xPos2 - xPos1), 2) + Math.pow((yPos2 - yPos1), 2) - Math.pow((radius), 2);
                double approaching = (xPos2 - xPos1) * (-vectorX * magnitude)
                        + (yPos2 - yPos1) * (-vectorY * magnitude);
                double frameFraction = -1;
                if (C <= 0) {
                    if (approaching < 0)
                        frameFraction = 0;
                } else {
                    double A = Math.pow(magnitude * dt, 2) * (Math.pow(vectorX, 2) + Math.pow(vectorY, 2));
                    if (A != 0) {
                        double B = -2 * magnitude * dt * (vectorX * (xPos2 - xPos1) + vectorY * (yPos2 - yPos1));
                        double discriminant = Math.pow(B, 2) - 4 * A * C;
                        if (discriminant >= 0) {
                            double fraction = (-B - Math.sqrt(discriminant)) / (2 * A);
                            if (fraction <= maxFrameFraction && fraction >= 0) // collission must be within this frame
                                frameFraction = fraction;
                        }
                    }
                } // if equation calculated: make sure a corner isn't hit when a wall should be
                  // hit
                if (frameFraction >= 0) { // and then add collission to queue
                    Vector hitPos = objects[i].getPosition()
                            .moveBy(new Vector((float) (vectorX * magnitude * frameFraction),
                                    (float) (vectorY * magnitude * frameFraction)), dt);
                    if (hitPos.x() > verticalWalls[0] && hitPos.x() < verticalWalls[2]
                            && hitPos.y() > horizontalWalls[2] && hitPos.y() < horizontalWalls[3]) {
                        pqueue.add(
                                new CollisionPair(objects[i], null, corners[j], null, Collision.CORNER, frameFraction));
                    } // C, A and B are from the quadratic formula and calculated in order,
                } // checking that they have valid values each time.
            } // The entire equation calculates the fraction of how much of the movement
        } // that is supposed to happen this frame is needed for a collission to occur
    } // between a moving object and a corner

    public void checkVerticalWallCollision(double maxFrameFraction, float dt) {
        for (int i = 0; i < objects.length; i++) {
            for (int j = 0; j < verticalWalls.length; j++) {
                if (i == 2 && j == 1) // the puck will not collide with the middle wall
                    continue;
                float xPos = objects[i].getPosition().x();
                float vectorX = objects[i].getDirection().x();
                float magnitude = objects[i].getSpeed();
                float radius = objects[i].getRadius();
                float wallPosX = verticalWalls[j];
                float frameFraction = 0;
                if (vectorX > 0) // chooses negative or positive root in equation based on direction to calculate
                                 // earliest collission
                    frameFraction = (wallPosX - xPos - radius) / (vectorX * magnitude * dt);
                else
                    frameFraction = (wallPosX - xPos + radius) / (vectorX * magnitude * dt);
                // the puck can pass through the side walls when entering the goal and
                // collission must be within this frame
                float y2 = objects[i].getPosition().moveBy(new Vector(vectorX * magnitude * frameFraction,
                        objects[i].getDirection().y() * magnitude * frameFraction), dt).y();
                if (frameFraction <= maxFrameFraction && frameFraction > 0
                        && !(objects[i].getClass() == Puck.class && y2 > horizontalWalls[2] && y2 < horizontalWalls[3]))
                    pqueue.add(new CollisionPair(objects[i], null, null, verticalWalls[j], Collision.VERTICAL,
                            frameFraction));
            }
        }
    }

    public void checkHorizontalWallCollision(double maxFrameFraction, float dt) {
        for (int i = 0; i < objects.length; i++) {
            for (int j = 0; j < horizontalWalls.length; j++) {
                float yPos = objects[i].getPosition().y();
                float yDir = objects[i].getDirection().y();
                float magnitude = objects[i].getSpeed();
                float radius = objects[i].getRadius();
                float wallPosY = horizontalWalls[j];
                float frameFraction = 0;
                if (yDir > 0) // chooses negative or positive root in equation based on direction to calculate
                              // earliest collission
                    frameFraction = (wallPosY - yPos - radius) / (yDir * magnitude * dt);
                else
                    frameFraction = (wallPosY - yPos + radius) / (yDir * magnitude * dt);
                // only objects inside the goal hit the goal walls and collission must be within
                // this frame
                float x2 = objects[i].getPosition()
                        .moveBy(new Vector(objects[i].getDirection().x() * magnitude * frameFraction,
                                yDir * magnitude * frameFraction), dt)
                        .x();
                if (frameFraction <= maxFrameFraction && frameFraction > 0
                        && !(x2 > verticalWalls[0] && x2 < verticalWalls[2] && j >= 2))
                    pqueue.add(new CollisionPair(objects[i], null, null, horizontalWalls[j], Collision.HORIZONTAL,
                            frameFraction));
            }
        }
    }

    private void activateSpin(Movable obj) {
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

    public void doCollisions(CollisionPair pair) { // splits collission between types
        switch (pair.collisionType) {
            case MOVING:
                activateSpin(pair.o1());
                activateSpin(pair.o2());
                collideMoving(pair.o1(), pair.o2());
                break;
            case CORNER:
                activateSpin(pair.o1());
                collideCorners(pair.o1(), pair.pos());
                break;
            case VERTICAL:
                activateSpin(pair.o1());
                collideVerticalWalls(pair.o1(), pair.xory());
                break;
            case HORIZONTAL:
                activateSpin(pair.o1());
                collideHorizontalWalls(pair.o1(), pair.xory());
                break;
        }
    }

    private void collideMoving(Movable obj1, Movable obj2) {
        Vector pos1 = obj1.getPosition();
        Vector pos2 = obj2.getPosition();
        Vector Dir1 = obj1.getDirection();
        Vector Dir2 = obj2.getDirection();
        float magnitude = obj1.getSpeed();
        float magnitude2 = obj2.getSpeed();
        float mass1 = obj1.getWeight();
        float mass2 = obj2.getWeight();
        Vector velocity1 = new Vector(Dir1.x() * magnitude, Dir1.y() * magnitude);
        Vector velocity2 = new Vector(Dir2.x() * magnitude2, Dir2.y() * magnitude2);
        Vector newBaseVectorY = new Vector(pos2.x() - pos1.x(), pos2.y() - pos1.y()); // vector from obj1 to obj2
        newBaseVectorY.getMagnitudeAndNormalize();
        Vector newBaseVectorX = new Vector(newBaseVectorY.y(), newBaseVectorY.x() * -1);
        float xspeed = velocity1.x() * newBaseVectorX.x() + velocity1.y() * newBaseVectorX.y(); // project 1st obj's
                                                                                                // velocity onto vector
        float yspeed = velocity1.x() * newBaseVectorY.x() + velocity1.y() * newBaseVectorY.y();
        float x2speed = velocity2.x() * newBaseVectorX.x() + velocity2.y() * newBaseVectorX.y(); // project 2nd obj's
                                                                                                 // velocity onto vector
        float y2speed = velocity2.x() * newBaseVectorY.x() + velocity2.y() * newBaseVectorY.y();
        float projectedVelocityY = (((mass1 - mass2) * yspeed) / (mass1 + mass2))
                + ((2 * mass2 * y2speed) / (mass1 + mass2)); // calculate 1st velocity after collission
        float projectedVelocityY2 = ((2 * mass1 * yspeed) / (mass1 + mass2))
                - (((mass1 - mass2) * y2speed) / (mass1 + mass2)); // calculate 2nd velocity after collission
        float newXspeed = xspeed * newBaseVectorX.x() + projectedVelocityY * newBaseVectorY.x(); // translate 1st obj's
                                                                                                 // velocity back to
                                                                                                 // world
        float newYspeed = xspeed * newBaseVectorX.y() + projectedVelocityY * newBaseVectorY.y();
        Vector newVelocity1 = new Vector(newXspeed, newYspeed);
        float newSpeed = newVelocity1.getMagnitudeAndNormalize();
        float newXspeed2 = x2speed * newBaseVectorX.x() + projectedVelocityY2 * newBaseVectorY.x(); // translate 2nd
                                                                                                    // obj's velocity
                                                                                                    // back to world
        float newYspeed2 = x2speed * newBaseVectorX.y() + projectedVelocityY2 * newBaseVectorY.y();
        Vector newVelocity2 = new Vector(newXspeed2, newYspeed2);
        float newSpeed2 = newVelocity2.getMagnitudeAndNormalize();
        obj1.setDirection(newVelocity1); // apply new directions and speeds
        obj2.setDirection(newVelocity2);
        obj1.setSpeed(newSpeed);
        obj2.setSpeed(newSpeed2);
    }

    private void collideCorners(Movable obj, Vector pos2) {
        Vector pos1 = obj.getPosition();
        Vector Dir = obj.getDirection();
        float magnitude = obj.getSpeed();
        Vector velocity = new Vector(Dir.x() * magnitude, Dir.y() * magnitude);
        Vector newBaseVectorY = new Vector(pos2.x() - pos1.x(), pos2.y() - pos1.y()); // vector from obj to corner
        newBaseVectorY.getMagnitudeAndNormalize();
        Vector newBaseVectorX = new Vector(newBaseVectorY.y(), newBaseVectorY.x() * -1);
        float xspeed = velocity.x() * newBaseVectorX.x() + velocity.y() * newBaseVectorX.y(); // project obj's velocity
                                                                                              // onto vector
        float yspeed = velocity.x() * newBaseVectorY.x() + velocity.y() * newBaseVectorY.y();
        float projectedVelocityY = -yspeed; // velocity towards corner is inverted to be away from it
        float newXspeed = xspeed * newBaseVectorX.x() + projectedVelocityY * newBaseVectorY.x(); // translate obj's
                                                                                                 // velocity back to
                                                                                                 // world
        float newYspeed = xspeed * newBaseVectorX.y() + projectedVelocityY * newBaseVectorY.y();
        Vector newVelocity = new Vector(newXspeed, newYspeed);
        float newSpeed = newVelocity.getMagnitudeAndNormalize();
        obj.setDirection(newVelocity); // apply new direction and speed
        obj.setSpeed(newSpeed);
    }

    private void collideVerticalWalls(Movable o1, Float x) { // inverts x direction
        if (o1.getPosition().x() < x)
            o1.setDirection(new Vector(Math.abs(o1.getDirection().x()) * -1, o1.getDirection().y()));
        else
            o1.setDirection(new Vector(Math.abs(o1.getDirection().x()), o1.getDirection().y()));
    }

    private void collideHorizontalWalls(Movable o1, Float y) { // inverts y direction
        if (o1.getPosition().y() < y)
            o1.setDirection(new Vector(o1.getDirection().x(), Math.abs(o1.getDirection().y()) * -1));
        else
            o1.setDirection(new Vector(o1.getDirection().x(), Math.abs(o1.getDirection().y())));
    }
}
