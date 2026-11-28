package edu.uic.cs342.poker.pokerGame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HandTypeTest {

    @Test
    @DisplayName("Hand types are declared from lowest to highest, so ordinal order = hand strength")
    void declarationOrderMatchesRanking() {
        assertArrayEquals(new HandType[]{
                HandType.HighCard,
                HandType.Pair,
                HandType.Flush,
                HandType.Straight,
                HandType.ThreeOfAKind,
                HandType.StraightFlush
        }, HandType.values());
    }

    @Test
    @DisplayName("A stronger hand compares greater (compareTo > 0)")
    void strongerHandComparesLower() {
        assertTrue(HandType.StraightFlush.compareTo(HandType.HighCard) > 0);
        assertTrue(HandType.Straight.compareTo(HandType.Flush) > 0);
        assertTrue(HandType.Pair.compareTo(HandType.HighCard) > 0);
    }

    @Test
    @DisplayName("Hand types print readable names for the result labels")
    void readableNames() {
        assertEquals("High Card", HandType.HighCard.toString());
        assertEquals("Three of a Kind", HandType.ThreeOfAKind.toString());
        assertEquals("Straight Flush", HandType.StraightFlush.toString());
        assertEquals(HandType.ThreeOfAKind, HandType.valueOf("ThreeOfAKind"), "enum names unchanged");
    }
}
