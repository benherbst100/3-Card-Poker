package edu.uic.cs342.poker.pokerGame;

import edu.uic.cs342.poker.testutil.JavaFxToolkitExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;

import static edu.uic.cs342.poker.pokerGame.Suit.*;
import static edu.uic.cs342.poker.pokerGame.ThreeCardLogic.*;
import static edu.uic.cs342.poker.testutil.GameTestUtil.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(JavaFxToolkitExtension.class)
class ThreeCardLogicTest {

    // ------------------------------------------------------------------ evalHand

    @Nested
    @DisplayName("evalHand / handType")
    class Classification {

        @Test
        @DisplayName("5-6-7 suited is a straight flush (1)")
        void straightFlush() {
            assertEquals(STRAIGHT_FLUSH, evalHand(hand(c(6, Heart), c(5, Heart), c(7, Heart))));
        }

        @Test
        @DisplayName("A-2-3 suited is a straight flush (Ace low)")
        void straightFlushWheel() {
            assertEquals(STRAIGHT_FLUSH, evalHand(hand(c(3, Club), c(A, Club), c(2, Club))));
        }

        @Test
        @DisplayName("Q-K-A suited is a straight flush (Ace high)")
        void straightFlushAceHigh() {
            assertEquals(STRAIGHT_FLUSH, evalHand(hand(c(Q, Spade), c(K, Spade), c(A, Spade))));
        }

        @Test
        @DisplayName("Three sevens is three of a kind (2)")
        void threeOfAKind() {
            assertEquals(THREE_OF_A_KIND, evalHand(hand(c(7, Spade), c(7, Heart), c(7, Diamond))));
        }

        @Test
        @DisplayName("4-5-6 offsuit is a straight (3)")
        void straight() {
            assertEquals(STRAIGHT, evalHand(hand(c(4, Club), c(5, Diamond), c(6, Spade))));
        }

        @Test
        @DisplayName("A-2-3 offsuit is a straight (was mis-scored as high card)")
        void wheelStraightOffsuit() {
            assertEquals(STRAIGHT, evalHand(hand(c(A, Heart), c(2, Club), c(3, Diamond))));
        }

        @Test
        @DisplayName("K-A-2 does not wrap around")
        void noWrapAround() {
            assertEquals(HIGH_CARD, evalHand(hand(c(K, Heart), c(A, Club), c(2, Diamond))));
        }

        @Test
        @DisplayName("2-9-K suited is a flush (4)")
        void flush() {
            assertEquals(FLUSH, evalHand(hand(c(2, Heart), c(9, Heart), c(K, Heart))));
        }

        @Test
        @DisplayName("Pair is found whichever position the odd card is in (5)")
        void pairAnyPosition() {
            assertEquals(PAIR, evalHand(hand(c(9, Club), c(3, Club), c(9, Heart))));
            assertEquals(PAIR, evalHand(hand(c(2, Club), c(J, Club), c(J, Heart))));
        }

        @Test
        @DisplayName("2-9-K offsuit is high card (0)")
        void highCard() {
            assertEquals(HIGH_CARD, evalHand(hand(c(2, Spade), c(9, Heart), c(K, Diamond))));
        }

        @Test
        @DisplayName("evalHand doesn't depend on the order the cards are passed in")
        void orderIndependent() {
            assertEquals(evalHand(hand(c(Q, Heart), c(K, Club), c(A, Diamond))),
                    evalHand(hand(c(A, Diamond), c(Q, Heart), c(K, Club))));
        }

        @Test
        @DisplayName("Hands that aren't exactly 3 cards are rejected")
        void wrongSize() {
            assertThrows(IllegalArgumentException.class, () -> evalHand(hand(c(2, Heart), c(3, Heart))));
            assertThrows(IllegalArgumentException.class, () -> evalHand(new ArrayList<>()));
        }
    }

    // ------------------------------------------------------------------ pair plus

    @Nested
    @DisplayName("evalPPWinnings")
    class PairPlus {

        @ParameterizedTest(name = "{0} pays {1}:1")
        @CsvSource({"StraightFlush,40", "ThreeOfAKind,30", "Straight,6", "Flush,3", "Pair,1", "HighCard,0"})
        void multipliers(HandType type, int multiplier) {
            assertEquals(multiplier, pairPlusMultiplier(type));
        }

        @Test
        @DisplayName("Straight flush on a $10 bet wins $400")
        void straightFlushPays() {
            assertEquals(400, evalPPWinnings(hand(c(5, Heart), c(6, Heart), c(7, Heart)), 10));
        }

        @Test
        @DisplayName("Three of a kind on a $5 bet wins $150")
        void tripsPays() {
            assertEquals(150, evalPPWinnings(hand(c(7, Spade), c(7, Heart), c(7, Diamond)), 5));
        }

        @Test
        @DisplayName("Straight on a $25 bet wins $150")
        void straightPays() {
            assertEquals(150, evalPPWinnings(hand(c(4, Club), c(5, Diamond), c(6, Spade)), 25));
        }

        @Test
        @DisplayName("Flush on a $10 bet wins $30")
        void flushPays() {
            assertEquals(30, evalPPWinnings(hand(c(2, Heart), c(9, Heart), c(K, Heart)), 10));
        }

        @Test
        @DisplayName("Pair on a $10 bet wins $10")
        void pairPays() {
            assertEquals(10, evalPPWinnings(hand(c(K, Spade), c(4, Heart), c(K, Diamond)), 10));
        }

        @Test
        @DisplayName("High card loses the Pair Plus bet (returns 0)")
        void highCardLoses() {
            assertEquals(0, evalPPWinnings(hand(c(2, Spade), c(9, Heart), c(A, Diamond)), 25));
        }

        @Test
        @DisplayName("No Pair Plus bet means no winnings, even with a great hand")
        void zeroBet() {
            assertEquals(0, evalPPWinnings(hand(c(5, Heart), c(6, Heart), c(7, Heart)), 0));
        }
    }

    // ------------------------------------------------------------------ compareHands

    @Nested
    @DisplayName("compareHands")
    class Comparison {

        @Test
        @DisplayName("Higher hand type wins: player straight beats dealer flush")
        void straightBeatsFlush() {
            assertEquals(PLAYER_WINS, compareHands(
                    hand(c(2, Heart), c(9, Heart), c(K, Heart)),
                    hand(c(Q, Diamond), c(J, Diamond), c(10, Club))));
        }

        @Test
        @DisplayName("Dealer wins with the better hand type")
        void dealerWins() {
            assertEquals(DEALER_WINS, compareHands(
                    hand(c(7, Spade), c(7, Heart), c(7, Diamond)),
                    hand(c(2, Spade), c(2, Heart), c(9, Club))));
        }

        @Test
        @DisplayName("Higher pair beats lower pair")
        void higherPair() {
            assertEquals(PLAYER_WINS, compareHands(
                    hand(c(K, Spade), c(K, Heart), c(4, Club)),
                    hand(c(A, Spade), c(A, Heart), c(2, Club))));
        }

        @Test
        @DisplayName("Same pair: kicker decides (was a push before)")
        void pairKicker() {
            assertEquals(PLAYER_WINS, compareHands(
                    hand(c(9, Spade), c(9, Heart), c(3, Club)),
                    hand(c(9, Club), c(9, Diamond), c(K, Club))));
        }

        @Test
        @DisplayName("High card: same top card, second card decides (was a push before)")
        void highCardSecondCard() {
            assertEquals(DEALER_WINS, compareHands(
                    hand(c(K, Spade), c(10, Heart), c(3, Club)),
                    hand(c(K, Club), c(9, Diamond), c(4, Heart))));
        }

        @Test
        @DisplayName("Flush: K-high beats Q-J-high (old sum-of-ranks rule got this wrong)")
        void flushHighCardNotSum() {
            // K+9+2 = 24 < Q+J+3 = 26, but K-high flush is the better hand.
            assertEquals(PLAYER_WINS, compareHands(
                    hand(c(Q, Club), c(J, Club), c(3, Club)),
                    hand(c(K, Heart), c(9, Heart), c(2, Heart))));
        }

        @Test
        @DisplayName("A-2-3 is the lowest straight: 2-3-4 beats it")
        void wheelIsLowestStraight() {
            assertEquals(PLAYER_WINS, compareHands(
                    hand(c(A, Heart), c(2, Club), c(3, Diamond)),
                    hand(c(2, Spade), c(3, Heart), c(4, Club))));
        }

        @Test
        @DisplayName("Q-K-A is the highest straight")
        void aceHighStraight() {
            assertEquals(DEALER_WINS, compareHands(
                    hand(c(Q, Heart), c(K, Club), c(A, Diamond)),
                    hand(c(J, Spade), c(Q, Spade), c(K, Heart))));
        }

        @Test
        @DisplayName("Identical ranks in different suits tie (0)")
        void exactTie() {
            assertEquals(TIE, compareHands(
                    hand(c(2, Spade), c(9, Heart), c(K, Diamond)),
                    hand(c(2, Club), c(9, Diamond), c(K, Heart))));
        }
    }

    // ------------------------------------------------------------------ dealer qualification

    @Nested
    @DisplayName("dealerQualifies")
    class Qualification {

        @Test
        @DisplayName("Jack-high does not qualify")
        void jackHigh() {
            assertFalse(dealerQualifies(hand(c(2, Spade), c(7, Heart), c(J, Diamond))));
        }

        @Test
        @DisplayName("Queen-high qualifies (boundary)")
        void queenHigh() {
            assertTrue(dealerQualifies(hand(c(2, Spade), c(7, Heart), c(Q, Diamond))));
        }

        @Test
        @DisplayName("Ace-high qualifies")
        void aceHigh() {
            assertTrue(dealerQualifies(hand(c(A, Spade), c(4, Heart), c(9, Diamond))));
        }

        @Test
        @DisplayName("Any pair qualifies even with every card below a Queen")
        void lowPair() {
            assertTrue(dealerQualifies(hand(c(2, Spade), c(2, Heart), c(5, Diamond))));
        }

        @Test
        @DisplayName("A-2-3 straight qualifies even though its 'top' card is 3")
        void wheelQualifies() {
            assertTrue(dealerQualifies(hand(c(A, Spade), c(2, Heart), c(3, Diamond))));
        }
    }
}
