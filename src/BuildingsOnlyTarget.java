/**
 * Giant: ignores troops and only goes for buildings (towers, cannons).
 */
public class BuildingsOnlyTarget implements TargetStrategy {

    @Override
    public IDamageable findTarget(Troop self, Arena arena) {
        Entity nearest = null;
        double best = Double.MAX_VALUE;
        for (Entity e : arena.getEnemiesOf(self.getTeam())) {
            if (e instanceof Building) {
                double d = self.distanceTo(e);
                if (d < best) {
                    best = d;
                    nearest = e;
                }
            }
        }
        return nearest;
    }
}
