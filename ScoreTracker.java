/**
 * Tracks current score and all-time high score for the session.
 */
public class ScoreTracker {

    private int score   = 0;
    private int hiScore = 0;

    public void increment() {
        score++;
        if (score > hiScore) {
            hiScore = score;
        }
    }

    public void reset() {
        score = 0;
    }

    // ── Medal logic ───────────────────────────────────────────────────────────
    public enum Medal { NONE, BRONZE, SILVER, GOLD, PLATINUM }

    public Medal getMedal() {
        if (score >= 30) return Medal.PLATINUM;
        if (score >= 20) return Medal.GOLD;
        if (score >= 10) return Medal.SILVER;
        if (score >= 5)  return Medal.BRONZE;
        return Medal.NONE;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public int getScore()   { return score; }
    public int getHiScore() { return hiScore; }
}
