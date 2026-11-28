package edu.uic.cs342.poker.pokerGame;

import edu.uic.cs342.poker.testutil.JavaFxToolkitExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(JavaFxToolkitExtension.class)
class DeckTest {

    private Deck deck;

    @BeforeEach
    void setUp() {
        deck = new Deck();
    }

    private List<Card> dealAll(Deck d) {
        List<Card> out = new ArrayList<>();
        while (!d.isEmpty()) {
            out.add(d.deal());
        }
        return out;
    }

    private static String key(Card c) {
        return c.getRank() + "-" + c.getSuit();
    }

    @Test
    @DisplayName("New deck has 52 cards and is not empty")
    void newDeckHas52Cards() {
        assertEquals(52, deck.size());
        assertFalse(deck.isEmpty());
    }

    @Test
    @DisplayName("New deck contains 52 distinct suit/rank combinations")
    void allCardsUnique() {
        Set<String> keys = dealAll(deck).stream().map(DeckTest::key).collect(Collectors.toSet());
        assertEquals(52, keys.size());
    }

    @Test
    @DisplayName("Each suit appears exactly 13 times")
    void thirteenPerSuit() {
        Map<Suit, Long> bySuit = dealAll(deck).stream()
                .collect(Collectors.groupingBy(Card::getSuit, Collectors.counting()));
        assertEquals(4, bySuit.size());
        bySuit.values().forEach(n -> assertEquals(13L, n));
    }

    @Test
    @DisplayName("Each rank appears exactly 4 times")
    void fourPerRank() {
        Map<Integer, Long> byRank = dealAll(deck).stream()
                .collect(Collectors.groupingBy(Card::getRank, Collectors.counting()));
        assertEquals(13, byRank.size());
        byRank.values().forEach(n -> assertEquals(4L, n));
    }

    @Test
    @DisplayName("Card ranks follow the spec: 2 through 14 (Ace = 14)")
    void ranksAreTwoThroughFourteen() {
        Set<Integer> ranks = dealAll(deck).stream().map(Card::getRank).collect(Collectors.toSet());
        Set<Integer> expected = new HashSet<>();
        for (int r = 2; r <= 14; r++) expected.add(r);
        assertEquals(expected, ranks);
    }

    @Test
    @DisplayName("Dealing removes exactly one card")
    void dealReducesSize() {
        deck.deal();
        assertEquals(51, deck.size());
        deck.deal();
        deck.deal();
        assertEquals(49, deck.size());
    }

    @Test
    @DisplayName("A dealt card is never dealt again")
    void dealtCardNotDealtAgain() {
        Card first = deck.deal();
        List<Card> rest = dealAll(deck);
        assertEquals(51, rest.size());
        assertTrue(rest.stream().noneMatch(c -> key(c).equals(key(first))));
    }

    @Test
    @DisplayName("Dealing all 52 cards empties the deck")
    void dealAllEmptiesDeck() {
        assertEquals(52, dealAll(deck).size());
        assertTrue(deck.isEmpty());
        assertEquals(0, deck.size());
    }

    @Test
    @DisplayName("Dealing from an empty deck throws")
    void dealFromEmptyThrows() {
        dealAll(deck);
        assertThrows(NoSuchElementException.class, deck::deal);
    }

    @Test
    @DisplayName("Shuffling keeps the same 52 cards")
    void shufflePreservesContents() {
        deck.shuffle();
        assertEquals(52, deck.size());
        Set<String> keys = dealAll(deck).stream().map(DeckTest::key).collect(Collectors.toSet());
        assertEquals(52, keys.size());
    }

    @Test
    @DisplayName("Shuffling a partially dealt deck keeps its remaining size")
    void shufflePartialDeck() {
        for (int i = 0; i < 10; i++) deck.deal();
        deck.shuffle();
        assertEquals(42, deck.size());
    }

    @Test
    @DisplayName("Two new decks are shuffled into different orders")
    void newDecksAreShuffled() {
        List<String> a = dealAll(new Deck()).stream().map(DeckTest::key).toList();
        List<String> b = dealAll(new Deck()).stream().map(DeckTest::key).toList();
        // Probability of identical order for two fair shuffles is 1/52!
        assertNotEquals(a, b);
    }
}
