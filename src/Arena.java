import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.AlphaComposite;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The battlefield: holds every entity, updates and draws them.
 * Layout (portrait, like the real game):
 *   bot towers at the top, river in the middle with 2 bridges, player towers at the bottom.
 */
public class Arena {
    // ---------- ADDED layout constants ----------
    public static final int WIDTH = 480;
    public static final int HEIGHT = 640;
    public static final int RIVER_TOP = 300;
    public static final int RIVER_BOTTOM = 340;
    public static final int RIVER_Y = (RIVER_TOP + RIVER_BOTTOM) / 2;
    public static final int BRIDGE_LEFT_X = 100;
    public static final int BRIDGE_RIGHT_X = 380;
    public static final int BRIDGE_WIDTH = 44;

    private int width;
    private int height;
    private List<Entity> entities = new ArrayList<Entity>();

    // ---------- ADDED: score keeping ----------
    private int playerCrowns;
    private int botCrowns;
    private boolean playerKingDestroyed;
    private boolean botKingDestroyed;

    /** ADDED: spell explosions shown for a few frames: {x, y, radius, framesLeft}. */
    private List<int[]> explosions = new ArrayList<int[]>();

    /** ADDED: constructor creates the 6 towers. */
    public Arena() {
        this.width = WIDTH;
        this.height = HEIGHT;
        // bot (top)
        add(new Tower(240, 55, Team.BOT, true));
        add(new Tower(BRIDGE_LEFT_X, 125, Team.BOT, false));
        add(new Tower(BRIDGE_RIGHT_X, 125, Team.BOT, false));
        // player (bottom)
        add(new Tower(240, 585, Team.PLAYER, true));
        add(new Tower(BRIDGE_LEFT_X, 515, Team.PLAYER, false));
        add(new Tower(BRIDGE_RIGHT_X, 515, Team.PLAYER, false));
    }

    public void add(Entity e) {
        entities.add(e);
    }

    /** One frame: every entity acts, then dead ones are removed. */
    public void update() {
        // iterate over a copy so cards played during this frame don't break the loop
        for (Entity e : new ArrayList<Entity>(entities)) {
            if (e.isAlive()) {
                e.act(this);
            }
        }

        Iterator<Entity> it = entities.iterator();
        while (it.hasNext()) {
            Entity e = it.next();
            if (!e.isAlive()) {
                if (e instanceof Tower) {
                    onTowerDestroyed((Tower) e);
                }
                it.remove();
            }
        }

        for (int i = explosions.size() - 1; i >= 0; i--) {
            explosions.get(i)[3]--;
            if (explosions.get(i)[3] <= 0) {
                explosions.remove(i);
            }
        }
    }

    public void render(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        BufferedImage background = Assets.image("arena");
        if (background != null) {
            g2.drawImage(background, 0, 0, width, height, null);
        } else {
            drawPlainField(g2);
        }

        // buildings first, troops on top (sorted by y so lower units overlap higher ones)
        List<Entity> sorted = new ArrayList<Entity>(entities);
        java.util.Collections.sort(sorted, new java.util.Comparator<Entity>() {
            @Override
            public int compare(Entity a, Entity b) {
                return Integer.compare(a.getLocation().y, b.getLocation().y);
            }
        });
        for (Entity e : sorted) {
            if (e instanceof Building) {
                e.draw(g2);
            }
        }
        for (Entity e : sorted) {
            if (!(e instanceof Building)) {
                e.draw(g2);
            }
        }

        // spell explosions
        BufferedImage boom = Assets.image("explosion");
        for (int[] ex : explosions) {
            if (boom != null) {
                float alpha = Math.min(1f, ex[3] / 8f);
                int r = (int) (ex[2] * (1.15 - ex[3] / 40.0));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                g2.drawImage(boom, ex[0] - r, ex[1] - r, r * 2, r * 2, null);
                g2.setComposite(AlphaComposite.SrcOver);
            } else {
                int alpha = Math.min(200, ex[3] * 18);
                g2.setColor(new Color(255, 140, 30, alpha));
                g2.fillOval(ex[0] - ex[2], ex[1] - ex[2], ex[2] * 2, ex[2] * 2);
            }
        }
    }

    /** ADDED: the old simple drawing, used if assets/images/arena.png is missing. */
    private void drawPlainField(Graphics2D g2) {
        // grass with stripes
        for (int row = 0; row < height; row += 40) {
            g2.setColor((row / 40) % 2 == 0 ? new Color(110, 175, 75) : new Color(100, 165, 68));
            g2.fillRect(0, row, width, 40);
        }
        // river
        g2.setColor(new Color(70, 150, 220));
        g2.fillRect(0, RIVER_TOP, width, RIVER_BOTTOM - RIVER_TOP);
        // bridges
        g2.setColor(new Color(150, 105, 60));
        g2.fillRect(BRIDGE_LEFT_X - BRIDGE_WIDTH / 2, RIVER_TOP - 6, BRIDGE_WIDTH, RIVER_BOTTOM - RIVER_TOP + 12);
        g2.fillRect(BRIDGE_RIGHT_X - BRIDGE_WIDTH / 2, RIVER_TOP - 6, BRIDGE_WIDTH, RIVER_BOTTOM - RIVER_TOP + 12);
        g2.setColor(new Color(110, 75, 40));
        g2.drawRect(BRIDGE_LEFT_X - BRIDGE_WIDTH / 2, RIVER_TOP - 6, BRIDGE_WIDTH, RIVER_BOTTOM - RIVER_TOP + 12);
        g2.drawRect(BRIDGE_RIGHT_X - BRIDGE_WIDTH / 2, RIVER_TOP - 6, BRIDGE_WIDTH, RIVER_BOTTOM - RIVER_TOP + 12);

    }

    /**
     * All living enemies of `team`. A SkeletonArmy is unpacked into its skeletons
     * so each one can be targeted on its own.
     */
    public List<Entity> getEnemiesOf(Team team) {
        List<Entity> result = new ArrayList<Entity>();
        for (Entity e : entities) {
            if (e.getTeam() == team || !e.isAlive()) {
                continue;
            }
            if (e instanceof SkeletonArmy) {
                for (Skeleton s : ((SkeletonArmy) e).getMembers()) {
                    if (s.isAlive()) {
                        result.add(s);
                    }
                }
            } else {
                result.add(e);
            }
        }
        return result;
    }

    /** Troops/buildings can only be dropped in your own half (not in the river). */
    public boolean isValidDrop(int x, int y, Team team) {
        if (x < 10 || x > width - 10) {
            return false;
        }
        if (team == Team.PLAYER) {
            return y > RIVER_BOTTOM + 10 && y < height - 10;
        }
        return y > 10 && y < RIVER_TOP - 10;
    }

    // ---------- ADDED methods ----------

    /** ADDED: troops use this to pick a bridge. */
    public static int nearestBridgeX(int x) {
        return Math.abs(x - BRIDGE_LEFT_X) <= Math.abs(x - BRIDGE_RIGHT_X) ? BRIDGE_LEFT_X : BRIDGE_RIGHT_X;
    }

    /** ADDED: princess tower = 1 crown, king tower = 3 crowns (instant win). */
    private void onTowerDestroyed(Tower t) {
        Team winner = t.getTeam().opposite();
        SoundManager.play("tower_destroyed");
        if (t.isKing()) {
            if (t.getTeam() == Team.PLAYER) {
                playerKingDestroyed = true;
            } else {
                botKingDestroyed = true;
            }
            setCrowns(winner, 3);
        } else {
            setCrowns(winner, Math.min(3, getCrowns(winner) + 1));
        }
    }

    private void setCrowns(Team team, int value) {
        if (team == Team.PLAYER) {
            playerCrowns = value;
        } else {
            botCrowns = value;
        }
    }

    /** ADDED: crowns EARNED by this team. */
    public int getCrowns(Team team) {
        return team == Team.PLAYER ? playerCrowns : botCrowns;
    }

    /** ADDED: true when this team's king tower has fallen. */
    public boolean isKingDestroyed(Team team) {
        return team == Team.PLAYER ? playerKingDestroyed : botKingDestroyed;
    }

    /** ADDED: SpellCard calls this so you can see where the spell landed. */
    public void addExplosion(int x, int y, int radius) {
        explosions.add(new int[]{x, y, radius, 12});
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
