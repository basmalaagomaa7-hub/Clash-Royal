import java.util.ArrayList;
import java.util.List;

public class ArcherFactory {
    // The Archers card creates two units beside the selected drop point.
    public List<RangedTroop> createArchers(int x, int y, Team team) {
        List<RangedTroop> archers = new ArrayList<RangedTroop>();
        archers.add(new RangedTroop(x - 10, y, team));
        archers.add(new RangedTroop(x + 10, y, team));
        return archers;
    }

    public List<RangedTroop> createArchers(int x, int y, Player owner) {
        List<RangedTroop> archers = new ArrayList<RangedTroop>();
        archers.add(new RangedTroop(x - 10, y, owner));
        archers.add(new RangedTroop(x + 10, y, owner));
        return archers;
    }
}
