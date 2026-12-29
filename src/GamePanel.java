import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * The window content + the game loop (a Swing Timer calling actionPerformed 40x per second).
 * Follows the "Main game flow" flowchart.
 */
public class GamePanel extends JPanel implements ActionListener {
    // ---------- ADDED constants ----------
    public static final int FPS = 40;
    public static final int HUD_HEIGHT = 150;
    public static final int MATCH_SECONDS = 180;   // 3:00
    public static final int OVERTIME_SECONDS = 60; // +1:00 if crowns are tied

    private Timer timer;
    private Arena arena;
    private Player player;
    private Bot bot;

    // ---------- ADDED fields ----------
    private InputHandler input;
    private int ticksLeft;
    private boolean overtime;
    private boolean gameOver;
    private String resultText = "";
    private int lastTrophyChange;
    private int selectedCard = -1;   // which hand card to highlight
    private Point pointer;           // where the mouse is (for the drop preview)
    private int flashCard = -1;      // card that flashes red after a bad drop
    private int flashTicks;

    /** ADDED: converts seconds to frames. */
    public static int ticks(double seconds) {
        return (int) Math.round(seconds * FPS);
    }

    /** ADDED: constructor sets up size, input and the timer. */
    public GamePanel() {
        setPreferredSize(new Dimension(Arena.WIDTH, Arena.HEIGHT + HUD_HEIGHT));
        setBackground(new Color(35, 30, 50));
        setFocusable(true);

        player = FileManager.loadProfile();

        input = new InputHandler(this);
        addMouseListener(input);
        addMouseMotionListener(input);
        addKeyListener(input);

        timer = new Timer(1000 / FPS, this);
    }

    public void startGame() {
        arena = new Arena();
        player.resetForMatch();
        bot = new Bot();
        ticksLeft = MATCH_SECONDS * FPS;
        overtime = false;
        gameOver = false;
        resultText = "";
        selectedCard = -1;
        flashTicks = 0;
        if (!timer.isRunning()) {
            timer.start();
        }
        SoundManager.loopMusic("music");
        requestFocusInWindow();
    }

    /** The game loop: one call = one frame. */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            bot.think(arena);
            player.getElixir().regenerate();
            bot.getElixir().regenerate();
            arena.update();
            ticksLeft--;
            checkEndOfMatch();
        }
        if (flashTicks > 0) {
            flashTicks--;
        }
        repaint();
    }

    /** ADDED: king destroyed? time up? tie -> overtime? */
    private void checkEndOfMatch() {
        if (arena.isKingDestroyed(Team.BOT)) {
            endMatch("WIN");
            return;
        }
        if (arena.isKingDestroyed(Team.PLAYER)) {
            endMatch("LOSS");
            return;
        }
        if (ticksLeft <= 0) {
            int mine = arena.getCrowns(Team.PLAYER);
            int theirs = arena.getCrowns(Team.BOT);
            if (mine > theirs) {
                endMatch("WIN");
            } else if (theirs > mine) {
                endMatch("LOSS");
            } else if (!overtime) {
                overtime = true;
                ticksLeft = OVERTIME_SECONDS * FPS;
                player.getElixir().setDoubleRate(true);
                bot.getElixir().setDoubleRate(true);
                SoundManager.play("overtime");
            } else {
                endMatch("DRAW");
            }
        }
    }

    /** ADDED: update trophies, save to file, show result screen. */
    private void endMatch(String result) {
        gameOver = true;
        resultText = result;
        SoundManager.stopMusic();
        SoundManager.play(result.equals("WIN") ? "victory" : result.equals("LOSS") ? "defeat" : "overtime");
        int before = player.getTrophies();
        player.addTrophies(result.equals("WIN") ? 30 : result.equals("LOSS") ? -30 : 0);
        lastTrophyChange = player.getTrophies() - before; // trophies never go below 0
        FileManager.saveProfile(player);
        FileManager.saveMatch(player.getName() + " | " + result
                + " | crowns " + arena.getCrowns(Team.PLAYER) + "-" + arena.getCrowns(Team.BOT)
                + " | trophies " + player.getTrophies());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (arena == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        arena.render(g2);
        drawDropPreview(g2);
        drawHud(g2);
        if (gameOver) {
            drawResult(g2);
        }
    }

    // ---------- ADDED drawing helpers ----------

    private void drawDropPreview(Graphics2D g2) {
        if (selectedCard < 0 || gameOver) {
            return;
        }
        Card card = player.getDeck().getHand().get(selectedCard);
        if (!(card instanceof SpellCard)) {
            // red tint over the half where you can't drop
            g2.setColor(new Color(255, 0, 0, 45));
            g2.fillRect(0, 0, Arena.WIDTH, Arena.RIVER_BOTTOM + 10);
        }
        if (pointer != null && pointer.y < Arena.HEIGHT) {
            if (card instanceof SpellCard) {
                int r = ((SpellCard) card).getRadius();
                g2.setColor(new Color(255, 150, 40, 70));
                g2.fillOval(pointer.x - r, pointer.y - r, r * 2, r * 2);
                g2.setColor(new Color(255, 120, 20));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(pointer.x - r, pointer.y - r, r * 2, r * 2);
            } else {
                boolean ok = arena.isValidDrop(pointer.x, pointer.y, Team.PLAYER);
                g2.setColor(ok ? new Color(255, 255, 255, 120) : new Color(255, 60, 60, 120));
                g2.fillOval(pointer.x - 14, pointer.y - 14, 28, 28);
            }
        }
    }

    private void drawHud(Graphics2D g2) {
        int top = Arena.HEIGHT;
        g2.setColor(new Color(35, 30, 50));
        g2.fillRect(0, top, Arena.WIDTH, HUD_HEIGHT);

        // row 1: name/trophies, timer, crowns
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.setColor(Color.WHITE);
        g2.drawString(player.getName() + "  (" + player.getTrophies() + " trophies)", 10, top + 17);

        int secs = (int) Math.ceil(Math.max(0, ticksLeft) / (double) FPS);
        String time = String.format("%d:%02d", secs / 60, secs % 60);
        String timeText = overtime ? "OVERTIME " + time + "  x2" : time;
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(overtime ? new Color(255, 120, 120) : Color.WHITE);
        g2.drawString(timeText, Arena.WIDTH / 2 - fm.stringWidth(timeText) / 2 + 40, top + 17);

        String crowns = "Crowns  You " + arena.getCrowns(Team.PLAYER) + " - " + arena.getCrowns(Team.BOT) + " Bot";
        g2.setColor(new Color(255, 215, 0));
        g2.drawString(crowns, Arena.WIDTH - fm.stringWidth(crowns) - 10, top + 17);

        // next card preview
        Card next = player.getDeck().getNextCard();
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(new Color(200, 200, 210));
        g2.drawString("Next", 22, top + 38);
        if (next != null) {
            drawCard(g2, next, new Rectangle(8, top + 44, 56, 70), false, false, -1);
        }

        // 4 cards in hand
        List<Card> hand = player.getDeck().getHand();
        for (int i = 0; i < hand.size(); i++) {
            Rectangle r = getCardBounds(i);
            boolean selected = i == selectedCard;
            if (selected) {
                r.translate(0, -6);
            }
            boolean flash = i == flashCard && flashTicks > 0;
            drawCard(g2, hand.get(i), r, selected, flash, i + 1);
        }

        // elixir bar
        double amount = player.getElixir().getAmount();
        int max = Elixir.getMax();
        int barX = 10, barY = top + 128, barW = Arena.WIDTH - 20, barH = 16;
        g2.setColor(new Color(60, 40, 70));
        g2.fillRoundRect(barX, barY, barW, barH, 8, 8);
        g2.setColor(new Color(200, 60, 220));
        g2.fillRoundRect(barX, barY, (int) (barW * amount / max), barH, 8, 8);
        g2.setColor(new Color(0, 0, 0, 120));
        for (int i = 1; i < max; i++) {
            int lx = barX + barW * i / max;
            g2.drawLine(lx, barY, lx, barY + barH);
        }
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString((int) amount + " / " + max, barX + 6, barY + 13);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.setColor(new Color(255, 255, 255, 150));
        String hint = SoundManager.isMuted() ? "M: sound OFF" : "M: mute";
        g2.drawString(hint, barX + barW - g2.getFontMetrics().stringWidth(hint) - 6, barY + 12);
    }

    private void drawCard(Graphics2D g2, Card card, Rectangle r, boolean selected, boolean flash, int hotkey) {
        Color base;
        if (card instanceof SpellCard) {
            base = new Color(230, 130, 40);
        } else if (card instanceof BuildingCard) {
            base = new Color(120, 120, 135);
        } else {
            base = new Color(70, 120, 200);
        }
        g2.setColor(base);
        g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);

        // card picture (assets/images/card_<name>.png), or the first letter if it's missing
        java.awt.image.BufferedImage art = Assets.image(cardImageName(card));
        FontMetrics fm;
        if (art != null) {
            int size = (int) (Math.min(r.width, r.height) * 0.78);
            g2.drawImage(art, r.x + (r.width - size) / 2, r.y + (r.height - size) / 2 - r.height / 12, size, size, null);
        } else {
            g2.setColor(new Color(255, 255, 255, 200));
            g2.setFont(new Font("SansSerif", Font.BOLD, r.height / 3));
            fm = g2.getFontMetrics();
            String icon = card.getCardName().substring(0, 1);
            g2.drawString(icon, r.x + r.width / 2 - fm.stringWidth(icon) / 2, r.y + r.height / 2 + fm.getAscent() / 3);
        }

        // name
        g2.setFont(new Font("SansSerif", Font.BOLD, r.width > 70 ? 12 : 9));
        fm = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        g2.drawString(card.getCardName(), r.x + r.width / 2 - fm.stringWidth(card.getCardName()) / 2, r.y + r.height - 8);

        // cost bubble
        int d = r.width > 70 ? 22 : 16;
        g2.setColor(new Color(190, 50, 210));
        g2.fillOval(r.x + 3, r.y + 3, d, d);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, d - 8));
        fm = g2.getFontMetrics();
        String cost = String.valueOf(card.getCost());
        g2.drawString(cost, r.x + 3 + d / 2 - fm.stringWidth(cost) / 2, r.y + 3 + d / 2 + fm.getAscent() / 2 - 2);

        // hotkey number
        if (hotkey > 0) {
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.setColor(new Color(255, 255, 255, 180));
            g2.drawString("[" + hotkey + "]", r.x + r.width - 20, r.y + 14);
        }

        // can't afford -> darker
        if (!player.getElixir().canAfford(card.getCost())) {
            g2.setColor(new Color(0, 0, 0, 110));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        }
        if (flash) {
            g2.setColor(new Color(255, 0, 0, 140));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        }
        g2.setStroke(new BasicStroke(selected ? 3f : 1.5f));
        g2.setColor(selected ? new Color(255, 230, 0) : Color.BLACK);
        g2.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
    }

    /** ADDED: "Skel. Army" -> "card_skeleton_army", "Knight" -> "card_knight", ... */
    private static String cardImageName(Card card) {
        String n = card.getCardName().toLowerCase().replace("skel. army", "skeleton army");
        return "card_" + n.replace(' ', '_');
    }

    private void drawResult(Graphics2D g2) {
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.75f));
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setComposite(AlphaComposite.SrcOver);

        String title = resultText.equals("WIN") ? "VICTORY!" : resultText.equals("LOSS") ? "DEFEAT" : "DRAW";
        Color c = resultText.equals("WIN") ? new Color(90, 220, 110)
                : resultText.equals("LOSS") ? new Color(240, 80, 80) : new Color(220, 220, 220);
        drawCentered(g2, title, new Font("SansSerif", Font.BOLD, 48), c, getHeight() / 2 - 60);
        drawCentered(g2, "Crowns  " + arena.getCrowns(Team.PLAYER) + " - " + arena.getCrowns(Team.BOT),
                new Font("SansSerif", Font.BOLD, 22), new Color(255, 215, 0), getHeight() / 2 - 10);
        String sign = lastTrophyChange > 0 ? "+" : "";
        drawCentered(g2, "Trophies: " + player.getTrophies() + "  (" + sign + lastTrophyChange + ")",
                new Font("SansSerif", Font.PLAIN, 18), Color.WHITE, getHeight() / 2 + 25);
        drawCentered(g2, "Click or press ENTER to play again",
                new Font("SansSerif", Font.PLAIN, 15), new Color(200, 200, 200), getHeight() / 2 + 70);
    }

    private void drawCentered(Graphics2D g2, String text, Font font, Color color, int y) {
        g2.setFont(font);
        g2.setColor(color);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, getWidth() / 2 - fm.stringWidth(text) / 2, y);
    }

    // ---------- ADDED methods used by InputHandler ----------

    /** Screen rectangle of hand card i. */
    public Rectangle getCardBounds(int i) {
        return new Rectangle(72 + i * 102, Arena.HEIGHT + 26, 96, 96);
    }

    /** Which hand card is at (x, y), or -1. */
    public int getCardIndexAt(int x, int y) {
        for (int i = 0; i < Deck.HAND_SIZE; i++) {
            if (getCardBounds(i).contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    public void setSelection(int cardIndex, Point pointer) {
        this.selectedCard = cardIndex;
        this.pointer = pointer;
    }

    /** Flowchart: "Flash card red" when a drop is not allowed. */
    public void flashCard(int index) {
        flashCard = index;
        flashTicks = ticks(0.4);
    }

    public Player getPlayer() {
        return player;
    }

    public Arena getArena() {
        return arena;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}
