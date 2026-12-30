import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;

/**
 * A unit that walks and fights. Follows the "Troop update" flowchart:
 * dead? -> has target? -> in range? -> walk / attack (with cooldown).
 */
public abstract class Troop extends Entity {
    protected int damage;
    protected int speed;   // pixels per frame
    protected int range;   // attack range in pixels
    protected State state;
    protected TargetStrategy targeting;

    // ---------- ADDED fields ----------
    /** ADDED: what the troop is currently going after (flowchart: "Has a living target?"). */
    protected IDamageable target;
    /** ADDED: frames between two hits (flowchart: "Attack cooldown over?"). */
    protected int attackDelay;
    /** ADDED: frames left until the next hit is allowed. */
    protected int attackCooldown;
    /** ADDED: troops stand still (IDLE) for 1 second after being dropped, like the real game. */
    protected int deployTimer;
    /** ADDED: frames to show the "shot" line of ranged troops. */
    protected int attackFlash;

    public Troop(int x, int y, Team team, int health, int damage, int speed,
                 int range, int attackDelay, TargetStrategy targeting) {
        super(x, y, health, team);
        this.damage = damage;
        this.speed = speed;
        this.range = range;
        this.attackDelay = attackDelay;
        this.targeting = targeting;
        this.state = State.IDLE;
        this.deployTimer = GamePanel.ticks(1.0);
    }

    @Override
    public void act(Arena arena) {
        if (!isAlive()) {
            state = State.DEAD;
            return;
        }
        if (attackFlash > 0) {
            attackFlash--;
        }
        if (deployTimer > 0) {
            deployTimer--;
            state = State.IDLE;
            return;
        }
        if (attackCooldown > 0) {
            attackCooldown--;
        }

        // Keep the target while fighting it; while walking, look again every frame
        if (state != State.ATTACKING || target == null || !target.isAlive()) {
            target = targeting.findTarget(this, arena);
        }
        if (target == null) {
            state = State.IDLE;
            return;
        }

        if (distanceTo(target) <= range) {
            state = State.ATTACKING;
            if (attackCooldown == 0) {
                attack(target);
                attackCooldown = attackDelay;
            }
        } else {
            state = State.WALKING;
            moveTowards(target);
        }
    }

    /**
     * Walks toward the target. If the target is on the other side of the river,
     * the troop first walks to the nearest bridge, then crosses it.
     */
    protected void moveTowards(IDamageable target) {
        Point t = target.getLocation();
        int goalX = t.x;
        int goalY = t.y;

        boolean targetOnTop = t.y < Arena.RIVER_Y;
        boolean needToCross = targetOnTop ? (y >= Arena.RIVER_TOP) : (y <= Arena.RIVER_BOTTOM);

        if (needToCross) {
            int bridgeX = Arena.nearestBridgeX(x);
            boolean onBridge = y >= Arena.RIVER_TOP && y <= Arena.RIVER_BOTTOM;
            goalX = bridgeX;
            if (Math.abs(x - bridgeX) > 3 && !onBridge) {
                // 1) go to the start of the bridge on my side
                goalY = targetOnTop ? Arena.RIVER_BOTTOM + 8 : Arena.RIVER_TOP - 8;
            } else {
                // 2) walk straight across to the other bank
                goalY = targetOnTop ? Arena.RIVER_TOP - 6 : Arena.RIVER_BOTTOM + 6;
            }
        }

        double dx = goalX - x;
        double dy = goalY - y;
        double dist = Math.hypot(dx, dy);
        if (dist < 1) {
            return;
        }
        double step = Math.min(speed, dist);
        x += (int) Math.round(dx / dist * step);
        y += (int) Math.round(dy / dist * step);
    }

    protected void attack(IDamageable target) {
        target.takeDamage(damage);
        attackFlash = 4;
        SoundManager.play(attackSound());
    }

    /** ADDED: which sound file plays when this troop hits (subclasses can change it). */
    protected String attackSound() {
        return "sword";
    }

    /** ADDED: getter for the state (handy for debugging / UI). */
    public State getState() {
        return state;
    }

    /**
     * ADDED: shared drawing code so each troop's draw() is one line.
     * Uses the sprite "<sprite>_blue.png" / "<sprite>_red.png" if it exists,
     * otherwise a colored circle with a letter.
     */
    protected void drawUnit(Graphics g, String sprite, int radius, String letter) {
        Graphics2D g2 = (Graphics2D) g;

        // ranged troops show a short "shot" line
        if (attackFlash > 0 && range > 50 && target != null && target.isAlive()) {
            Point t = target.getLocation();
            g2.setColor(new Color(255, 230, 80));
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(x, y - 6, t.x, t.y);
        }

        Composite old = g2.getComposite();
        if (deployTimer > 0) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
        }
        int barOffset;
        BufferedImage img = Assets.image(sprite + "_" + Assets.teamName(team));
        if (img != null) {
            int w = img.getWidth() / 2;
            int h = img.getHeight() / 2;
            int top = y - h + h / 5; // feet (shadow) sit just below the unit's position
            g2.drawImage(img, x - w / 2, top, w, h, null);
            barOffset = top - y - 3;
        } else {
            g2.setColor(teamColor());
            g2.fillOval(x - radius, y - radius, radius * 2, radius * 2);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(x - radius, y - radius, radius * 2, radius * 2);
            if (!letter.isEmpty()) {
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, radius + 3));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(letter, x - fm.stringWidth(letter) / 2, y + fm.getAscent() / 2 - 2);
            }
            barOffset = -radius - 8;
        }
        g2.setComposite(old);

        drawHealthBar(g2, radius * 2 + 8, barOffset);
    }
}
