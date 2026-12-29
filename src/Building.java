import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;

/**
 * Something that does not move but shoots the nearest enemy in range.
 */
public abstract class Building extends Entity {
    protected int damage;
    protected int range;

    // ---------- ADDED fields ----------
    /** ADDED: frames between two shots. */
    protected int attackDelay;
    /** ADDED: frames left before the next shot. */
    protected int attackCooldown;
    /** ADDED: last thing we shot (to draw the shot line). */
    protected IDamageable lastTarget;
    /** ADDED: frames to keep showing the shot line. */
    protected int attackFlash;

    public Building(int x, int y, Team team, int health, int damage, int range, int attackDelay) {
        super(x, y, health, team);
        this.damage = damage;
        this.range = range;
        this.attackDelay = attackDelay;
    }

    @Override
    public void act(Arena arena) {
        if (!isAlive()) {
            return;
        }
        if (attackFlash > 0) {
            attackFlash--;
        }
        if (attackCooldown > 0) {
            attackCooldown--;
            return;
        }
        IDamageable t = findNearestEnemy(arena);
        if (t != null) {
            t.takeDamage(damage);
            lastTarget = t;
            attackFlash = 4;
            attackCooldown = attackDelay;
            SoundManager.play(attackSound());
        }
    }

    /** ADDED: which sound plays when this building shoots. */
    protected String attackSound() {
        return "tower_shot";
    }

    /** Nearest living enemy inside this building's range, or null. */
    protected IDamageable findNearestEnemy(Arena arena) {
        Entity nearest = null;
        double best = Double.MAX_VALUE;
        for (Entity e : arena.getEnemiesOf(team)) {
            double d = distanceTo(e);
            if (d <= range && d < best) {
                best = d;
                nearest = e;
            }
        }
        return nearest;
    }

    /** ADDED: draws the yellow shot line toward the last target. */
    protected void drawAttackLine(Graphics g) {
        if (attackFlash > 0 && lastTarget != null && lastTarget.isAlive()) {
            Graphics2D g2 = (Graphics2D) g;
            Point t = lastTarget.getLocation();
            g2.setColor(new Color(255, 220, 60));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawLine(x, y, t.x, t.y);
        }
    }
}
