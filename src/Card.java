/**
 * A card in the deck. Each subclass decides what deploy() puts on the field.
 */
public abstract class Card {
    protected String name;
    protected int cost;

    /** ADDED: constructor. */
    public Card(String name, int cost) {
        this.name = name;
        this.cost = cost;
    }

    public String getCardName() {
        return name;
    }

    public int getCost() {
        return cost;
    }

    public abstract void deploy(int x, int y, Team team, Arena arena);
}
