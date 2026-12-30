import java.util.List;

/** Places a building (e.g. Cannon) using the UnitFactory. */
public class BuildingCard extends Card {
    private String buildingType;

    public BuildingCard(String name, int cost, String buildingType) {
        super(name, cost);
        this.buildingType = buildingType;
    }

    @Override
    public void deploy(int x, int y, Team team, Arena arena) {
        List<Entity> units = UnitFactory.create(buildingType, x, y, team);
        for (Entity e : units) {
            arena.add(e);
        }
    }
}
