import java.awt.Graphics;

/** Big and slow-hitting. Only attacks buildings (BuildingsOnlyTarget). */
public class Giant extends Troop {

    public Giant(int x, int y, Team team) {
        super(x, y, team, 1800, 120, 1, 30, GamePanel.ticks(1.5), new BuildingsOnlyTarget());
    }

    @Override
    public void draw(Graphics g) {
        drawUnit(g, "giant", 15, "G");
    }
}
