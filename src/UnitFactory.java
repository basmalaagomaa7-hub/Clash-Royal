import java.util.ArrayList;
import java.util.List;

public class UnitFactory {
    public static List<Entity> create(String type, int x, int y, Team team) {
        List<Entity> list = new ArrayList<Entity>();
        switch (type) {
            case "Knight": list.add(new Knight(x, y, team)); break;
            case "Archer":
                list.addAll(new ArcherFactory().createArchers(x, y, team));
                break;
            case "Giant": list.add(new Giant(x, y, team)); break;
            case "Musketeer": list.add(new Musketeer(x, y, team)); break;
            case "Skeleton": list.add(new Skeleton(x, y, team)); break;
            case "SkeletonArmy": list.add(new SkeletonArmy(x, y, team)); break;
            case "Cannon": list.add(new Cannon(x, y, team)); break;
            default: throw new IllegalArgumentException("Unknown unit type: " + type);
        }
        return list;
    }
}
