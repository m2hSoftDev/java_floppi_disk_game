import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * GamePanel is the top-level orchestrator.
 * It owns the game loop and delegates all logic/rendering to specialised objects.
 *
 * Responsibilities:
 *   - Game loop (Timer)
 *   - State transitions (WAITING → PLAYING → DEAD → PLAYING …)
 *   - Input routing (keyboard + mouse → jump())
 *   - Wiring together Bird, PipeManager, Background, ScoreTracker, HUD
 */
public class GamePanel extends JPanel implements ActionListener, KeyListener {

    // ── Window dimensions ─────────────────────────────────────────────────────
    public static final int WIDTH    = 480;
    public static final int HEIGHT   = 640;
    public static final int GROUND_H = 80;

    // ── Domain objects ────────────────────────────────────────────────────────
    private final Bird         bird;
    private final PipeManager  pipeManager;
    private final Background   background;
    private final ScoreTracker score;
    private final HUD          hud;

    // ── Game state ────────────────────────────────────────────────────────────
    private GameState state     = GameState.WAITING;
    private int       deathTimer = 0;

    // ── Timer ─────────────────────────────────────────────────────────────────
    private final Timer timer;

    // ── Constructor ───────────────────────────────────────────────────────────
    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { handleJump(); }
        });

        bird        = new Bird(110, 280);
        pipeManager = new PipeManager(WIDTH, HEIGHT, GROUND_H);
        background  = new Background(WIDTH, HEIGHT, GROUND_H);
        score       = new ScoreTracker();
        hud         = new HUD(WIDTH, HEIGHT);

        timer = new Timer(16, this); // ~60 fps
        timer.start();
    }

    // ── Game Loop ─────────────────────────────────────────────────────────────
    @Override
    public void actionPerformed(ActionEvent e) {
        bird.animateWings();
        background.scroll();

        switch (state) {
            case PLAYING -> update();
            case DEAD    -> deathTimer++;
            default      -> { /* WAITING: no physics */ }
        }

        repaint();
    }

    // ── Update (PLAYING only) ─────────────────────────────────────────────────
    private void update() {
        bird.update();
        pipeManager.update();

        // Scoring: count any newly crossed pipes
        int crossed = pipeManager.countNewlyCrossed(bird.getX());
        for (int i = 0; i < crossed; i++) score.increment();

        // Collision with ground
        boolean hitGround = bird.getY() + Bird.HEIGHT >= HEIGHT - GROUND_H;

        if (hitGround || pipeManager.anyCollidesWith(bird.getHitbox())) {
            state      = GameState.DEAD;
            deathTimer = 0;
        }
    }

    // ── Input handling ────────────────────────────────────────────────────────
    private void handleJump() {
        switch (state) {
            case WAITING -> {
                state = GameState.PLAYING;
                bird.jump();
            }
            case PLAYING -> bird.jump();
            case DEAD    -> {
                if (deathTimer > 30) restartGame();
            }
        }
    }

    private void restartGame() {
        bird.reset();
        pipeManager.reset();
        score.reset();
        state = GameState.PLAYING;
    }

    // ── Rendering ─────────────────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        background.drawSky(g);
        background.drawClouds(g);
        pipeManager.draw(g);
        background.drawGround(g);
        bird.draw(g);

        if (state == GameState.PLAYING || state == GameState.DEAD) {
            hud.drawScore(g, score.getScore());
        }
        if (state == GameState.WAITING) {
            hud.drawWelcome(g);
        }
        if (state == GameState.DEAD) {
            hud.drawGameOver(g, score.getScore(), score.getHiScore(),
                             score.getMedal(), deathTimer > 30);
        }
    }

    // ── KeyListener ───────────────────────────────────────────────────────────
    @Override public void keyPressed(KeyEvent e)  { if (e.getKeyCode() == KeyEvent.VK_SPACE) handleJump(); }
    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e)    {}
}
