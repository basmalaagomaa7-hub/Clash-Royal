/**
 * Strategy pattern: decides WHAT a troop goes after.
 *  <<interface>> TargetStrategy
 */
public interface TargetStrategy {
    IDamageable findTarget(Troop self, Arena arena);
}
