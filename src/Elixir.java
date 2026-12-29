/**
 * Elixir bar: starts at 5, max 10, +1 every 2.8 seconds (x2 in overtime).
 */
public class Elixir {
    private double amount;
    private static final int MAX = 10;

    /** ADDED: real Clash Royale speed. */
    private static final double SECONDS_PER_ELIXIR = 2.8;
    /** ADDED: overtime = double elixir (from the flowchart). */
    private boolean doubleRate;

    public Elixir() {
        amount = 5;
    }

    /** Called once per frame by the game loop (Swing Timer). */
    public void regenerate() {
        double perFrame = 1.0 / (SECONDS_PER_ELIXIR * GamePanel.FPS);
        if (doubleRate) {
            perFrame *= 2;
        }
        amount = Math.min(MAX, amount + perFrame);
    }

    public boolean canAfford(int cost) {
        return amount >= cost;
    }

    public void spend(int cost) {
        if (canAfford(cost)) {
            amount -= cost;
        }
    }

    /** ADDED: the HUD draws the bar from this. */
    public double getAmount() {
        return amount;
    }

    /** ADDED: MAX is private, so the HUD needs a getter. */
    public static int getMax() {
        return MAX;
    }

    /** ADDED: turned on when overtime starts. */
    public void setDoubleRate(boolean doubleRate) {
        this.doubleRate = doubleRate;
    }
}
