package study.cards;
import java.util.*;
public class CardSet {
    public record Card(int id) {
        public Card { if (id < 0 || id >= 52) throw new IllegalArgumentException("Код карты 0..51"); }
        @Override public String toString() {
            String[] ranks = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "В", "Д", "К", "Т"};
            return ranks[id % 13] + new String[]{"пики", "червы", "бубны", "трефы"}[id / 13];
        }
    }
    private final Card[] stack = new Card[52];
    private final BitSet inPack = new BitSet(52);
    private int size = 52;
    public CardSet() { for (int i = 0; i < 52; i++) stack[i] = new Card(i); inPack.set(0, 52); }
    public int size() { return size; }
    public void shuffle(Random random) {
        Objects.requireNonNull(random);
        for (int i = size - 1; i > 0; i--) {
            int j = random.nextInt(i + 1); Card temp = stack[i]; stack[i] = stack[j]; stack[j] = temp;
        }
    }
    public Card drawTo(Collection<Card> hand) {
        Objects.requireNonNull(hand);
        if (size == 0) throw new NoSuchElementException("Нет карт");
        Card card = stack[size - 1];
        if (!hand.add(card)) throw new IllegalArgumentException("Не удалось передать карту");
        stack[--size] = null; inPack.clear(card.id()); return card;
    }
    public void putBack(Card card, Collection<Card> hand) {
        Objects.requireNonNull(card); Objects.requireNonNull(hand);
        if (inPack.get(card.id())) throw new IllegalArgumentException("Дубликат карты");
        if (!hand.remove(card)) throw new IllegalArgumentException("Карта отсутствует у игрока");
        stack[size++] = card; inPack.set(card.id());
    }
    public static void main(String[] args) {
        CardSet deck = new CardSet(); deck.shuffle(new Random());
        Set<Card> hand = new LinkedHashSet<>();
        for (int i = 0; i < 5; i++) deck.drawTo(hand);
        System.out.println(hand); System.out.println("В колоде: " + deck.size());
        Card first = hand.iterator().next(); deck.putBack(first, hand);
        try { deck.putBack(first, hand); } catch (IllegalArgumentException ex) { System.out.println(ex.getMessage()); }
        System.out.println("После возврата: " + deck.size());
    }
}
