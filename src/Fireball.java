/** Fireball spell: 4 elixir, big damage in a medium circle. */
public class Fireball extends SpellCard {
    public static final int FIREBALL_DAMAGE = 325;

    public Fireball() {
        super("Fireball", 4, FIREBALL_DAMAGE, 60);
    }
}
