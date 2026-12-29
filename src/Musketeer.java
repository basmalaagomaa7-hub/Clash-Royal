import java.awt.Graphics;

/** Long range, strong single shots. */
public class Musketeer extends Troop {

    public Musketeer(int x, int y, Team team) {
        super(x, y, team, 340, 100, 1, 160, GamePanel.ticks(1.1), new NearestEnemyTarget());
    }

    @Override
    public void draw(Graphics g) {
        drawUnit(g, "musketeer", 10, "M");
    }

    /** ADDED: gunshot sound. */
    @Override
    protected String attackSound() {
        return "musket";
    }
}
