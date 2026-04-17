import java.awt.*;

/**
 * Represents a single pipe obstacle (top + bottom pair).
 * Handles its own movement and rendering.
 */
public class Pipe {

    // ── Constants ─────────────────────────────────────────────────────────────
    public static final int WIDTH    = 68;
    public static final int GAP      = 155;
    public static final int SPEED    = 3;
    public static final int CAP_H    = 28;
    public static final int CAP_EXTRA = 6;

    // ── Colors ────────────────────────────────────────────────────────────────
    private static final Color GREEN     = new Color(0x56C935);
    private static final Color DARK      = new Color(0x3DAA1E);
    private static final Color HIGHLIGHT = new Color(255, 255, 255, 60);

    // ── State ─────────────────────────────────────────────────────────────────
    private int x;
    private final int gapY;
    private boolean scored = false;

    // ── Constructor ───────────────────────────────────────────────────────────
    public Pipe(int startX, int gapY) {
        this.x    = startX;
        this.gapY = gapY;
    }

    // ── Update ────────────────────────────────────────────────────────────────
    public void move() {
        x -= SPEED;
    }

    public boolean isOffScreen() {
        return x + WIDTH < 0;
    }

    // ── Collision ─────────────────────────────────────────────────────────────
    public boolean collidesWith(Rectangle birdBox) {
        Rectangle topPipe    = new Rectangle(x, 0, WIDTH, gapY);
        Rectangle bottomPipe = new Rectangle(x, gapY + GAP, WIDTH, 2000);
        return birdBox.intersects(topPipe) || birdBox.intersects(bottomPipe);
    }

    public boolean isCrossedBy(double birdX) {
        return !scored && (x + WIDTH) < birdX;
    }

    // ── Rendering ─────────────────────────────────────────────────────────────
    public void draw(Graphics2D g, int screenHeight, int groundHeight) {
        int bottomY = gapY + GAP;
        int bottomH = screenHeight - groundHeight - bottomY;
        drawSinglePipe(g, x, 0,       WIDTH, gapY,    false);
        drawSinglePipe(g, x, bottomY, WIDTH, bottomH, true);
    }

    private void drawSinglePipe(Graphics2D g, int px, int py, int pw, int ph, boolean bottom) {
        GradientPaint grad = new GradientPaint(px, 0, GREEN, px + pw, 0, DARK);

        g.setPaint(grad);
        g.fillRect(px, py, pw, ph);

        g.setColor(HIGHLIGHT);
        g.fillRect(px + 6, py, 10, ph);

        // Cap
        int capY = bottom ? py : py + ph - CAP_H;
        g.setPaint(grad);
        g.fillRect(px - CAP_EXTRA, capY, pw + CAP_EXTRA * 2, CAP_H);

        g.setColor(HIGHLIGHT);
        g.fillRect(px - CAP_EXTRA + 6, capY, 10, CAP_H);

        // Outline
        g.setColor(DARK);
        g.setStroke(new BasicStroke(2));
        g.drawRect(px, py, pw, ph);
        g.drawRect(px - CAP_EXTRA, capY, pw + CAP_EXTRA * 2, CAP_H);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public int getX()         { return x; }
    public boolean isScored() { return scored; }
    public void markScored()  { scored = true; }
}
