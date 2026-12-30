/**
 * Which side an entity / player belongs to.
 * UML: <<enumeration>> Team { PLAYER, BOT }
 */
public enum Team {
    PLAYER,
    BOT;

    /** ADDED: returns the other team (used for crowns and enemy checks). */
    public Team opposite() {
        return this == PLAYER ? BOT : PLAYER;
    }
}
