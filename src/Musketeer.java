import java.awt.Graphics;
import java.awt.Point;

public class Musketeer extends TroopUnit {
    public Musketeer(int x, int y, Team team) {
        super(x, y, team, 598, 1.5, 150, 90, 0.8, TargetPriority.AIR);
    }

    public Musketeer(int x, int y, Player owner) {
        super(x, y, owner, 598, 1.5, 150, 90, 0.8, TargetPriority.AIR);
    }

    @Override public void attack(Arena arena) {
        if (target != null && hasLineOfSight(target, arena)) {
            target.takeDamage(damage);
            attackFlash = 4;
            SoundManager.play("musket");
        }
    }

    // Other enemy units between the Musketeer and its target block the shot.
    private boolean hasLineOfSight(IDamageable aimedTarget, Arena arena) {
        Point end = aimedTarget.getLocation();
        double dx = end.x - x;
        double dy = end.y - y;
        double lengthSquared = dx * dx + dy * dy;
        if (lengthSquared == 0) return true;

        for (Entity entity : arena.getEnemiesOf(team)) {
            if (entity == aimedTarget || !entity.isAlive()) continue;
            Point p = entity.getLocation();
            double t = ((p.x - x) * dx + (p.y - y) * dy) / lengthSquared;
            if (t <= 0 || t >= 1) continue;
            double closestX = x + t * dx;
            double closestY = y + t * dy;
            if (Math.hypot(p.x - closestX, p.y - closestY) <= 8) return false;
        }
        return true;
    }

    @Override public void draw(Graphics g) { drawUnit(g, "musketeer", 10, "M"); }
}
