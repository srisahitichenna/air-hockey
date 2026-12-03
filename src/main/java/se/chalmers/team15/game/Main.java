// V:
//
// Gameplay: wouldn't mouse controls be more realistic? I understand that this would be difficult
// with two players, but perhaps you could implement an AI opponent? This would increase "Difficulty
// of functionality".
//
// Refactoring: the Physics class has one unreadable method that needs func decomp. Apart from the
// "magic number seven" rule, I also generally have a rule that the whole method should fit on my
// screen.
//
// Design patterns: I can't see any being used yet. State pattern for the game state.
//
// Abstraction: You only have the single Movable interface, which indicates low abstraction. For
// what the
// game currently does, it makes sense. There's no reason to put Players behind an interface for
// example. But if you implement something like powerups, you should definitely create an interface
// for that and implement a few different classes.
//
// Modularisation: the Model package is flat, try nesting it. Objects like Puck and Striker are
// fundamentally different from helper classes like Vector.
//
// Functional decomposition: Refactoring accurateCollisionsAndMovementWithFriction would help you
// here.
//
// Naming: avoid Swedish variable names, use CapitalCase/camelCase where needed.
//
// Documentation: missing for the most part. Instead of writing a comment like "Resets strikers with
// random poss", write a method `resetStrikersRandomly` and give it a docstring (javadoc). Most
// classes (e.g. Striker) should contain a docstring.
//
// Difficulty of functionality: The collision is the most difficult, but since that method is
// difficult to read, I can't say whether the functionality itself is difficult or if it's just the
// code..
//
// Amount of features: what you have right is an MVP, a playable air hockey game, but it doesn't
// have any additional features.
//
//
// Proposed features: power-ups that can be picked up. This would give you more features and allow
// you to implement some design patterns.

package se.chalmers.team15.game;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import se.chalmers.team15.game.controller.Controller;
import se.chalmers.team15.game.model.Model;
import se.chalmers.team15.game.view.View;
import se.chalmers.team15.game.view.WinnerView;

public class Main {
  private static final int SCREEN_WIDTH = 1800;
  private static final int SCREEN_HEIGHT = 900;
  private static final int FRAMES_PER_SECOND = 60;
  private static final String TITLE = "Game";

  public static void main(String[] args) {
    InitWindow(SCREEN_WIDTH, SCREEN_HEIGHT, TITLE);
    SetTargetFPS(FRAMES_PER_SECOND);

    Model model = new Model();
    View view = new View(model);

    // V: Having a separate WinnerView looks weird. UPDATE: you already have a WinnerView inside the
    // View, so why have another one here?..
    WinnerView winnerView = new WinnerView();

    Controller controller =
        new Controller(model, 0, KEY_LEFT, KEY_RIGHT, KEY_UP, KEY_DOWN, winnerView);

    // V: Why do you need two controllers? UPDATE: I know understand that it's for the two separate
    // players, which makes a lot of sense.
    Controller controller2 = new Controller(model, 1, KEY_A, KEY_D, KEY_W, KEY_S, winnerView);

    model.startMatch();

    while (!WindowShouldClose()) {
      float dt = GetFrameTime();
      controller.update();
      controller2.update();
      ClearBackground(BLACK); // V: why is this not inside the View?

      model.update(dt);
      view.update();
    }

    CloseWindow();
  }
}
