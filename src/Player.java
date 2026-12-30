/**
 * The human player. Bot extends this.
 * playCard() follows the "Play a card" flowchart.
 */
public class Player {
    protected String name;
    protected int trophies;
    protected Team team;
    protected Elixir elixir;
    protected Deck deck;

    /** ADDED: constructor for the human player. */
    public Player(String name, int trophies) {
        this(name, trophies, Team.PLAYER);
    }

    /** ADDED: constructor used by Bot (team = BOT). */
    protected Player(String name, int trophies, Team team) {
        this.name = name;
        this.trophies = trophies;
        this.team = team;
        resetForMatch();
    }

    /** ADDED: fresh elixir + shuffled deck at the start of every match. */
    public void resetForMatch() {
        elixir = new Elixir();
        deck = Deck.createDefaultDeck();
    }

    /**
     * Inside own half? -> enough elixir? -> spend -> deploy -> next card.
     * @return false if the card could not be played (UI flashes it red)
     */
    public boolean playCard(int index, int x, int y, Arena arena) {
        if (index < 0 || index >= deck.getHand().size()) {
            return false;
        }
        Card card = deck.getHand().get(index);

        if (card instanceof SpellCard) {
            // spells can go anywhere on the field
            if (x < 0 || y < 0 || x >= arena.getWidth() || y >= arena.getHeight()) {
                return false;
            }
        } else if (!arena.isValidDrop(x, y, team)) {
            return false;
        }

        if (!elixir.canAfford(card.getCost())) {
            return false;
        }

        elixir.spend(card.getCost());
        deck.useCard(index);
        card.deploy(x, y, team, arena);
        if (!(card instanceof SpellCard)) {
            SoundManager.play("deploy");
        }
        return true;
    }

    // ---------- ADDED getters / helpers ----------
    public String getName() {
        return name;
    }

    public int getTrophies() {
        return trophies;
    }

    public void addTrophies(int amount) {
        trophies = Math.max(0, trophies + amount);
    }

    public Team getTeam() {
        return team;
    }

    public Elixir getElixir() {
        return elixir;
    }

    public Deck getDeck() {
        return deck;
    }
}
