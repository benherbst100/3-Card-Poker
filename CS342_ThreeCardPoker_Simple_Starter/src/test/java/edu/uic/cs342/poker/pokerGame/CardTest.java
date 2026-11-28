package edu.uic.cs342.poker.pokerGame;

import edu.uic.cs342.poker.testutil.JavaFxToolkitExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(JavaFxToolkitExtension.class)
class CardTest {

    @Test
    @DisplayName("Constructor stores suit and rank")
    void storesSuitAndRank() {
        Card card = new Card(Suit.Heart, 7);
        assertEquals(Suit.Heart, card.getSuit());
        assertEquals(7, card.getRank());
    }

    @ParameterizedTest(name = "every rank of {0} has a loadable card image")
    @EnumSource(Suit.class)
    void everyCardHasLoadableImage(Suit suit) {
        for (int rank = 2; rank <= 14; rank++) {
            Card card = new Card(suit, rank);
            assertNotNull(card.getImage(), "No ImageView for " + rank + " of " + suit);
            assertNotNull(card.getImage().getImage(), "No Image for " + rank + " of " + suit);
            assertFalse(card.getImage().getImage().isError(),
                    "Image failed to load for " + rank + " of " + suit);
        }
    }

    @Test
    @DisplayName("Card image is loaded from the classpath, not a machine-specific absolute path")
    void imageLoadedFromClasspath() {
        Card card = new Card(Suit.Club, 2);
        String url = card.getImage().getImage().getUrl();
        // The classpath URL itself contains the build folder (and so "Users" on Windows),
        // so compare against what the classpath resolves rather than searching the string.
        String expected = Card.class
                .getResource("/edu/uic/cs342/poker/images/playing_cards/2_of_clubs.png")
                .toExternalForm();
        assertEquals(expected, url);
        assertFalse(url.contains("src/main"), "Card image is read from the source tree: " + url);
    }

    @Test
    @DisplayName("Different cards get different images")
    void differentCardsDifferentImages() {
        String a = new Card(Suit.Spade, 14).getImage().getImage().getUrl();
        String b = new Card(Suit.Spade, 13).getImage().getImage().getUrl();
        String c = new Card(Suit.Heart, 14).getImage().getImage().getUrl();
        assertNotEquals(a, b);
        assertNotEquals(a, c);
    }

    @Test
    @DisplayName("Same-suit cards compare by rank")
    void sameSuitComparesByRank() {
        Card low = new Card(Suit.Diamond, 3);
        Card high = new Card(Suit.Diamond, 10);
        assertTrue(low.compareTo(high) < 0);
        assertTrue(high.compareTo(low) > 0);
    }

    @Test
    @DisplayName("A card compares equal to an identical card")
    void identicalCardsCompareEqual() {
        assertEquals(0, new Card(Suit.Club, 9).compareTo(new Card(Suit.Club, 9)));
    }

    @Test
    @DisplayName("compareTo is antisymmetric across different suits (Comparable contract)")
    void compareToIsAntisymmetric() {
        List<String> violations = new ArrayList<>();
        for (Suit s1 : Suit.values()) {
            for (Suit s2 : Suit.values()) {
                if (s1 == s2) continue;
                Card a = new Card(s1, 5);
                Card b = new Card(s2, 5);
                int ab = Integer.signum(a.compareTo(b));
                int ba = Integer.signum(b.compareTo(a));
                if (ab != -ba) {
                    violations.add(s1 + " vs " + s2 + " -> " + ab + " / " + ba);
                }
            }
        }
        assertTrue(violations.isEmpty(), "compareTo violates antisymmetry: " + violations);
    }

    @Test
    @DisplayName("compareTo is transitive across suits")
    void compareToIsTransitive() {
        Card[] cards = {
                new Card(Suit.Spade, 4), new Card(Suit.Heart, 4),
                new Card(Suit.Club, 4), new Card(Suit.Diamond, 4)
        };
        for (Card a : cards) {
            for (Card b : cards) {
                for (Card c : cards) {
                    if (a == b || b == c || a == c) continue;
                    if (a.compareTo(b) > 0 && b.compareTo(c) > 0) {
                        assertTrue(a.compareTo(c) > 0,
                                "Not transitive: " + a.getSuit() + " > " + b.getSuit()
                                        + " > " + c.getSuit() + " but not " + a.getSuit() + " > " + c.getSuit());
                    }
                }
            }
        }
    }

    @Test
    @DisplayName("Sorting a single-suit hand orders it by ascending rank")
    void sortSingleSuitHand() {
        ArrayList<Card> hand = new ArrayList<>(List.of(
                new Card(Suit.Spade, 12), new Card(Suit.Spade, 2), new Card(Suit.Spade, 7)));
        hand.sort(null);
        assertEquals(List.of(2, 7, 12), hand.stream().map(Card::getRank).toList());
    }
}
