import java.awt.Point;

/**
 * Anything that can be hit: troops, towers, cannons.
 * UML: <<interface>> IDamageable
 */
public interface IDamageable {
    void takeDamage(int amount);

    int getHealth();

    boolean isAlive();

    Point getLocation();
}
