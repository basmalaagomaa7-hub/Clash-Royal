import java.awt.Graphics;

public class Knight extends TroopUnit {
    private int swipeFramesLeft;

    public Knight(int x, int y, Team team) {
        super(x, y, team, 1450, 1.5, 30, 100, 1.0, TargetPriority.GROUND);
    }

    public Knight(int x, int y, Player owner) {
        super(x, y, owner, 1450, 1.5, 30, 100, 1.0, TargetPriority.GROUND);
    }

    @Override public void update(Arena arena) {
        if (swipeFramesLeft > 0) swipeFramesLeft--;
        super.update(arena);
    }

    @Override public void attack(Arena arena) {
        if (target != null) {
            target.takeDamage(damage);
            swipeFramesLeft = 10;
            attackFlash = 4;
            SoundManager.play("sword");
        }
    }

    public void playSwipeAnimation() { swipeFramesLeft = 10; }
    public int getSwipeFramesLeft() { return swipeFramesLeft; }
    @Override public void draw(Graphics g) { drawUnit(g, "knight", 11, "K"); }
}
