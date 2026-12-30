import java.awt.Graphics;

public class Giant extends TroopUnit {
    public Giant(int x, int y, Team team) {
        super(x, y, team, 3200, 1.0, 30, 120, 0.5, TargetPriority.BUILDINGS_ONLY);
    }

    public Giant(int x, int y, Player owner) {
        super(x, y, owner, 3200, 1.0, 30, 120, 0.5, TargetPriority.BUILDINGS_ONLY);
    }

    @Override public void attack(Arena arena) {
        if (target != null) {
            target.takeDamage(damage);
            attackFlash = 4;
        }
    }

    @Override public void draw(Graphics g) { drawUnit(g, "giant", 15, "G"); }
}
