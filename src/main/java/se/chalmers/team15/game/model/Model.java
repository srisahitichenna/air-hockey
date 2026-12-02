package se.chalmers.team15.game.model;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Random;

public class Model {
  private final int MATCH_LENGTH = 180; // 3 min match length

  private float Friktionskoefficient = 0.99f;
  private final Physics physics = new Physics();

  private final Score score = new Score();
  private final Timer timer = new Timer(MATCH_LENGTH);

  private final Striker[] players = new Striker[2];
  private final movable[] objs = new movable[players.length + 1]; // 1 is number of pucks
  
  private Position[] stationarycoords = new Position[4];
  private float[] stationaryverticalwalls = new float[3];
  private float[] stationaryhorizontalwalls = new float[2];

  public Model() {
    players[0] = new Striker(new Position(1400, 415));
    players[1] = new Striker(new Position(200, 415));
    objs[0] = players[0];
    objs[1] = players[1];
    objs[2] = physics.puck;
    stationarycoords[0] = new Position(100, 350);// left top goal corner
    stationarycoords[1] = new Position(100, 550);// left bottom goal corner
    stationarycoords[2] = new Position(1700, 350);// right top goal corner
    stationarycoords[3] = new Position(1700, 550);// right bottom goal corner
    stationaryverticalwalls[0] = 100;// leftwall
    stationaryverticalwalls[1] = 900;// middlewall
    stationaryverticalwalls[2] = 1700;// rightwall
    stationaryhorizontalwalls[0] = 50;// topwall
    stationaryhorizontalwalls[1] = 850;// bottomwall
  }

  public Rink getRink() {
    return physics.rink;
  }

  public Puck getPuck() {
    return physics.puck;
  }

  public Score getScore() {
    return score;
  }

  public Striker getPlayer1() {
    return players[0];
  }

  public Striker getPlayer2() {
    return players[1];
  }

  public Timer getTimer() {
    return timer;
  }

  private Direction[] inputs = new Direction[2];

  public void setInput(float xVelocity, float yVelocity, int strikernr) {
    this.inputs[strikernr] = new Direction(xVelocity, yVelocity);
  }

  /** Advances the simulation by {@code dt} seconds. */
  public void update(float dt) {

    /* Timer */
    timer.update(dt);

    /* Movement */
    //physics.moveObjects(objs, dt);
    addInputs();
    accurateCollisionsAndMovementWithFriction(dt);
    /* Wall collision */
    //physics.wallCollision(objs, players[0], players[1]);
  
    /* Check goals */
    checkGoals();
    
    /* Striker-Puck collision */
    //physics.hitPuck(players); // Should be player, not objs, because you only need to check player-puck
                              // collision, not puck-puck collision

    /* Friction */
    //physics.friction(objs);

    // put small invisible "striker" on all sharp corners to bounce against
  }

  private void addInputs() {
    for (int i = 0; i < players.length; i++) {
      float dirX = players[i].getDirection().x();
      float dirY = players[i].getDirection().y();
      float speed = players[i].getSpeed();
      Direction velocity = new Direction(dirX * speed + inputs[i].x(), dirY * speed + inputs[i].y());
      players[i].setSpeed(velocity.getMagnitudeAndNormalize());
      players[i].setDirection(velocity);
    }
  }

  private void moveObjects(double dt) {
    for (int i = 0; i < objs.length; i++) {
      Position pos = objs[i].getPosition();
      float dirX = objs[i].getDirection().x();
      float dirY = objs[i].getDirection().y();
      float speed = objs[i].getSpeed();
      objs[i].setPosition(pos.moveBy(new Direction(dirX * speed, dirY * speed), (float)dt));
    }
  }

  private void accurateCollisionsAndMovementWithFriction(float dt){
    record Collisionpair(movable o1, movable o2, Position pos, Float xory, Collision collisiontype, double percentage){}
    PriorityQueue<Collisionpair> pqueue = new PriorityQueue<>(Comparator.comparingDouble(entry -> entry.percentage()));
    movable[] movingobjs = objs;
    double maxpercentage = 1;
    while(true) {
      for(int i = 0; i < movingobjs.length; i++){
        float x1 = movingobjs[i].getPosition().x();
        float y1 = movingobjs[i].getPosition().y();
        Direction v = movingobjs[i].getDirection();
        float vx = v.x();
        float vy = v.y();
        float m = movingobjs[i].getSpeed();
        float r = movingobjs[i].getRadius();
        for (int j = i + 1; j < movingobjs.length; j++){
          Direction v2 = movingobjs[j].getDirection();
          float v2x = v2.x();
          float v2y = v2.y();
          float m2 = movingobjs[j].getSpeed();
          float x3 = movingobjs[j].getPosition().x();
          float y3 = movingobjs[j].getPosition().y();
          float r2 = movingobjs[j].getRadius();
          double C = Math.pow((x3 - x1), 2) + Math.pow((y3 - y1), 2) - Math.pow((r + r2), 2);
          double approaching = (x3 - x1) * (v2x * m2 - vx * m) + (y3 - y1) * (v2y * m2 - vy * m);
          double a = -1;
          if (C <= 0){
            if (approaching < 0)
              a = 0;
          }
          else{
            double A = Math.pow((v2x * m2 * dt - vx * m * dt), 2) + Math.pow((v2y * m2 * dt - vy * m * dt), 2);
            if (A != 0){
              double B = 2 * (x3 - x1) * (v2x * m2 * dt - vx * m * dt) + 2 * (y3 - y1) * (v2y * m2 * dt - vy * m * dt);
              double discriminant = Math.pow(B, 2) - 4 * A * C;
              if (discriminant >= 0){
                double fraction = (-B - Math.sqrt(discriminant)) / (2 * A);
                if (fraction <= maxpercentage && fraction >= 0)
                  a = fraction;
              }
            }
          }
          if (a >= 0){
            pqueue.add(new Collisionpair(movingobjs[i], movingobjs[j], null, null, Collision.MOOVING, a));
          }
        }
        for(int j = 0; j < stationarycoords.length && i == 2; j++){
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
          if (a >= 0){
            Position pos2 = movingobjs[i].getPosition().moveBy(new Direction((float)(vx * m * a), (float)(vy * m * a)), dt);
            float x2 = pos2.x();
            float y2 = pos2.y();
            if (x2 > stationaryverticalwalls[0] && x2 < stationaryverticalwalls[2] && y2 > stationarycoords[0].y() && y2 < stationarycoords[1].y()){
              pqueue.add(new Collisionpair(movingobjs[i], null, stationarycoords[j], null, Collision.STATIONARY, a));
            }
          }
        }
        for(int j = 0; j < stationaryverticalwalls.length; j++){
          if (i == 2 && j == 1)
            continue;
          float wx = stationaryverticalwalls[j];
          float a = 0;
          if (vx > 0)
            a = (wx - x1 - r) / (vx * m * dt);
          else
            a = (wx - x1 + r) / (vx * m * dt);

          float y2 = movingobjs[i].getPosition().moveBy(new Direction(vx * m * a, movingobjs[i].getDirection().y() * m * a), dt).y();
          if (a <= maxpercentage && a > 0 && !(movingobjs[i].getClass() == Puck.class && y2 > stationarycoords[0].y() && y2 < stationarycoords[1].y()))
            pqueue.add(new Collisionpair(movingobjs[i], null, null, stationaryverticalwalls[j], Collision.VERTWALL, a));
        }
        for(int j = 0; j < stationaryhorizontalwalls.length; j++){
          float wy = stationaryhorizontalwalls[j];
          float a = 0;
          if (vy > 0)
            a = (wy - y1 - r) / (vy * m * dt);
          else
            a = (wy - y1 + r) / (vy * m * dt);

          if (a <= maxpercentage && a > 0)
            pqueue.add(new Collisionpair(movingobjs[i], null, null, stationaryhorizontalwalls[j], Collision.HORIZWALL, a));
        }
      }
      if (pqueue.isEmpty())
        break;
      Collisionpair pair = pqueue.remove();
      pqueue.clear();
      double a = pair.percentage();
      maxpercentage -= a;
      moveObjects(dt * a);
      switch(pair.collisiontype()){
        case MOOVING:{
          movable obj1 = pair.o1();
          movable obj2 = pair.o2();
          Position pos1 = obj1.getPosition();
          Position pos2 = obj2.getPosition();
          Direction V = obj1.getDirection();
          Direction V2 = obj2.getDirection();
          float M = obj1.getSpeed();
          float M2 = obj2.getSpeed();
          float mass = obj1.getWeight();
          float mass2 = obj2.getWeight();
          Direction vel = new Direction(V.x() * M, V.y() * M);
          Direction vel2 = new Direction(V2.x() * M2, V2.y() * M2);
          Direction newBaseVectorY = new Direction(pos2.x() - pos1.x(), pos2.y() - pos1.y());
          newBaseVectorY.getMagnitudeAndNormalize();
          Direction newBaseVectorX = new Direction(newBaseVectorY.y(), newBaseVectorY.x() * -1);
          float xspeed = vel.x() * newBaseVectorX.x() + vel.y() * newBaseVectorX.y();
          float yspeed = vel.x() * newBaseVectorY.x() + vel.y() * newBaseVectorY.y();
          float x2speed = vel2.x() * newBaseVectorX.x() + vel2.y() * newBaseVectorX.y();
          float y2speed = vel2.x() * newBaseVectorY.x() + vel2.y() * newBaseVectorY.y();
          float Vy = (((mass - mass2) * yspeed) / (mass + mass2)) + ((2 * mass2 * y2speed) / (mass + mass2));
          float Vy2 = ((2 * mass * yspeed) / (mass + mass2)) - (((mass - mass2) * y2speed) / (mass + mass2));
          float x = xspeed * newBaseVectorX.x() + Vy * newBaseVectorY.x();
          float y = xspeed * newBaseVectorX.y() + Vy * newBaseVectorY.y();
          Direction newVelocity = new Direction(x, y);
          float newSpeed = newVelocity.getMagnitudeAndNormalize();
          float x2 = x2speed * newBaseVectorX.x() + Vy2 * newBaseVectorY.x();
          float y2 = x2speed * newBaseVectorX.y() + Vy2 * newBaseVectorY.y();
          Direction newVelocity2 = new Direction(x2, y2);
          float newSpeed2 = newVelocity2.getMagnitudeAndNormalize();
          obj1.setDirection(newVelocity);
          obj2.setDirection(newVelocity2);
          obj1.setSpeed(newSpeed);
          obj2.setSpeed(newSpeed2);
          break;
        }
        case STATIONARY:{
          movable obj1 = pair.o1();
          Position pos1 = obj1.getPosition();
          Position pos2 = pair.pos;
          Direction V = obj1.getDirection();
          float M = obj1.getSpeed();
          Direction vel = new Direction(V.x() * M, V.y() * M);
          Direction newBaseVectorY = new Direction(pos2.x() - pos1.x(), pos2.y() - pos1.y());
          newBaseVectorY.getMagnitudeAndNormalize();
          Direction newBaseVectorX = new Direction(newBaseVectorY.y(), newBaseVectorY.x() * -1);
          float xspeed = vel.x() * newBaseVectorX.x() + vel.y() * newBaseVectorX.y();
          float yspeed = vel.x() * newBaseVectorY.x() + vel.y() * newBaseVectorY.y();
          float Vy = -yspeed;
          float x = xspeed * newBaseVectorX.x() + Vy * newBaseVectorY.x();
          float y = xspeed * newBaseVectorX.y() + Vy * newBaseVectorY.y();
          Direction newVelocity = new Direction(x, y);
          float newSpeed = newVelocity.getMagnitudeAndNormalize();
          obj1.setDirection(newVelocity);
          obj1.setSpeed(newSpeed);
          break;
        }
        case VERTWALL:
          if (pair.o1().getPosition().x() < pair.xory())
            pair.o1().setDirection(new Direction(Math.abs(pair.o1.getDirection().x()) * -1, pair.o1.getDirection().y()));
          else
            pair.o1().setDirection(new Direction(Math.abs(pair.o1.getDirection().x()), pair.o1.getDirection().y()));
          break;
        case HORIZWALL:
          if (pair.o1().getPosition().y() < pair.xory())
            pair.o1().setDirection(new Direction(pair.o1.getDirection().x(), Math.abs(pair.o1.getDirection().y()) * -1));
          else
            pair.o1().setDirection(new Direction(pair.o1.getDirection().x(), Math.abs(pair.o1.getDirection().y())));
          break;
      }
    }
    moveObjects(dt * maxpercentage);
    friction();
  }

  private <T extends movable> void wallCollision(T[] objects) {
    final int topwall = 50;
    final int middlewall = 900;
    final int bottomwall = 850;
    final int leftwall = 100;
    final int rightwall = 1700;
    final int goalsize = 200;
    for (int i = 0; i < objects.length; i++) {
      float x = objects[i].getPosition().x();
      float y = objects[i].getPosition().y();
      float dirX = objects[i].getDirection().x();
      float dirY = objects[i].getDirection().y();
      float radius = objects[i].getRadius();

      if (y <= topwall + radius) {
        objects[i].setDirection(new Direction(dirX, Math.abs(dirY)));
        objects[i].setPosition(new Position(x, topwall + radius));
      }
      else if (y >= bottomwall - radius) {
        
      }

      if (x <= leftwall + radius && !((y < 450 + goalsize / 2 && y > 450 - goalsize / 2) && objects[i].getClass() == Puck.class)) {
        objects[i].setDirection(new Direction(Math.abs(dirX), dirY));
        objects[i].setPosition(new Position(leftwall + radius, y));
      }
      else if (x >= rightwall - radius && !((y < 450 + goalsize / 2 && y > 450 - goalsize / 2) && objects[i].getClass() == Puck.class)) {
        objects[i].setDirection(new Direction(Math.abs(dirX) * -1, dirY));
        objects[i].setPosition(new Position(rightwall - radius, y));
      }

      if (x >= middlewall - radius && objects[i].equals(getPlayer2())) {
        objects[i].setDirection(new Direction(Math.abs(dirX) * -1, dirY));
        objects[i].setPosition(new Position(middlewall - radius, y));
      }
      else if (x <= middlewall + radius && objects[i].equals(getPlayer1())){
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

  private void friction() {
    for (int i = 0; i < objs.length; i++) {
      objs[i].setSpeed(objs[i].getSpeed() * Friktionskoefficient);
    }
  private void checkGoals() {
    Rink.GoalSide goal = physics.rink.checkGoal(
        physics.puck.getPosition()); // use getPuck().getPosition() if you have no `puck` field
    if (goal == Rink.GoalSide.NONE)
      return;

    if (goal == Rink.GoalSide.LEFT)
      score.addPlayer2(); // right player scored
    else
      score.addPlayer1(); // left player scored

    physics.puck.setPosition(new Position(physics.rink.getCenterX(), physics.rink.getCenterY()));
    physics.puck.setSpeed(0);
  }

  public void startMatch() {
    /* Resets score */
    score.resetScore();

    final float centerY = physics.rink.getCenterY();

    /* Resets puck */
    physics.puck.setPosition(new Position(physics.rink.getCenterX(), centerY));
    physics.puck.setSpeed(0);
    // reset speed of strikers?

    /* Resets strikers with random pos */
    Random random = new Random();
    float y1 = centerY + random.nextInt(-50, 50);
    float y2 = centerY + random.nextInt(-50, 50);
    float quarter = physics.rink.getWidth() / 4f;
    getPlayer1().setPosition(new Position(physics.rink.getRight() - quarter, y1));
    getPlayer2().setPosition(new Position(physics.rink.getLeft() + quarter, y2));

    /* Resets timer, and starts timer */
    timer.resetTimer();
    timer.startTimer();
  }

  public Winner getWinner() {
    if (score.getPlayer1Score() == score.getPlayer2Score()) {
      return Winner.DRAW;
    } else if (score.getPlayer1Score() > score.getPlayer2Score()) {
      return Winner.PLAYER1;
    }
    return Winner.PLAYER2;
  }
}
