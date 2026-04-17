import java.awt.*;

/**
 * Renders the scrolling sky, clouds, and ground layers.
 */
public class Background {

    // ── Colors ────────────────────────────────────────────────────────────────
    private static final Color SKY_TOP    = new Color(0x55BCEF);
    private static final Color SKY_BOT    = new Color(0xA8DFF5);
    private static final Color GROUND_COL = new Color(0xDEB887);
    private static final Color GROUND_STR = new Color(0xC8A870);
    private static final Color GRASS_MAIN = new Color(0x7EC850);
    private static final Color GRASS_DARK = new Color(0x5DB340);
    private static final Color CLOUD      = new Color(255, 255, 255, 200);
    private static final Color SHADOW     = new Color(0, 0, 0, 40);

    // ── Cloud positions (relative, looped) ───────────────────────────────────
    private static final int[] CLOUD_X = {30, 150, 310, 420};
    private static final int[] CLOUD_Y = {60,  90,  55,  80};
    private static final int[] CLOUD_R = {45,  35,  50,  38};

    // ── Dimensions ────────────────────────────────────────────────────────────
    private final int width;
    private final int height;
    public final int groundHeight;

    // ── Scroll offsets ────────────────────────────────────────────────────────
    private int bgScroll     = 0;
    private int groundScroll = 0;

    public Background(int width, int height, int groundHeight) {
        this.width        = width;
        this.height       = height;
        this.groundHeight = groundHeight;
    }

    // ── Update ────────────────────────────────────────────────────────────────
    public void scroll() {
        bgScroll     = (bgScroll + 1) % width;
        groundScroll = (groundScroll + Pipe.SPEED + 1) % 48;
    }

    // ── Rendering ─────────────────────────────────────────────────────────────
    public void drawSky(Graphics2D g) {
        GradientPaint sky = new GradientPaint(0, 0, SKY_TOP, 0, height - groundHeight, SKY_BOT);
        g.setPaint(sky);
        g.fillRect(0, 0, width, height - groundHeight);
    }

    public void drawClouds(Graphics2D g) {
        g.setColor(CLOUD);
        for (int i = 0; i < CLOUD_X.length; i++) {
            int cx = (CLOUD_X[i] - bgScroll / 4 + width) % width;
            drawCloud(g, cx, CLOUD_Y[i], CLOUD_R[i]);
        }
    }

    private void drawCloud(Graphics2D g, int x, int y, int r) {
        g.fillOval(x,         y,       r * 2, r);
        g.fillOval(x + r / 2, y - r/2, r,     r);
        g.fillOval(x + r,     y,       r * 2, r);
    }

    public void drawGround(Graphics2D g) {
        // Dirt
        g.setColor(GROUND_COL);
        g.fillRect(0, height - groundHeight, width, groundHeight);

        // Stripe pattern
        g.setColor(GROUND_STR);
        for (int x = -groundScroll; x < width + 50; x += 48) {
            g.fillRect(x, height - groundHeight, 24, 12);
        }

        // Top edge shadow
        g.setColor(SHADOW);
        g.fillRect(0, height - groundHeight, width, 4);

        // Grass
        g.setColor(GRASS_MAIN);
        g.fillRect(0, height - groundHeight, width, 12);

        g.setColor(GRASS_DARK);
        for (int x = -groundScroll; x < width + 50; x += 48) {
            g.fillRect(x, height - groundHeight, 24, 12);
        }
    }
}
