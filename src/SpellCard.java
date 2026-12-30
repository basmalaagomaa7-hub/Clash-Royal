import java.awt.Point;

/**
 * Damages every enemy inside a circle (flowchart: "Find enemies inside the circle
 * -> Damage each enemy"). Spells can be dropped anywhere on the field.
 */
public abstract class SpellCard extends Card {
    protected int damage;
    protected int radius;

    public SpellCard(String name, int cost, int damage, int radius) {
        super(name, cost);
        this.damage = damage;
        this.radius = radius;
    }

    @Override
    public void deploy(int x, int y, Team team, Arena arena) {
        for (Entity e : arena.getEnemiesOf(team)) {
            Point p = e.getLocation();
            if (Math.hypot(p.x - x, p.y - y) <= radius) {
                e.takeDamage(damage);
            }
        }
        arena.addExplosion(x, y, radius);
        SoundManager.play(name.toLowerCase()); // "fireball.wav"
    }

    /** ADDED: the UI uses it to draw the aim circle. */
    public int getRadius() {
        return radius;
    }

    /** ADDED: getter for completeness. */
    public int getDamage() {
        return damage;
    }
}
