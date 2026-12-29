import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 8 cards: 4 in hand, the other 4 wait in a queue.
 * When you play a hand card it goes to the back of the queue
 * and the front of the queue takes its place (like the real game).
 */
public class Deck {
    /** ADDED: hand size constant. */
    public static final int HAND_SIZE = 4;

    private List<Card> cards; // the waiting queue (rest of the 8)
    private List<Card> hand;  // the 4 playable cards

    /** ADDED: constructor that shuffles and deals the first hand. */
    public Deck(List<Card> allCards) {
        cards = new ArrayList<Card>(allCards);
        Collections.shuffle(cards);
        hand = new ArrayList<Card>();
        for (int i = 0; i < HAND_SIZE && !cards.isEmpty(); i++) {
            hand.add(cards.remove(0));
        }
    }

    public List<Card> getHand() {
        return Collections.unmodifiableList(hand);
    }

    /** Takes the card out of the hand and replaces it with the next one. */
    public Card useCard(int index) {
        Card used = hand.get(index);
        Card next = cards.remove(0);
        hand.set(index, next);
        cards.add(used);
        return used;
    }

    /** ADDED: the "Next" preview in the HUD. */
    public Card getNextCard() {
        return cards.isEmpty() ? null : cards.get(0);
    }

    /** ADDED: the default 8-card battle deck. */
    public static Deck createDefaultDeck() {
        List<Card> list = new ArrayList<Card>();
        list.add(new TroopCard("Knight", 3, "Knight", 1));
        list.add(new TroopCard("Archers", 3, "Archer", 2));
        list.add(new TroopCard("Giant", 5, "Giant", 1));
        list.add(new TroopCard("Musketeer", 4, "Musketeer", 1));
        list.add(new TroopCard("Skeletons", 1, "Skeleton", 3));
        list.add(new TroopCard("Skel. Army", 3, "SkeletonArmy", 1));
        list.add(new BuildingCard("Cannon", 3, "Cannon"));
        list.add(new Fireball());
        return new Deck(list);
    }
}
