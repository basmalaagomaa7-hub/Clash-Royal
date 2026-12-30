import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;

/**
 * Base class for everything that lives on the battlefield.
 * UML: <<abstract>> Entity implements IDamageable
 */
public abstract class Entity implements IDamageable {
    protected int x;
    protected int y;
    protected int health;
    protected Team team;

    /** ADDED: starting health, needed to draw the health bar as a percentage. */
    protected int maxHealth;

    /** ADDED: constructor (UML diagrams usually don't show constructors). */
    public Entity(int x, int y, int health, Team team) {
        this.x = x;
        this.y = y;
        this.health = health;
        this.maxHealth = health;
        this.team = team;
    }

    @Override
    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }
        health = Math.max(0, health - amount);
    }

    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public boolean isAlive() {
        return health > 0;
    }

    @Override
    public Point getLocation() {
        return new Point(x, y);
    }

    /** Called every frame: move, attack, count down, ... */
    public abstract void act(Arena arena);

    /** Called every frame to paint this entity. */
    public abstract void draw(Graphics g);

    // ---------- ADDED helpers ----------

    /** ADDED: the targeting strategies need to know whose side an entity is on. */
    public Team getTeam() {
        return team;
    }

    /** ADDED: straight-line distance to another thing on the field. */
    public double distanceTo(IDamageable other) {
        Point p = other.getLocation();
        return Math.hypot(p.x - x, p.y - y);
    }

    /** ADDED: blue for the player, red for the bot. */
    protected Color teamColor() {
        return team == Team.PLAYER ? new Color(45, 110, 230) : new Color(215, 50, 50);
    }

    /** ADDED: small health bar above the entity. */
    protected void drawHealthBar(Graphics g, int width, int offsetY) {
        Graphics2D g2 = (Graphics2D) g;
        int left = x - width / 2;
        int top = y + offsetY;
        g2.setColor(new Color(30, 30, 30));
        g2.fillRect(left, top, width, 5);
        int filled = (int) Math.round(width * (health / (double) maxHealth));
        g2.setColor(team == Team.PLAYER ? new Color(90, 200, 255) : new Color(255, 120, 110));
        g2.fillRect(left, top, filled, 5);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRect(left, top, width, 5);
    }
}
