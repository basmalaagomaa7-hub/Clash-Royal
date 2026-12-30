/**
 * Normal troops: attack the nearest enemy they can "see";
 * if nothing is close, walk to the nearest enemy building (tower / cannon).
 */
public class NearestEnemyTarget implements TargetStrategy {

    /** ADDED: how far a troop notices enemy units (pixels). */
    public static final int SIGHT_RANGE = 170;

    @Override
    public IDamageable findTarget(Troop self, Arena arena) {
        Entity nearestAny = null;
        double bestAny = Double.MAX_VALUE;
        Entity nearestBuilding = null;
        double bestBuilding = Double.MAX_VALUE;

        for (Entity e : arena.getEnemiesOf(self.getTeam())) {
            double d = self.distanceTo(e);
            if (d < bestAny) {
                bestAny = d;
                nearestAny = e;
            }
            if (e instanceof Building && d < bestBuilding) {
                bestBuilding = d;
                nearestBuilding = e;
            }
        }

        if (nearestAny != null && bestAny <= SIGHT_RANGE) {
            return nearestAny;
        }
        return nearestBuilding;
    }
}
