import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Simple AI opponent.
 * 1) If one of your troops is on its side of the river -> defend.
 * 2) Else, if elixir is high (>= 8) -> attack at a bridge.
 */
public class Bot extends Player {

    // ---------- ADDED fields ----------
    /** ADDED: so the bot "thinks" every 1-2.5 s instead of 40 times a second. */
    private int thinkCooldown;
    private Random random = new Random();

    public Bot() {
        super("Bot", 0, Team.BOT);
        thinkCooldown = GamePanel.ticks(3);
    }

    public void think(Arena arena) {
        if (thinkCooldown > 0) {
            thinkCooldown--;
            return;
        }
        thinkCooldown = GamePanel.ticks(1.0) + random.nextInt(GamePanel.ticks(1.5));

        List<Card> hand = deck.getHand();
        List<Entity> enemies = arena.getEnemiesOf(team);

        // ---- 1) defend: closest enemy troop that crossed into my half ----
        Entity threat = null;
        for (Entity e : enemies) {
            if (e instanceof Troop && e.getLocation().y < Arena.RIVER_BOTTOM) {
                if (threat == null || e.getLocation().y < threat.getLocation().y) {
                    threat = e;
                }
            }
        }
        if (threat != null) {
            Point p = threat.getLocation();
            boolean worthASpell = countNear(enemies, p, 70) >= 3;
            int idx = pickCard(hand, worthASpell);
            if (idx >= 0) {
                if (hand.get(idx) instanceof SpellCard) {
                    playCard(idx, p.x, p.y, arena);
                } else {
                    int dropX = clamp(p.x, 20, Arena.WIDTH - 20);
                    int dropY = clamp(p.y - 60, 20, Arena.RIVER_TOP - 15);
                    playCard(idx, dropX, dropY, arena);
                }
            }
            return;
        }

        // ---- 2) attack when elixir is almost full ----
        if (elixir.getAmount() >= 8) {
            int idx = pickCard(hand, true);
            if (idx < 0) {
                return;
            }
            Card c = hand.get(idx);
            if (c instanceof SpellCard) {
                Tower weakest = null;
                for (Entity e : enemies) {
                    if (e instanceof Tower && (weakest == null || e.getHealth() < weakest.getHealth())) {
                        weakest = (Tower) e;
                    }
                }
                if (weakest != null) {
                    Point p = weakest.getLocation();
                    playCard(idx, p.x, p.y, arena);
                }
            } else {
                int laneX = random.nextBoolean() ? Arena.BRIDGE_LEFT_X : Arena.BRIDGE_RIGHT_X;
                int dropY = (c instanceof BuildingCard) ? 200 : Arena.RIVER_TOP - 25;
                playCard(idx, laneX, dropY, arena);
            }
        }
    }

    // ---------- ADDED helpers ----------

    /** Random affordable card index, or -1. */
    private int pickCard(List<Card> hand, boolean allowSpells) {
        List<Integer> options = new ArrayList<Integer>();
        for (int i = 0; i < hand.size(); i++) {
            Card c = hand.get(i);
            if (!elixir.canAfford(c.getCost())) {
                continue;
            }
            if (!allowSpells && c instanceof SpellCard) {
                continue;
            }
            options.add(i);
        }
        if (options.isEmpty()) {
            return -1;
        }
        return options.get(random.nextInt(options.size()));
    }

    private int countNear(List<Entity> list, Point p, int radius) {
        int n = 0;
        for (Entity e : list) {
            Point q = e.getLocation();
            if (Math.hypot(q.x - p.x, q.y - p.y) <= radius) {
                n++;
            }
        }
        return n;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
