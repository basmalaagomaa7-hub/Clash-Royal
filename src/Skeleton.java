import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Skeleton extends TroopUnit {
    public static final int HP = 67;

    public Skeleton(int x, int y, Team team) {
        super(x, y, team, HP, 2.0, 25, 25, 1.0, TargetPriority.GROUND);
    }

    public Skeleton(int x, int y, Player owner) {
        super(x, y, owner, HP, 2.0, 25, 25, 1.0, TargetPriority.GROUND);
    }

    @Override public void attack(Arena arena) {
        if (target != null) {
            target.takeDamage(damage);
            attackFlash = 4;
            SoundManager.play("sword");
        }
    }

    @Override public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        BufferedImage img = Assets.image("skeleton_" + Assets.teamName(team));
        if (img != null) {
            int w = img.getWidth() / 2, h = img.getHeight() / 2;
            if (deployTimer > 0) g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.5f));
            g2.drawImage(img, x - w / 2, y - h + h / 5, w, h, null);
            g2.setComposite(java.awt.AlphaComposite.SrcOver);
            return;
        }
        int r = 5;
        g2.setColor(new Color(240, 240, 240));
        g2.fillOval(x-r, y-r, r*2, r*2);
        g2.setColor(teamColor());
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x-r, y-r, r*2, r*2);
    }
}
