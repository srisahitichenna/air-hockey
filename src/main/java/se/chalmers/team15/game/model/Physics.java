package se.chalmers.team15.game.model;

import java.util.Comparator;
import java.util.PriorityQueue;

// V: This really needs a docstring. What responsibilities does this class have? That should also be
// reflected in its name. Is it a `CollisionHandler`?
public class Physics {
  private final float frictionCoefficient = 0.997f;
  private final float maxSpeed = 1000f;
  
  public final Rink rink = new Rink(100, 50, 1600, 800, 80);
  public final Puck puck = new Puck(900, rink.getCenterY());

  private final Movable[] objects;
  private Vector[] corners = new Vector[4];
  private float[] verticalWalls = new float[3];
  private float[] horizontalWalls = new float[2];

  public Physics(Movable[] objects) {
    this.objects = objects;

    corners[0] = new Vector(100, 350); // left top goal corner
    corners[1] = new Vector(100, 550); // left bottom goal corner
    corners[2] = new Vector(1700, 350); // right top goal corner
    corners[3] = new Vector(1700, 550); // right bottom goal corner
    verticalWalls[0] = 100; // leftwall
    verticalWalls[1] = 900; // middlewall
    verticalWalls[2] = 1700; // rightwall
    horizontalWalls[0] = 50; // topwall
    horizontalWalls[1] = 850; // bottomwall
  }

  public Rink getRink() {
    return rink;
  }

  public Puck getPuck() {
    return puck;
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
          if (objects[i].getSpeed() > maxSpeed)
              objects[i].setSpeed(maxSpeed);
          else
              objects[i].setSpeed(objects[i].getSpeed() * frictionCoefficient * objects[i].getWeight());
      }
  }

  // V: This function would benefit from some refactoring...
  // As a rule-of-thumb, think that the reader cannot hold more than seven things in their memory at
  // a given time: <https://en.wikipedia.org/wiki/The_Magical_Number_Seven,_Plus_or_Minus_Two>. This
  // function definitely has more than seven things happening...
  
  // DELA UPP I
  // CHECK COLLISSIONS -> CHECK1 - 4
  // COLLIDE1234 or COLLIDE -> COLLISION1 - 4
  // HA EN GLOBAL COLLISIONPRIORITYQUEUE
    private record CollisionPair(Movable o1, Movable o2, Vector pos, Float xory, Collision collisionType, double percentage)
    private PriorityQueue<CollisionPair> pqueue = new PriorityQueue<>(Comparator.comparingDouble(entry -> entry.percentage()));
    public void oldassshit(float dt) {
        
        double maxPercentage = 1;
        while (true) {
            checkForCollisions();
            if (pqueue.isEmpty())
                break;
            CollisionPair pair = pqueue.remove();
            pqueue.clear();
            double a = pair.percentage();
            maxPercentage -= a;
            moveObjects(dt * a);
            doCollisions(pair);
        }
        moveObjects(dt * maxPercentage);
        friction();
    }

    public void checkForCollisions(){
        checkMovingCollision();
        checkCornerCollision();
        checkVerticalWallCollision();
        checkHorizontalWallCollision();
    }

    public void checkMovingCollision(double maxPercentage){
        for (int i = 0; i < objects.length; i++) {
            for (int j = i + 1; j < objects.length; j++) {
                float x1 = objects[i].getPosition().x();
                float y1 = objects[i].getPosition().y();
                Vector v = objects[i].getDirection();
                float vx = v.x();
                float vy = v.y();
                float m = objects[i].getSpeed();
                float r = objects[i].getRadius();
                Vector v2 = objects[j].getDirection();
                float v2x = v2.x();
                float v2y = v2.y();
                float m2 = objects[j].getSpeed();
                float x3 = objects[j].getPosition().x();
                float y3 = objects[j].getPosition().y();
                float r2 = objects[j].getRadius();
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
                            if (fraction <= maxPercentage && fraction >= 0)
                                a = fraction;
                        }
                    }
                }
                if (a >= 0) {
                    pqueue.add(new CollisionPair(objects[i], objects[j], null, null, Collision.MOVING, a));
                }
            }
        }
    }

    public void checkCornerCollision(double maxPercentage){
        for (int i = 0; i < objects.length; i++) {
            for (int j = 0; j < corners.length && i == 2; j++) {
                float x1 = objects[i].getPosition().x();
                float y1 = objects[i].getPosition().y();
                Vector v = objects[i].getDirection();
                float vx = v.x();
                float vy = v.y();
                float m = objects[i].getSpeed();
                float r = objects[i].getRadius();
                float x3 = corners[j].x();
                float y3 = corners[j].y();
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
                            if (fraction <= maxPercentage && fraction >= 0)
                                a = fraction;
                        }
                    }
                }
                if (a >= 0) {
                    Vector pos2 = objects[i].getPosition()
                            .moveBy(new Vector((float) (vx * m * a), (float) (vy * m * a)), dt);
                    float x2 = pos2.x();
                    float y2 = pos2.y();
                    if (x2 > verticalWalls[0] && x2 < verticalWalls[2]
                            && y2 > corners[0].y() && y2 < corners[1].y()) {
                        pqueue.add(new CollisionPair(objects[i], null, corners[j], null,
                                Collision.STATIONARY, a));
                    }
                }
            }
        }
    }

    public void checkVerticalWallCollision(double maxPercentage){
        for (int i = 0; i < objects.length; i++) {
            for (int j = 0; j < verticalWalls.length; j++) {
                float x1 = objects[i].getPosition().x();
                float y1 = objects[i].getPosition().y();
                Vector v = objects[i].getDirection();
                float vx = v.x();
                float vy = v.y();
                float m = objects[i].getSpeed();
                float r = objects[i].getRadius(); 
                if (i == 2 && j == 1)
                    continue;
                float wx = verticalWalls[j];
                float a = 0;
                if (vx > 0)
                    a = (wx - x1 - r) / (vx * m * dt);
                else
                    a = (wx - x1 + r) / (vx * m * dt);

                float y2 = objects[i].getPosition()
                        .moveBy(new Vector(vx * m * a, objects[i].getDirection().y() * m * a), dt).y();
                if (a <= maxPercentage && a > 0 && !(objects[i].getClass() == Puck.class
                        && y2 > corners[0].y() && y2 < corners[1].y()))
                    pqueue.add(new CollisionPair(objects[i], null, null, verticalWalls[j],
                            Collision.VERTWALL, a));
            }
        }
    }

    public void checkHorizontalWallCollision(double maxPercentage){
        for (int i = 0; i < objects.length; i++) {
            for (int j = 0; j < horizontalWalls.length; j++) {
                float x1 = objects[i].getPosition().x();
                float y1 = objects[i].getPosition().y();
                Vector v = objects[i].getDirection();
                float vx = v.x();
                float vy = v.y();
                float m = objects[i].getSpeed();
                float r = objects[i].getRadius(); 
                float wy = horizontalWalls[j];
                float a = 0;
                if (vy > 0)
                    a = (wy - y1 - r) / (vy * m * dt);
                else
                    a = (wy - y1 + r) / (vy * m * dt);

                if (a <= maxPercentage && a > 0)
                    pqueue.add(new CollisionPair(objects[i], null, null, horizontalWalls[j], Collision.HORIZWALL, a));
            }
        }
    }

    public void doCollisions(CollisionPair pair){
        switch (pair.collisionType) {
            case MOVING:
                collideMoving(pair.o1(), pair.o2());
                break;
            case CORNER:
                collideCorners(pair.o1(), pair.pos());
                break;
            case VERTICAL:
                collideVerticalWalls(pair.o1(), pair.xory());
                break;
            case HORIZONTAL:
                collideHorizontalWalls(pair.o1(), pair.xory());
                break;
        }
    }

    private void collideMoving(Movable obj1, Movable obj2){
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
        float Vy = (((mass - mass2) * yspeed) / (mass + mass2)) + ((2 * mass2 * y2speed) / (mass + mass2));
        float Vy2 = ((2 * mass * yspeed) / (mass + mass2)) - (((mass - mass2) * y2speed) / (mass + mass2));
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
    }

    private void collideCorners(Movable obj1, Vector pos2){
        Vector pos1 = obj1.getPosition();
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
    }
    private void collideVerticalWalls(Movable o1, Float x){
        if (o1.getPosition().x() < x)
            o1.setDirection(new Vector(Math.abs(o1.getDirection().x()) * -1, o1.getDirection().y()));
        else
            o1.setDirection(new Vector(Math.abs(o1.getDirection().x()), o1.getDirection().y()));
    }
    
    private void collideHorizontalWalls(Movable o1, Float y) {
        if (o1.getPosition().y() < y)
            o1.setDirection(new Vector(o1.getDirection().x(), Math.abs(o1.getDirection().y()) * -1));
        else
            o1.setDirection(new Vector(o1.getDirection().x(), Math.abs(o1.getDirection().y())));
    }
}
