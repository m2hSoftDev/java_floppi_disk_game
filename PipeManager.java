import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Manages the lifecycle of all pipes: spawning, moving, removing, scoring.
 */
public class PipeManager {

    private static final int PIPE_INTERVAL = 90; // frames between spawns
    private static final int MIN_GAP_Y     = 140;

    private final int screenWidth;
    private final int screenHeight;
    private final int groundHeight;

    private final List<Pipe> pipes = new ArrayList<>();
    private final Random rng = new Random();
    private int frameCount = 0;

    public PipeManager(int screenWidth, int screenHeight, int groundHeight) {
        this.screenWidth  = screenWidth;
        this.screenHeight = screenHeight;
        this.groundHeight = groundHeight;
    }

    // ── Update ────────────────────────────────────────────────────────────────
    public void update() {
        frameCount++;

        if (frameCount % PIPE_INTERVAL == 0) {
            spawnPipe();
        }

        for (Pipe p : pipes) p.move();

        pipes.removeIf(Pipe::isOffScreen);
    }

    private void spawnPipe() {
        int maxGapY = screenHeight - groundHeight - Pipe.GAP - 180;
        int gapY = MIN_GAP_Y + rng.nextInt(maxGapY - MIN_GAP_Y);
        pipes.add(new Pipe(screenWidth + 10, gapY));
    }

    // ── Scoring ───────────────────────────────────────────────────────────────
    /**
     * Returns how many pipes the bird crossed this frame (0 or 1).
     */
    public int countNewlyCrossed(double birdX) {
        int count = 0;
        for (Pipe p : pipes) {
            if (p.isCrossedBy(birdX)) {
                p.markScored();
                count++;
            }
        }
        return count;
    }

    // ── Collision ─────────────────────────────────────────────────────────────
    public boolean anyCollidesWith(Rectangle birdBox) {
        for (Pipe p : pipes) {
            if (p.collidesWith(birdBox)) return true;
        }
        return false;
    }

    // ── Rendering ─────────────────────────────────────────────────────────────
    public void draw(Graphics2D g) {
        for (Pipe p : pipes) p.draw(g, screenHeight, groundHeight);
    }

    // ── Reset ─────────────────────────────────────────────────────────────────
    public void reset() {
        pipes.clear();
        frameCount = 0;
    }
}
