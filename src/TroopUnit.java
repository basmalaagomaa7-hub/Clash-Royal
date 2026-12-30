/**
 * Base class for the mobile units shown in the UML diagram.
 * Troop is kept as the game's existing movement/rendering base class.
 */
public abstract class TroopUnit extends Troop {
    protected Player owner;
    protected double movementSpeed;
    protected int attackRange;
    protected double attackSpeed;
    protected TargetPriority targetPriority;
    protected AIState aiState;
    private Arena currentArena;

    // the owner is the Player who deployed the unit.
    public TroopUnit(int x, int y, Player owner, int hitpoints,
                     double movementSpeed, int attackRange, int damage,
                     double attackSpeed, TargetPriority targetPriority) {
        this(x, y, owner == null ? Team.PLAYER : owner.getTeam(), hitpoints,
             movementSpeed, attackRange, damage, attackSpeed, targetPriority);
        this.owner = owner;
    }

    // Used by the current card/factory , which passes Team rather than Player.
    public TroopUnit(int x, int y, Team team, int hitpoints,
                     double movementSpeed, int attackRange, int damage,
                     double attackSpeed, TargetPriority targetPriority) {
        super(x, y, team, hitpoints, damage, (int)movementSpeed,
              attackRange, GamePanel.ticks(attackSpeed > 0 ? 1.0 / attackSpeed : 1.0),
              targetPriority == TargetPriority.BUILDINGS_ONLY
                  ? new BuildingsOnlyTarget() : new NearestEnemyTarget());
        this.movementSpeed = movementSpeed;
        this.attackRange = attackRange;
        this.attackSpeed = attackSpeed;
        this.targetPriority = targetPriority;
        this.aiState = AIState.IDLE;
    }

    public void update(Arena arena) {
        currentArena = arena;
        super.act(arena);
        if (!isAlive()) aiState = AIState.DEAD;
        else if (state == State.ATTACKING) aiState = AIState.ATTACKING;
        else if (state == State.WALKING) aiState = AIState.WALKING;
        else aiState = AIState.IDLE;
    }

    @Override
    public void act(Arena arena) {
        update(arena);
    }

    // Troop calls this method when its selected target is in range.
    @Override
    protected void attack(IDamageable target) {
        if (target != null && currentArena != null) {
            this.target = target;
            attack(currentArena);
        }
    }

    public abstract void attack(Arena arena);

    public void moveTowardTarget(Arena arena) {
        if (target != null) moveTowards(target);
    }

    public AIState getAIState() { return aiState; }
    public TargetPriority getTargetPriority() { return targetPriority; }
    public Player getOwner() { return owner; }
    public int getX() { return x; }
    public int getY() { return y; }
}
