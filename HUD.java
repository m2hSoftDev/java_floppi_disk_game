import java.awt.*;

/**
 * Renders all HUD elements: live score, welcome screen, game-over panel, medals.
 */
public class HUD {

    // ── Colors ────────────────────────────────────────────────────────────────
    private static final Color SCORE_SHADOW = new Color(0, 0, 0, 120);
    private static final Color PANEL_SHADOW = new Color(0, 0, 0, 60);
    private static final Color PANEL_FILL   = new Color(255, 255, 255, 240);
    private static final Color PANEL_BORDER = new Color(200, 200, 220);
    private static final Color DIVIDER      = new Color(200, 200, 220);
    private static final Color OVERLAY      = new Color(0, 0, 0, 100);
    private static final Color TEXT_DARK    = new Color(60, 60, 80);
    private static final Color TEXT_MUTED   = new Color(100, 100, 120);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    private final Font scoreFont = new Font("Arial Black",            Font.BOLD,  46);
    private final Font titleFont = new Font("Arial Black",            Font.BOLD,  54);
    private final Font subFont   = new Font("Arial Rounded MT Bold",  Font.PLAIN, 18);

    private final int screenWidth;
    private final int screenHeight;

    public HUD(int screenWidth, int screenHeight) {
        this.screenWidth  = screenWidth;
        this.screenHeight = screenHeight;
    }

    // ── Live score ────────────────────────────────────────────────────────────
    public void drawScore(Graphics2D g, int score) {
        g.setFont(scoreFont);
        g.setColor(SCORE_SHADOW);
        drawCentered(g, String.valueOf(score), screenWidth / 2 + 3, 83);
        g.setColor(Color.WHITE);
        drawCentered(g, String.valueOf(score), screenWidth / 2, 80);
    }

    // ── Welcome screen ────────────────────────────────────────────────────────
    public void drawWelcome(Graphics2D g) {
        int cx = screenWidth / 2;
        int cy = screenHeight / 2;

        drawPanel(g, cx - 180, cy - 170, 360, 200);

        g.setFont(titleFont);
        g.setColor(new Color(0xFF6B00));
        drawCentered(g, "FLAPPY", cx, cy - 90);
        g.setColor(new Color(0xFFD700));
        drawCentered(g, "BIRD", cx, cy - 32);

        g.setFont(subFont);
        g.setColor(TEXT_DARK);
        drawCentered(g, "Press SPACE or Click to Start", cx, cy + 14);

        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.setColor(TEXT_MUTED);
        drawCentered(g, "Hold to fly higher \u2022 Don\u2019t hit the pipes!", cx, cy + 40);
    }

    // ── Game-over screen ──────────────────────────────────────────────────────
    public void drawGameOver(Graphics2D g, int score, int hiScore,
                             ScoreTracker.Medal medal, boolean canRestart) {
        int cx = screenWidth / 2;
        int cy = screenHeight / 2;

        g.setColor(OVERLAY);
        g.fillRect(0, 0, screenWidth, screenHeight);

        drawPanel(g, cx - 185, cy - 195, 370, 320);

        // Title
        g.setFont(titleFont);
        g.setColor(new Color(0xEE3333));
        drawCentered(g, "GAME OVER", cx, cy - 120);

        // Score labels
        g.setFont(new Font("Arial Black", Font.BOLD, 22));
        g.setColor(TEXT_DARK);
        drawCentered(g, "Score", cx - 70, cy - 70);
        drawCentered(g, "Best",  cx + 70, cy - 70);

        // Score values
        g.setFont(new Font("Arial Black", Font.BOLD, 40));
        g.setColor(new Color(0xFF8C00));
        drawCentered(g, String.valueOf(score),   cx - 70, cy - 28);
        g.setColor(new Color(0x4CAF50));
        drawCentered(g, String.valueOf(hiScore), cx + 70, cy - 28);

        // Divider
        g.setColor(DIVIDER);
        g.fillRect(cx - 2, cy - 85, 4, 60);

        // Medal
        drawMedal(g, cx, cy + 30, medal);

        // Restart hint
        if (canRestart) {
            g.setFont(subFont);
            g.setColor(TEXT_DARK);
            drawCentered(g, "Press SPACE or Click to Restart", cx, cy + 105);
        }
    }

    // ── Panel ─────────────────────────────────────────────────────────────────
    private void drawPanel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(PANEL_SHADOW);
        g.fillRoundRect(x + 6, y + 6, w, h, 24, 24);
        g.setColor(PANEL_FILL);
        g.fillRoundRect(x, y, w, h, 24, 24);
        g.setColor(PANEL_BORDER);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, w, h, 24, 24);
    }

    // ── Medal ─────────────────────────────────────────────────────────────────
    private void drawMedal(Graphics2D g, int cx, int cy, ScoreTracker.Medal medal) {
        if (medal == ScoreTracker.Medal.NONE) return;

        Color col = switch (medal) {
            case PLATINUM -> new Color(0xE0E8FF);
            case GOLD     -> new Color(0xFFD700);
            case SILVER   -> new Color(0xC0C0C0);
            case BRONZE   -> new Color(0xCD7F32);
            default       -> Color.GRAY;
        };
        String label = medal.name();

        g.setColor(col.darker());
        g.fillOval(cx - 26, cy - 26, 52, 52);
        g.setColor(col);
        g.fillOval(cx - 22, cy - 22, 44, 44);

        g.setFont(new Font("Arial Black", Font.BOLD, 9));
        g.setColor(new Color(0, 0, 0, 160));
        drawCentered(g, label, cx, cy + 4);
    }

    // ── Utility ───────────────────────────────────────────────────────────────
    private void drawCentered(Graphics2D g, String text, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }
}
