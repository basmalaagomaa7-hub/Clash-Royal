import java.awt.Graphics;

public class RangedTroop extends TroopUnit {
    public RangedTroop(int x, int y, Team team) {
        super(x, y, team, 300, 2.0, 120, 50, 1.0, TargetPriority.GROUND);
    }

    public RangedTroop(int x, int y, Player owner) {
        super(x, y, owner, 300, 2.0, 120, 50, 1.0, TargetPriority.GROUND);
    }

    @Override public void attack(Arena arena) {
        if (target != null) {
            target.takeDamage(damage);
            attackFlash = 4;
            SoundManager.play("arrow");
        }
    }

    @Override public void draw(Graphics g) { drawUnit(g, "archer", 9, "A"); }
}
