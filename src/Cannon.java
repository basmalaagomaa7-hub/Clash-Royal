import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/** Defensive building that disappears after its lifetime (30 s) runs out. */
public class Cannon extends Building {
    private int lifetime; // frames left

    public Cannon(int x, int y, Team team) {
        super(x, y, team, 700, 90, 150, GamePanel.ticks(0.9));
        this.lifetime = GamePanel.ticks(30);
    }

    @Override
    public void act(Arena arena) {
        lifetime--;
        if (lifetime <= 0) {
            health = 0; // expires
            return;
        }
        super.act(arena);
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        drawAttackLine(g2);

        // barrel points at last target, or toward the enemy side
        double angle;
        if (lastTarget != null && lastTarget.isAlive()) {
            Point t = lastTarget.getLocation();
            angle = Math.atan2(t.y - y, t.x - x);
        } else {
            angle = team == Team.PLAYER ? -Math.PI / 2 : Math.PI / 2;
        }

        BufferedImage base = Assets.image("cannon_base_" + Assets.teamName(team));
        BufferedImage barrel = Assets.image("cannon_barrel");
        if (base != null && barrel != null) {
            int w = base.getWidth() / 2, h = base.getHeight() / 2;
            g2.drawImage(base, x - w / 2, y - h / 2, w, h, null);
            AffineTransform old = g2.getTransform();
            g2.translate(x, y);
            g2.rotate(angle);
            g2.drawImage(barrel, -barrel.getWidth() / 4, -barrel.getHeight() / 4,
                    barrel.getWidth() / 2, barrel.getHeight() / 2, null);
            g2.setTransform(old);
            drawHealthBar(g2, 30, -h / 2 - 6);
            return;
        }
        g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(40, 40, 45));
        g2.drawLine(x, y, x + (int) (Math.cos(angle) * 18), y + (int) (Math.sin(angle) * 18));

        g2.setColor(new Color(90, 90, 95));
        g2.fillOval(x - 13, y - 13, 26, 26);
        g2.setColor(teamColor());
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(x - 13, y - 13, 26, 26);

        drawHealthBar(g2, 30, -22);
    }

    /** ADDED: boom! */
    @Override
    protected String attackSound() {
        return "cannon";
    }
}
