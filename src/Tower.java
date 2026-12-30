import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;

/** Princess tower (isKing = false) or King tower (isKing = true). */
public class Tower extends Building {
    private boolean isKing;

    public Tower(int x, int y, Team team, boolean isKing) {
        super(x, y, team,
                isKing ? 2400 : 1400,   // health
                isKing ? 60 : 50,       // damage
                isKing ? 165 : 150,     // range
                GamePanel.ticks(0.8));  // shoots every 0.8 s
        this.isKing = isKing;
    }

    /** ADDED: Arena needs this to know when the game is won. */
    public boolean isKing() {
        return isKing;
    }

    /** ADDED: half the width of the tower square (for drawing). */
    public int getSize() {
        return isKing ? 26 : 20;
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        drawAttackLine(g2);

        BufferedImage img = Assets.image((isKing ? "king_tower_" : "princess_tower_") + Assets.teamName(team));
        if (img != null) {
            int w = img.getWidth() / 2, h = img.getHeight() / 2;
            int top = y - h / 2 - 6;
            g2.drawImage(img, x - w / 2, top, w, h, null);
            // bot towers are at the top edge, so their bar goes under the tower
            int barTop = team == Team.BOT ? top + h - 2 : top - 8;
            int textY = team == Team.BOT ? barTop + 17 : barTop - 3;
            drawHealthBar(g2, w - 6, barTop - y);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            String hp = String.valueOf(health);
            g2.setColor(Color.BLACK);
            g2.drawString(hp, x - fm.stringWidth(hp) / 2 + 1, textY + 1);
            g2.setColor(Color.WHITE);
            g2.drawString(hp, x - fm.stringWidth(hp) / 2, textY);
            return;
        }

        int s = getSize();
        // stone base
        g2.setColor(new Color(150, 150, 160));
        g2.fillRoundRect(x - s - 4, y - s - 4, 2 * s + 8, 2 * s + 8, 8, 8);
        // team colored top
        g2.setColor(teamColor());
        g2.fillRoundRect(x - s, y - s, 2 * s, 2 * s, 6, 6);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(x - s - 4, y - s - 4, 2 * s + 8, 2 * s + 8, 8, 8);

        if (isKing) {
            // little crown
            Polygon crown = new Polygon();
            crown.addPoint(x - 12, y + 6);
            crown.addPoint(x - 12, y - 6);
            crown.addPoint(x - 6, y);
            crown.addPoint(x, y - 10);
            crown.addPoint(x + 6, y);
            crown.addPoint(x + 12, y - 6);
            crown.addPoint(x + 12, y + 6);
            g2.setColor(new Color(255, 215, 0));
            g2.fillPolygon(crown);
            g2.setColor(Color.BLACK);
            g2.drawPolygon(crown);
        } else {
            g2.setColor(new Color(255, 255, 255, 180));
            g2.fillOval(x - 7, y - 7, 14, 14);
        }

        // health bar + number
        drawHealthBar(g2, 2 * s + 12, -s - 14);
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();
        String hp = String.valueOf(health);
        g2.setColor(Color.WHITE);
        g2.drawString(hp, x - fm.stringWidth(hp) / 2, y + s + 15);
    }
}
