package se.chalmers.team15.game.model;

import java.util.Comparator;
import java.util.PriorityQueue;

// V: This really needs a docstring. What responsibilities does this class have? That should also be
// reflected in its name. Is it a `CollisionHandler`?
public class Physics {
    private Model model; // V: unused variable
    private final float frictionCoefficient = 0.997f; // V: variable names in English pls //fixat:)
    private final float maxSpeed = 1000f;

    public final Rink rink = new Rink(100, 50, 1600, 800, 80);
    public final Puck puck = new Puck(900, rink.getCenterY());

    private final movable[] objs;
    // V: use camelCase for variables
    private Vector[] stationarycoords = new Vector[4];
    private float[] stationaryverticalwalls = new float[3];
    private float[] stationaryhorizontalwalls = new float[2];

    public Physics(Model model) {
        this.model = model; // V: this variable is not even used?

        // V: If you only use the players from the model, why not pass them directly?
        objs = new movable[model.getPlayers().length + 1]; // 1 is number of pucks
        objs[0] = model.getPlayers()[0];
        objs[1] = model.getPlayers()[1];
        objs[2] = puck;

        stationarycoords[0] = new Vector(100, 350); // left top goal corner
        stationarycoords[1] = new Vector(100, 550); // left bottom goal corner
        stationarycoords[2] = new Vector(1700, 350); // right top goal corner
        stationarycoords[3] = new Vector(1700, 550); // right bottom goal corner
        stationaryverticalwalls[0] = 100; // leftwall
        stationaryverticalwalls[1] = 900; // middlewall
        stationaryverticalwalls[2] = 1700; // rightwall
        stationaryhorizontalwalls[0] = 50; // topwall
        stationaryhorizontalwalls[1] = 850; // bottomwall
    }

    public Rink getRink() {
        return rink;
    }

    public Puck getPuck() {
        return puck;
    }

    /*
     * Functions that should be in this file:
     *
     * Movement based:
     * 1. MoveObjects
     * 2. Friction
     *
     * Collision based:
     * 3. WallCollision
     * 4. HitPuck
     */

    private void moveObjects(double dt) {
        for (int i = 0; i < objs.length; i++) {
            Vector pos = objs[i].getPosition();
            float dirX = objs[i].getDirection().x();
            float dirY = objs[i].getDirection().y();
            float speed = objs[i].getSpeed();
            objs[i].setPosition(pos.moveBy(new Vector(dirX * speed, dirY * speed), (float) dt));
        }
    }

    // V: This function would benefit from some refactoring...
    // As a rule-of-thumb, think that the reader cannot hold more than seven things
    // in their memory at
    // a given time:
    // <https://en.wikipedia.org/wiki/The_Magical_Number_Seven,_Plus_or_Minus_Two>.
    // This
    // function definitely has more than seven things happening...
    public void accurateCollisionsAndMovementWithFriction(float dt) {
        record Collisionpair(
                movable o1,
                movable o2,
                Vector pos,
                Float xory,
                Collision collisiontype,
                double percentage) {
        }
        PriorityQueue<Collisionpair> pqueue = new PriorityQueue<>(
                Comparator.comparingDouble(entry -> entry.percentage()));
        movable[] movingobjs = objs;
        double maxpercentage = 1;
        while (true) {
            for (int i = 0; i < movingobjs.length; i++) {
                float x1 = movingobjs[i].getPosition().x();
                float y1 = movingobjs[i].getPosition().y();
                Vector v = movingobjs[i].getDirection();
                float vx = v.x();
                float vy = v.y();
                float m = movingobjs[i].getSpeed();
                float r = movingobjs[i].getRadius();
                for (int j = i + 1; j < movingobjs.length; j++) {
                    Vector v2 = movingobjs[j].getDirection();
                    float v2x = v2.x();
                    float v2y = v2.y();
                    float m2 = movingobjs[j].getSpeed();
                    float x3 = movingobjs[j].getPosition().x();
                    float y3 = movingobjs[j].getPosition().y();
                    float r2 = movingobjs[j].getRadius();
                    double C = Math.pow((x3 - x1), 2) + Math.pow((y3 - y1), 2) - Math.pow((r + r2), 2);
                    double approaching = (x3 - x1) * (v2x * m2 - vx * m) + (y3 - y1) * (v2y * m2 - vy * m);
                    double a = -1;
                    if (C <= 0) {
                        if (approaching < 0)
                            a = 0;
                    } else {
                        double A = Math.pow((v2x * m2 * dt - vx * m * dt), 2)
                                + Math.pow((v2y * m2 * dt - vy * m * dt), 2);
                        if (A != 0) {
                            double B = 2 * (x3 - x1) * (v2x * m2 * dt - vx * m * dt)
                                    + 2 * (y3 - y1) * (v2y * m2 * dt - vy * m * dt);
                            double discriminant = Math.pow(B, 2) - 4 * A * C;
                            if (discriminant >= 0) {
                                double fraction = (-B - Math.sqrt(discriminant)) / (2 * A);
                                if (fraction <= maxpercentage && fraction >= 0)
                                    a = fraction;
                            }
                        }
                    }
                    if (a >= 0) {
                        pqueue.add(
                                new Collisionpair(movingobjs[i], movingobjs[j], null, null, Collision.MOOVING, a));
                    }
                }
                for (int j = 0; j < stationarycoords.length && i == 2; j++) {
                    float x3 = stationarycoords[j].x();
                    float y3 = stationarycoords[j].y();
                    double C = Math.pow((x3 - x1), 2) + Math.pow((y3 - y1), 2) - Math.pow((r), 2);
                    double approaching = (x3 - x1) * (-vx * m) + (y3 - y1) * (-vy * m);
                    double a = -1;
                    if (C <= 0) {
                        if (approaching < 0)
                            a = 0;
                    } else {
                        double A = Math.pow(m * dt, 2) * (Math.pow(vx, 2) + Math.pow(vy, 2));
                        if (A != 0) {
                            double B = -2 * m * dt * (vx * (x3 - x1) + vy * (y3 - y1));
                            double discriminant = Math.pow(B, 2) - 4 * A * C;
                            if (discriminant >= 0) {
                                double fraction = (-B - Math.sqrt(discriminant)) / (2 * A);
                                if (fraction <= maxpercentage && fraction >= 0)
                                    a = fraction;
                            }
                        }
                    }
                    if (a >= 0) {
                        Vector pos2 = movingobjs[i]
                                .getPosition()
                                .moveBy(new Vector((float) (vx * m * a), (float) (vy * m * a)), dt);
                        float x2 = pos2.x();
                        float y2 = pos2.y();
                        if (x2 > stationaryverticalwalls[0]
                                && x2 < stationaryverticalwalls[2]
                                && y2 > stationarycoords[0].y()
                                && y2 < stationarycoords[1].y()) {
                            pqueue.add(
                                    new Collisionpair(
                                            movingobjs[i], null, stationarycoords[j], null, Collision.STATIONARY, a));
                        }
                    }
                }
                for (int j = 0; j < stationaryverticalwalls.length; j++) {
                    if (i == 2 && j == 1)
                        continue;
                    float wx = stationaryverticalwalls[j];
                    float a = 0;
                    if (vx > 0)
                        a = (wx - x1 - r) / (vx * m * dt);
                    else
                        a = (wx - x1 + r) / (vx * m * dt);

                    float y2 = movingobjs[i]
                            .getPosition()
                            .moveBy(new Vector(vx * m * a, movingobjs[i].getDirection().y() * m * a), dt)
                            .y();
                    if (a <= maxpercentage
                            && a > 0
                            && !(movingobjs[i].getClass() == Puck.class
                                    && y2 > stationarycoords[0].y()
                                    && y2 < stationarycoords[1].y()))
                        pqueue.add(
                                new Collisionpair(
                                        movingobjs[i], null, null, stationaryverticalwalls[j], Collision.VERTWALL, a));
                }
                for (int j = 0; j < stationaryhorizontalwalls.length; j++) {
                    float wy = stationaryhorizontalwalls[j];
                    float a = 0;
                    if (vy > 0)
                        a = (wy - y1 - r) / (vy * m * dt);
                    else
                        a = (wy - y1 + r) / (vy * m * dt);

                    if (a <= maxpercentage && a > 0)
                        pqueue.add(
                                new Collisionpair(
                                        movingobjs[i],
                                        null,
                                        null,
                                        stationaryhorizontalwalls[j],
                                        Collision.HORIZWALL,
                                        a));
                }
            }
            if (pqueue.isEmpty())
                break;
            Collisionpair pair = pqueue.remove();
            pqueue.clear();
            double a = pair.percentage();
            maxpercentage -= a;
            moveObjects(dt * a);
            switch (pair.collisiontype()) {
                case MOOVING: {
                    movable obj1 = pair.o1();
                    movable obj2 = pair.o2();
                    Vector pos1 = obj1.getPosition();
                    Vector pos2 = obj2.getPosition();
                    Vector V = obj1.getDirection();
                    Vector V2 = obj2.getDirection();
                    float M = obj1.getSpeed();
                    float M2 = obj2.getSpeed();
                    float mass = obj1.getWeight();
                    float mass2 = obj2.getWeight();
                    Vector vel = new Vector(V.x() * M, V.y() * M);
                    Vector vel2 = new Vector(V2.x() * M2, V2.y() * M2);
                    Vector newBaseVectorY = new Vector(pos2.x() - pos1.x(), pos2.y() - pos1.y());
                    newBaseVectorY.getMagnitudeAndNormalize();
                    Vector newBaseVectorX = new Vector(newBaseVectorY.y(), newBaseVectorY.x() * -1);
                    float xspeed = vel.x() * newBaseVectorX.x() + vel.y() * newBaseVectorX.y();
                    float yspeed = vel.x() * newBaseVectorY.x() + vel.y() * newBaseVectorY.y();
                    float x2speed = vel2.x() * newBaseVectorX.x() + vel2.y() * newBaseVectorX.y();
                    float y2speed = vel2.x() * newBaseVectorY.x() + vel2.y() * newBaseVectorY.y();
                    float Vy = (((mass - mass2) * yspeed) / (mass + mass2))
                            + ((2 * mass2 * y2speed) / (mass + mass2));
                    float Vy2 = ((2 * mass * yspeed) / (mass + mass2))
                            - (((mass - mass2) * y2speed) / (mass + mass2));
                    float x = xspeed * newBaseVectorX.x() + Vy * newBaseVectorY.x();
                    float y = xspeed * newBaseVectorX.y() + Vy * newBaseVectorY.y();
                    Vector newVelocity = new Vector(x, y);
                    float newSpeed = newVelocity.getMagnitudeAndNormalize();
                    float x2 = x2speed * newBaseVectorX.x() + Vy2 * newBaseVectorY.x();
                    float y2 = x2speed * newBaseVectorX.y() + Vy2 * newBaseVectorY.y();
                    Vector newVelocity2 = new Vector(x2, y2);
                    float newSpeed2 = newVelocity2.getMagnitudeAndNormalize();
                    obj1.setDirection(newVelocity);
                    obj2.setDirection(newVelocity2);
                    obj1.setSpeed(newSpeed);
                    obj2.setSpeed(newSpeed2);
                    break;
                }
                case STATIONARY: {
                    movable obj1 = pair.o1();
                    Vector pos1 = obj1.getPosition();
                    Vector pos2 = pair.pos;
                    Vector V = obj1.getDirection();
                    float M = obj1.getSpeed();
                    Vector vel = new Vector(V.x() * M, V.y() * M);
                    Vector newBaseVectorY = new Vector(pos2.x() - pos1.x(), pos2.y() - pos1.y());
                    newBaseVectorY.getMagnitudeAndNormalize();
                    Vector newBaseVectorX = new Vector(newBaseVectorY.y(), newBaseVectorY.x() * -1);
                    float xspeed = vel.x() * newBaseVectorX.x() + vel.y() * newBaseVectorX.y();
                    float yspeed = vel.x() * newBaseVectorY.x() + vel.y() * newBaseVectorY.y();
                    float Vy = -yspeed;
                    float x = xspeed * newBaseVectorX.x() + Vy * newBaseVectorY.x();
                    float y = xspeed * newBaseVectorX.y() + Vy * newBaseVectorY.y();
                    Vector newVelocity = new Vector(x, y);
                    float newSpeed = newVelocity.getMagnitudeAndNormalize();
                    obj1.setDirection(newVelocity);
                    obj1.setSpeed(newSpeed);
                    break;
                }
                case VERTWALL:
                    if (pair.o1().getPosition().x() < pair.xory())
                        pair.o1()
                                .setDirection(
                                        new Vector(
                                                Math.abs(pair.o1.getDirection().x()) * -1, pair.o1.getDirection().y()));
                    else
                        pair.o1()
                                .setDirection(
                                        new Vector(Math.abs(pair.o1.getDirection().x()), pair.o1.getDirection().y()));
                    break;
                case HORIZWALL:
                    if (pair.o1().getPosition().y() < pair.xory())
                        pair.o1()
                                .setDirection(
                                        new Vector(
                                                pair.o1.getDirection().x(), Math.abs(pair.o1.getDirection().y()) * -1));
                    else
                        pair.o1()
                                .setDirection(
                                        new Vector(pair.o1.getDirection().x(), Math.abs(pair.o1.getDirection().y())));
                    break;
            }
        }
        moveObjects(dt * maxpercentage);
        friction();
    }

    private void friction() {
        for (int i = 0; i < objs.length; i++) {
            objs[i].setSpeed(objs[i].getSpeed() * Friktionskoefficient * objs[i].getWeight());
        }
    }
}
