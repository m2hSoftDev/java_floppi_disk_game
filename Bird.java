import java.awt.*;

/**
 * Represents the player-controlled bird entity.
 * Handles its own physics, rendering, and state.
 */
public class Bird {

    // ── Constants ─────────────────────────────────────────────────────────────
    public static final int WIDTH  = 40;
    public static final int HEIGHT = 30;

    private static final double GRAVITY   =  0.55;
    private static final double JUMP_VEL  = -10.0;
    private static final double MAX_ANGLE =  90.0;
    private static final double MIN_ANGLE = -30.0;

    // ── Colors ────────────────────────────────────────────────────────────────
    private static final Color BODY_COLOR  = new Color(0xFFD700);
    private static final Color WING_COLOR  = new Color(0xFFA500);
    private static final Color EYE_WHITE   = Color.WHITE;
    private static final Color EYE_PUPIL   = Color.BLACK;
    private static final Color BEAK_COLOR  = new Color(0xFF6B35);
    private static final Color BEAK_DARK   = new Color(0xCC4400);
    private static final Color BELLY_COLOR = new Color(255, 220, 100);
    private static final Color SHADOW      = new Color(0, 0, 0, 30);

    // ── State ─────────────────────────────────────────────────────────────────
    private double x, y, velocityY, angle;
    private final double startX, startY;

    // ── Wing animation ────────────────────────────────────────────────────────
    private int wingFrame = 0;
    private int wingTick  = 0;

    // ── Constructor ───────────────────────────────────────────────────────────
    public Bird(double startX, double startY) {
        this.startX = startX;
        this.startY = startY;
        reset();
    }

    // ── Physics ───────────────────────────────────────────────────────────────
    public void update() {
        velocityY += GRAVITY;
        y += velocityY;
        angle = Math.max(MIN_ANGLE, Math.min(MAX_ANGLE, velocityY * 5));

        if (y < 0) {
            y = 0;
            velocityY = 0;
        }
    }

    public void jump() {
        velocityY = JUMP_VEL;
    }

    public void animateWings() {
        wingTick++;
        if (wingTick % 8 == 0) {
            wingFrame = (wingFrame + 1) % 3;
        }
    }

    public void reset() {
        x = startX;
        y = startY;
        velocityY = 0;
        angle = 0;
    }

    // ── Hitbox ────────────────────────────────────────────────────────────────
    public Rectangle getHitbox() {
        return new Rectangle((int) x + 6, (int) y + 4, WIDTH - 12, HEIGHT - 8);
    }

    // ── Rendering ─────────────────────────────────────────────────────────────
    public void draw(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int cx = (int) x + WIDTH / 2;
        int cy = (int) y + HEIGHT / 2;

        g2.translate(cx, cy);
        g2.rotate(Math.toRadians(angle));

        drawShadow(g2);
        drawWing(g2);
        drawBody(g2);
        drawEye(g2);
        drawBeak(g2);

        g2.dispose();
    }

    private void drawShadow(Graphics2D g) {
        g.setColor(SHADOW);
        g.fillOval(-WIDTH / 2 + 3, -HEIGHT / 2 + 3, WIDTH, HEIGHT);
    }

    private void drawWing(Graphics2D g) {
        g.setColor(WING_COLOR);
        int wingY = switch (wingFrame) {
            case 1  -> -6;
            case 2  ->  6;
            default ->  0;
        };
        g.fillOval(-WIDTH / 2 + 4, wingY, 20, 12);
    }

    private void drawBody(Graphics2D g) {
        g.setColor(BODY_COLOR);
        g.fillOval(-WIDTH / 2, -HEIGHT / 2, WIDTH, HEIGHT);

        g.setColor(BELLY_COLOR);
        g.fillOval(-WIDTH / 2 + 6, 0, WIDTH / 2 + 4, HEIGHT / 2 - 2);
    }

    private void drawEye(Graphics2D g) {
        g.setColor(EYE_WHITE);
        g.fillOval(6, -10, 14, 14);

        g.setColor(EYE_PUPIL);
        g.fillOval(10, -7, 7, 7);

        g.setColor(Color.WHITE);
        g.fillOval(14, -6, 3, 3);
    }

    private void drawBeak(Graphics2D g) {
        g.setColor(BEAK_COLOR);
        int[] bx = {14, 26, 14};
        int[] by = {-2,  2,  6};
        g.fillPolygon(bx, by, 3);

        g.setColor(BEAK_DARK);
        g.drawLine(14, 2, 26, 2);
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public double getX()         { return x; }
    public double getY()         { return y; }
    public double getVelocityY() { return velocityY; }
}
