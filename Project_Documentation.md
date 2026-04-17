# Java Flappy Bird — Technical Documentation

This document provides a comprehensive, line-by-line explanation of the "Java Floppi Project" codebase.

---

## 🏗️ Project Architecture Overview

The project follows a **Delegation-based Architecture**. Instead of one giant file, the game is broken into specific "Domain Objects" that each handle one concern:

*   **Entry Point**: `FlappyBird.java`
*   **State Management**: `GameState.java` and `GamePanel.java`
*   **Physics & Entities**: `Bird.java`, `Pipe.java`, and `PipeManager.java`
*   **Environment**: `Background.java`
*   **Logic & UI**: `ScoreTracker.java` and `HUD.java`

---

## 📝 File-by-File Details

### 1. FlappyBird.java
**Responsibility:** The Application Launcher. It creates the OS window (`JFrame`).

| Line | Explanation |
| :--- | :--- |
| 11 | Creates the main window labeled "Flappy Bird". |
| 12 | Initialises the `GamePanel` (the heart of the game). |
| 15 | `pack()` ensures the window is exactly the size of the game content. |
| 18 | Centers the window on your monitor. |
| 21 | Forces the game to focus so keyboard input works immediately. |

---

### 2. GameState.java
**Responsibility:** Defines the possible global states of the application.

*   `WAITING`: The start screen.
*   `PLAYING`: Active physics and scoring.
*   `DEAD`: Collision detected; game-over logic active.

---

### 3. Bird.java
**Responsibility:** Manages the player's bird entity, physics, and rendering.

| Section | Logic |
| :--- | :--- |
| **Constants** | Defines `GRAVITY` (0.55), `JUMP_VEL` (-10), and tilt angles (-30 to 90 degrees). |
| **update()** | Every frame: `velocityY += GRAVITY`. The bird's `y` increases by velocity. |
| **jump()** | Resets `velocityY` to -10, launching the bird upward. |
| **getHitbox()** | Returns a rectangle slightly smaller than the bird for fair collision detection. |
| **draw()** | Uses `Graphics2D` to rotate the bird based on its current velocity. |

---

### 4. GamePanel.java
**Responsibility:** The Orchestrator. It runs the game loop and connects all other classes.

| Section | Logic |
| :--- | :--- |
| **Timer** | Runs at 16ms intervals (~60 FPS). Every tick triggers `actionPerformed`. |
| **actionPerformed** | Updates the bird and pipes only if state is `PLAYING`. Calls `repaint()`. |
| **handleJump()** | Routes spacebars/clicks. Restarts the game if the bird is `DEAD`. |
| **paintComponent** | The "Canvas". Draws the layers in order: Sky -> Clouds -> Pipes -> Ground -> Bird -> HUD. |

---

### 5. Background.java
**Responsibility:** Visual environment and scrolling logic.

*   **Sky**: A vertical gradient from `0x55BCEF` to `0xA8DFF5`.
*   **Clouds**: An array of pre-defined circles that loop horizontally at 1/4th the game speed (parallax).
*   **Ground**: Draws a scrolling dirt layer and a grass layer. The scrolling is synced with pipe speed.

---

### 6. Pipe.java
**Responsibility:** A single vertical obstacle pair.

*   **Collision**: uses `intersects()` to check if the bird's hitbox enters the top or bottom pipe area.
*   **Rendering**: Uses a `GradientPaint` to make the pipes look 3D (cylindrical).
*   **Scoring**: Checks if the bird's `X` has passed the pipe's `X + Width`.

---

### 7. PipeManager.java
**Responsibility:** Spawning and memory management of obstacles.

*   **Spawn Logic**: A new pipe is created every 90 frames.
*   **Randomisation**: The vertical gap position is randomised, ensuring it's never too high or too low for the player to reach.
*   **Cleanup**: Automatically removes pipe objects from the `List` once they leave the screen left side.

---

### 8. ScoreTracker.java
**Responsibility:** Session data and achievements.

*   **High Score**: Persists as long as the application is open.
*   **Medals**:
    *   **Bronze**: 5 points
    *   **Silver**: 10 points
    *   **Gold**: 20 points
    *   **Platinum**: 30 points

---

### 9. HUD.java
**Responsibility:** Heads-Up Display (User Interface).

*   **Animations**: Handles the semi-transparent black overlay when the player loses.
*   **Fonts**: Uses "Arial Black" for the bold, classic arcade look.
*   **Shadows**: All text is drawn twice (once in black shadow, once in color) for readability against complex backgrounds.

---

## 🛠️ Key Programming Concepts Used

1.  **Encapsulation**: Classes like `Bird` and `Pipe` keep their variables `private` and only expose what's necessary through methods.
2.  **Concurrency**: Uses the Swing Event Dispatch Thread (EDT) for thread-safe UI rendering.
3.  **Vector Graphics**: Uses `java.awt.Graphics2D` instead of images, allowing for procedural rendering (math-based drawing).
