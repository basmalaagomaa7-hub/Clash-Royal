import java.awt.Graphics;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SkeletonArmy extends TroopUnit {
    private static final int ARMY_SIZE = 15;
    private final List<TroopUnit> members = new ArrayList<TroopUnit>();

    public SkeletonArmy(int x, int y, Team team) {
        super(x, y, team, Skeleton.HP * ARMY_SIZE, 0, 0, 0, 1, TargetPriority.GROUND);
        createMembers(x, y, team, null);
    }

    public SkeletonArmy(int x, int y, Player owner) {
        super(x, y, owner, Skeleton.HP * ARMY_SIZE, 0, 0, 0, 1, TargetPriority.GROUND);
        createMembers(x, y, owner.getTeam(), owner);
    }

    private void createMembers(int x, int y, Team team, Player owner) {
        for (int i = 0; i < ARMY_SIZE; i++) {
            int col = i % 5;
            int row = i / 5;
            int sx = x + (col - 2) * 14;
            int sy = y + (row - 1) * 14;
            addUnit(owner == null ? new Skeleton(sx, sy, team) : new Skeleton(sx, sy, owner));
        }
    }

    public void addUnit(TroopUnit unit) { if (unit != null) members.add(unit); }
    public void removeUnit(TroopUnit unit) { members.remove(unit); }

    // Kept as a compatibility method for Arena's existing enemy-list code.
    public List<Skeleton> getMembers() {
        List<Skeleton> result = new ArrayList<Skeleton>();
        for (TroopUnit unit : members) if (unit instanceof Skeleton) result.add((Skeleton) unit);
        return Collections.unmodifiableList(result);
    }

    public List<TroopUnit> getUnits() { return Collections.unmodifiableList(members); }

    @Override public void update(Arena arena) {
        for (TroopUnit member : new ArrayList<TroopUnit>(members)) member.update(arena);
        removeDeadMembers();
        updateArmyStats();
    }

    @Override public void act(Arena arena) { update(arena); }
    @Override public void attack(Arena arena) { /* Each skeleton attacks during its own update */ }

    @Override public void takeDamage(int amount) {
        for (TroopUnit member : members) {
            if (member.isAlive()) {
                member.takeDamage(amount);
                break;
            }
        }
        removeDeadMembers();
        updateArmyStats();
    }

    @Override public boolean isAlive() { return !members.isEmpty(); }

    @Override public int getHealth() {
        int total = 0;
        for (TroopUnit member : members) total += member.getHealth();
        return total;
    }

    @Override public Point getLocation() {
        return members.isEmpty() ? super.getLocation() : members.get(0).getLocation();
    }

    private void removeDeadMembers() {
        for (int i = members.size() - 1; i >= 0; i--) {
            if (!members.get(i).isAlive()) removeUnit(members.get(i));
        }
    }

    private void updateArmyStats() {
        health = getHealth();
        if (members.isEmpty()) state = State.DEAD;
        else {
            Point p = members.get(0).getLocation();
            x = p.x;
            y = p.y;
        }
        aiState = members.isEmpty() ? AIState.DEAD : AIState.IDLE;
    }

    @Override public void draw(Graphics g) {
        for (TroopUnit member : members) member.draw(g);
    }
}
