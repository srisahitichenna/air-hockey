package se.chalmers.team15.game.model;

import java.util.Comparator;
import java.util.PriorityQueue;

// V: This really needs a docstring. What responsibilities does this class have? That should also be
// reflected in its name. Is it a `CollisionHandler`?
public class Physics {
  private final float frictionCoefficient = 0.997f;
  private final float maxSpeed = 1000f;
  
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
  
    private record CollisionPair(Movable o1, Movable o2, Vector pos, Float xory, Collision collisionType, double percentage){}
    private PriorityQueue<CollisionPair> pqueue = new PriorityQueue<>(Comparator.comparingDouble(entry -> entry.percentage()));

    public void update(float dt) {
        double maxFrameFraction = 1;                    // used to limit calculations to within the current frame
        checkForCollisions(maxFrameFraction, dt);       // predicts and adds all next collissions within this frame to a priorityqueue
        while (!pqueue.isEmpty()) {                     // ends collission logic when all collissions this frame have occured
            CollisionPair pair = pqueue.remove();       // takes earliest collission predicted
            double frameFraction = pair.percentage();   // how much of the frame passes before the collission should happen
            maxFrameFraction -= frameFraction;          // from now on searching within the rest of the frame
            moveObjects(dt * frameFraction);            // move objects to the point of collission
            doCollisions(pair);                         // changes objects's directions and speeds accurately based on conditions during collission
            pqueue.clear();                             // clear queue to search for next collission with the last one in mind
            checkForCollisions(maxFrameFraction, dt);   // predicts and adds all next collissions within this frame to a priorityqueue
        }
        moveObjects(dt * maxFrameFraction);             // moves objects the rest of the frame where no collissions occur
        friction();                                     // applies friction to slow down all objects after they have moved
    }


    private void checkForCollisions(double maxFrameFraction, float dt){ // splits prediction between collission types
        checkMovingCollision(maxFrameFraction, dt);
        checkCornerCollision(maxFrameFraction, dt);
        checkVerticalWallCollision(maxFrameFraction, dt);
        checkHorizontalWallCollision(maxFrameFraction, dt);
    }

    private void checkMovingCollision(double maxFrameFraction, float dt){
        for (int i = 0; i < objects.length; i++) {
            for (int j = i + 1; j < objects.length; j++) {
                float x1 = objects[i].getPosition().x();
                float y1 = objects[i].getPosition().y();
                float vx = objects[i].getDirection().x();
                float vy = objects[i].getDirection().y();
                float m = objects[i].getSpeed();
                float r = objects[i].getRadius();
                float v2x = objects[j].getDirection().x();
                float v2y = objects[j].getDirection().y();
                float m2 = objects[j].getSpeed();
                float x3 = objects[j].getPosition().x();
                float y3 = objects[j].getPosition().y();
                float r2 = objects[j].getRadius();
                double C = Math.pow((x3 - x1), 2) + Math.pow((y3 - y1), 2) - Math.pow((r + r2), 2);
                double approaching = (x3 - x1) * (v2x * m2 - vx * m) + (y3 - y1) * (v2y * m2 - vy * m);
                double frameFraction = -1;
                if (C <= 0) {
                    if (approaching < 0)
                        frameFraction = 0;
                } else {
                    double A = Math.pow((v2x * m2 * dt - vx * m * dt), 2) + Math.pow((v2y * m2 * dt - vy * m * dt), 2);
                    if (A != 0) {
                        double B = 2 * (x3 - x1) * (v2x * m2 * dt - vx * m * dt) + 2 * (y3 - y1) * (v2y * m2 * dt - vy * m * dt);
                        double discriminant = Math.pow(B, 2) - 4 * A * C;
                        if (discriminant >= 0) {
                            double fraction = (-B - Math.sqrt(discriminant)) / (2 * A);
                            if (fraction <= maxFrameFraction && fraction >= 0)
                                frameFraction = fraction;
                        }
                    }   // C, A and B are from the quadratic formula and calculated in order,
                }       // checking that they have valid values each time.
                        // The entire equation calculates the fraction of how much of the movement
                        // that is supposed to happen this frame is needed for a collission to occur
                        // between two moving objects
                if (frameFraction >= 0) {
                    pqueue.add(new CollisionPair(objects[i], objects[j], null, null, Collision.MOVING, frameFraction));
                }
            }
        }
    }

    public void checkCornerCollision(double maxFrameFraction, float dt){
        for (int i = 0; i < objects.length; i++) {
            for (int j = 0; j < corners.length && i == 2; j++) {
                float x1 = objects[i].getPosition().x();
                float y1 = objects[i].getPosition().y();
                float vx = objects[i].getDirection().x();
                float vy = objects[i].getDirection().y();
                float m = objects[i].getSpeed();
                float r = objects[i].getRadius();
                float x3 = corners[j].x();
                float y3 = corners[j].y();
                double C = Math.pow((x3 - x1), 2) + Math.pow((y3 - y1), 2) - Math.pow((r), 2);
                double approaching = (x3 - x1) * (-vx * m) + (y3 - y1) * (-vy * m);
                double frameFraction = -1;
                if (C <= 0) {
                    if (approaching < 0)
                        frameFraction = 0;
                } else {
                    double A = Math.pow(m * dt, 2) * (Math.pow(vx, 2) + Math.pow(vy, 2));
                    if (A != 0) {
                        double B = -2 * m * dt * (vx * (x3 - x1) + vy * (y3 - y1));
                        double discriminant = Math.pow(B, 2) - 4 * A * C;
                        if (discriminant >= 0) {
                            double fraction = (-B - Math.sqrt(discriminant)) / (2 * A);
                            if (fraction <= maxFrameFraction && fraction >= 0)
                                frameFraction = fraction;
                        }
                    }       // C, A and B are from the quadratic formula and calculated in order,
                }           // checking that they have valid values each time.
                            // The entire equation calculates the fraction of how much of the movement
                            // that is supposed to happen this frame is needed for a collission to occur
                            // between a moving object and a corner
                if (frameFraction >= 0) {
                    Vector pos2 = objects[i].getPosition().moveBy(new Vector((float) (vx * m * frameFraction), (float) (vy * m * frameFraction)), dt);
                    float x2 = pos2.x();
                    float y2 = pos2.y();    // make sure a corner isn't hit when a wall should be hit
                    if (x2 > verticalWalls[0] && x2 < verticalWalls[2] && y2 > horizontalWalls[2] && y2 < horizontalWalls[3]) {
                        pqueue.add(new CollisionPair(objects[i], null, corners[j], null, Collision.CORNER, frameFraction));
                    }
                }
            }
        }
    }

    public void checkVerticalWallCollision(double maxFrameFraction, float dt){
        for (int i = 0; i < objects.length; i++) {
            for (int j = 0; j < verticalWalls.length; j++) {
                float x1 = objects[i].getPosition().x();
                float vx = objects[i].getDirection().x();
                float m = objects[i].getSpeed();
                float r = objects[i].getRadius(); 
                if (i == 2 && j == 1)
                    continue;
                float wx = verticalWalls[j];
                float frameFraction = 0;
                if (vx > 0)
                    frameFraction = (wx - x1 - r) / (vx * m * dt);
                else
                    frameFraction = (wx - x1 + r) / (vx * m * dt);
    // the puck ignores the middle wall and can pass through the side walls when entering the goal
                float y2 = objects[i].getPosition().moveBy(new Vector(vx * m * frameFraction, objects[i].getDirection().y() * m * frameFraction), dt).y();
                if (frameFraction <= maxFrameFraction && frameFraction > 0 && !(objects[i].getClass() == Puck.class && y2 > horizontalWalls[2] && y2 < horizontalWalls[3]))
                    pqueue.add(new CollisionPair(objects[i], null, null, verticalWalls[j], Collision.VERTICAL, frameFraction));
            }
        }
    }

    public void checkHorizontalWallCollision(double maxFrameFraction, float dt){
        for (int i = 0; i < objects.length; i++) {
            for (int j = 0; j < horizontalWalls.length; j++) {
                float y1 = objects[i].getPosition().y();
                float vy = objects[i].getDirection().y();
                float m = objects[i].getSpeed();
                float r = objects[i].getRadius(); 
                float wy = horizontalWalls[j];
                float frameFraction = 0;
                if (vy > 0)
                    frameFraction = (wy - y1 - r) / (vy * m * dt);
                else
                    frameFraction = (wy - y1 + r) / (vy * m * dt);
    // only objects inside the goal hit the goal walls
                float x2 = objects[i].getPosition().moveBy(new Vector(objects[i].getDirection().x() * m * frameFraction, vy * m * frameFraction), dt).x();
                if (frameFraction <= maxFrameFraction && frameFraction > 0  && !(x2 > verticalWalls[0] && x2 < verticalWalls[2] && j >= 2))
                    pqueue.add(new CollisionPair(objects[i], null, null, horizontalWalls[j], Collision.HORIZONTAL, frameFraction));
            }
        }
    }

    public void doCollisions(CollisionPair pair){ // splits collission between types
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
        Vector newBaseVectorY = new Vector(pos2.x() - pos1.x(), pos2.y() - pos1.y());//vector from obj1 to obj2
        newBaseVectorY.getMagnitudeAndNormalize();
        Vector newBaseVectorX = new Vector(newBaseVectorY.y(), newBaseVectorY.x() * -1);
        float xspeed = vel.x() * newBaseVectorX.x() + vel.y() * newBaseVectorX.y(); // project 1st obj's velocity onto vector
        float yspeed = vel.x() * newBaseVectorY.x() + vel.y() * newBaseVectorY.y(); // project 1st obj's velocity onto vector
        float x2speed = vel2.x() * newBaseVectorX.x() + vel2.y() * newBaseVectorX.y(); // project 2nd obj's velocity onto vector
        float y2speed = vel2.x() * newBaseVectorY.x() + vel2.y() * newBaseVectorY.y(); // project 2nd obj's velocity onto vector
        float Vy = (((mass - mass2) * yspeed) / (mass + mass2)) + ((2 * mass2 * y2speed) / (mass + mass2)); // calculate 1st velocity after collission
        float Vy2 = ((2 * mass * yspeed) / (mass + mass2)) - (((mass - mass2) * y2speed) / (mass + mass2)); // calculate 2nd velocity after collission
        float x = xspeed * newBaseVectorX.x() + Vy * newBaseVectorY.x(); // translate 1st obj's velocity back to world
        float y = xspeed * newBaseVectorX.y() + Vy * newBaseVectorY.y(); // translate 2nd obj's velocity back to world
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
    private void collideVerticalWalls(Movable o1, Float x){     // inverts x direction
        if (o1.getPosition().x() < x)
            o1.setDirection(new Vector(Math.abs(o1.getDirection().x()) * -1, o1.getDirection().y()));
        else
            o1.setDirection(new Vector(Math.abs(o1.getDirection().x()), o1.getDirection().y()));
    }
    
    private void collideHorizontalWalls(Movable o1, Float y) {  // inverts y direction
        if (o1.getPosition().y() < y)
            o1.setDirection(new Vector(o1.getDirection().x(), Math.abs(o1.getDirection().y()) * -1));
        else
            o1.setDirection(new Vector(o1.getDirection().x(), Math.abs(o1.getDirection().y())));
    }
}
