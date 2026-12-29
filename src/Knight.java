import java.awt.Graphics;

/** Melee tank-ish troop with good health. */
public class Knight extends Troop {

    public Knight(int x, int y, Team team) {
        // health, damage, speed, range, attack every 1.2 s, normal targeting
        super(x, y, team, 650, 80, 1, 28, GamePanel.ticks(1.2), new NearestEnemyTarget());
    }

    @Override
    public void draw(Graphics g) {
        drawUnit(g, "knight", 11, "K");
    }
}
