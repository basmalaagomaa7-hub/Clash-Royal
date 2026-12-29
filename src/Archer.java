import java.awt.Graphics;

/** Ranged, low health. The Archers card spawns 2 of them. */
public class Archer extends Troop {

    public Archer(int x, int y, Team team) {
        super(x, y, team, 250, 45, 1, 140, GamePanel.ticks(0.9), new NearestEnemyTarget());
    }

    @Override
    public void draw(Graphics g) {
        drawUnit(g, "archer", 9, "A");
    }

    /** ADDED: bow sound instead of sword. */
    @Override
    protected String attackSound() {
        return "arrow";
    }
}
