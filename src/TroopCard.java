import java.util.List;

/** Spawns `count` troops of type `troopType` using the UnitFactory. */
public class TroopCard extends Card {
    private String troopType;
    private int count;

    public TroopCard(String name, int cost, String troopType, int count) {
        super(name, cost);
        this.troopType = troopType;
        this.count = count;
    }

    @Override
    public void deploy(int x, int y, Team team, Arena arena) {
        for (int i = 0; i < count; i++) {
            // spread multiple troops side by side
            int offsetX = (int) Math.round((i - (count - 1) / 2.0) * 20);
            List<Entity> units = UnitFactory.create(troopType, x + offsetX, y, team);
            for (Entity e : units) {
                arena.add(e);
            }
        }
    }
}
