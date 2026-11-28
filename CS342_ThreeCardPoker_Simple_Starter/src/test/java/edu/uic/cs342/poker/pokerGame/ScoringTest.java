package edu.uic.cs342.poker.pokerGame;

import edu.uic.cs342.poker.testutil.JavaFxToolkitExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static edu.uic.cs342.poker.pokerGame.Suit.*;
import static edu.uic.cs342.poker.testutil.GameTestUtil.*;
import static org.junit.jupiter.api.Assertions.*;

/** Round resolution through Game.scoreHands(): who wins and exactly how money moves. */
@ExtendWith(JavaFxToolkitExtension.class)
class ScoringTest {

    @BeforeEach
    void reset() {
        resetGame();
    }

    private static double p1() { return Game.getPlayer1().getMoney(); }
    private static double p2() { return Game.getPlayer2().getMoney(); }

    private static void dealer(Card... cards) { setHand(Game.getDealer(), cards); }
    private static void player1(Card... cards) { setHand(Game.getPlayer1(), cards); }
    private static void player2(Card... cards) { setHand(Game.getPlayer2(), cards); }

    /** A qualifying dealer pair of 2s that both "filler" hands below beat or lose to predictably. */
    private static void dealerPairOfTwos() { dealer(c(2, Spade), c(2, Heart), c(9, Club)); }
    private static void p2Filler() { player2(c(3, Club), c(5, Diamond), c(8, Spade)); }

    // ------------------------------------------------------------------ ante + play

    @Test
    @DisplayName("Win against a qualifying dealer pays Ante and Play 1:1 (+2x ante)")
    void winPaysAnteAndPlay() {
        bet(true, 10, 0);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        dealerPairOfTwos();
        player1(c(7, Spade), c(7, Heart), c(7, Diamond));
        p2Filler();
        Game.scoreHands();
        assertEquals(120.0, p1());
        assertEquals(Game.Outcome.WON, Game.getPlayer1Outcome());
        assertEquals(20.0, Game.getPlayer1Net());
    }

    @Test
    @DisplayName("Loss to a qualifying dealer costs Ante and Play (-2x ante)")
    void lossCostsAnteAndPlay() {
        bet(true, 15, 0);
        bet(false, 5, 0);
        decide(true, true);
        decide(false, true);
        dealer(c(7, Spade), c(7, Heart), c(7, Diamond));
        player1(c(2, Spade), c(2, Heart), c(9, Club));
        p2Filler();
        Game.scoreHands();
        assertEquals(70.0, p1());
        assertEquals(90.0, p2());
        assertTrue(Game.getPlayer1Lost().get());
    }

    @Test
    @DisplayName("Player 1 and player 2 are paid the same way (old code: P1 '=', P2 '+=')")
    void playersTreatedSymmetrically() {
        bet(true, 10, 0);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        dealerPairOfTwos();
        player1(c(7, Spade), c(7, Heart), c(7, Diamond));
        player2(c(8, Spade), c(8, Heart), c(8, Diamond));
        Game.scoreHands();
        assertEquals(p1(), p2());
        assertEquals(10.0, Game.getPlayer1PlayBet());
        assertEquals(10.0, Game.getPlayer2PlayBet());
    }

    @Test
    @DisplayName("Play wager always equals the Ante")
    void playEqualsAnte() {
        bet(true, 7, 0);
        decide(true, true);
        assertEquals(7.0, Game.getPlayer1PlayBet());
    }

    @Test
    @DisplayName("Exact tie with a qualifying dealer is a push: no money moves")
    void tieIsPush() {
        bet(true, 10, 0);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        dealer(c(2, Spade), c(9, Heart), c(K, Diamond));
        player1(c(2, Club), c(9, Diamond), c(K, Heart));
        p2Filler();
        Game.scoreHands();
        assertEquals(100.0, p1());
        assertEquals(Game.Outcome.PUSH, Game.getPlayer1Outcome());
        assertFalse(Game.getPlayer1Lost().get());
    }

    @Test
    @DisplayName("Flush tie-break uses high card, not the sum of ranks")
    void flushTieBreakMoney() {
        bet(true, 10, 0);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        dealer(c(Q, Club), c(J, Club), c(3, Club));     // sum 26
        player1(c(K, Heart), c(9, Heart), c(2, Heart)); // sum 24, but K-high
        p2Filler();
        Game.scoreHands();
        assertEquals(120.0, p1());
    }

    // ------------------------------------------------------------------ dealer doesn't qualify

    @Test
    @DisplayName("Dealer doesn't qualify: Play returned and Ante carried, so no money moves")
    void dealerNotQualified() {
        bet(true, 10, 0);
        bet(false, 20, 0);
        decide(true, true);
        decide(false, true);
        dealer(c(2, Spade), c(7, Heart), c(J, Diamond));
        player1(c(3, Spade), c(4, Heart), c(9, Club));
        player2(c(5, Spade), c(5, Heart), c(9, Diamond));
        Game.scoreHands();
        assertEquals(100.0, p1());
        assertEquals(100.0, p2());
        assertFalse(Game.isDealerQualified());
        assertEquals(Game.Outcome.DEALER_NOT_QUALIFIED, Game.getPlayer1Outcome());
        assertTrue(Game.hasCarriedAnte(Game.getPlayer1()));
    }

    @Test
    @DisplayName("Carried ante is still placed next round and can't be changed")
    void carriedAnteSurvivesPlayAgain() {
        bet(true, 10, 0);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        dealer(c(2, Spade), c(7, Heart), c(J, Diamond));
        player1(c(3, Spade), c(4, Heart), c(9, Club));
        p2Filler();
        Game.scoreHands();

        Game.playAgain();
        assertEquals(10.0, Game.getPlayer1Bet());
        Game.isPlayer1Turn().set(true);
        Game.assignBet(25);
        assertEquals(10.0, Game.getPlayer1Bet(), "carried ante must not be replaced");
    }

    @Test
    @DisplayName("Carried ante resolves normally once the dealer qualifies")
    void carriedAnteResolves() {
        Game.getPlayer1().setAnteBet(10);
        Game.getPlayer1().setAnteCarried(true);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        dealerPairOfTwos();
        player1(c(7, Spade), c(7, Heart), c(7, Diamond));
        p2Filler();
        Game.scoreHands();
        assertEquals(120.0, p1());
        assertFalse(Game.hasCarriedAnte(Game.getPlayer1()));
    }

    // ------------------------------------------------------------------ pair plus

    @Test
    @DisplayName("Pair Plus pays by the table on top of the Ante result (trips 30:1)")
    void pairPlusPaysByTable() {
        bet(true, 10, 5);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        dealerPairOfTwos();
        player1(c(7, Spade), c(7, Heart), c(7, Diamond));
        p2Filler();
        Game.scoreHands();
        assertEquals(100 + 20 + 150, p1());
    }

    @Test
    @DisplayName("Pair Plus loses on high card even if the player beats the dealer")
    void pairPlusLosesOnHighCard() {
        bet(true, 10, 10);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        dealer(c(2, Diamond), c(9, Heart), c(K, Club));
        player1(c(4, Spade), c(8, Club), c(A, Diamond));
        p2Filler();
        Game.scoreHands();
        assertEquals(100 + 20 - 10, p1());
    }

    @Test
    @DisplayName("Pair Plus is paid even when the dealer doesn't qualify")
    void pairPlusIndependentOfDealer() {
        bet(true, 10, 10);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        dealer(c(2, Spade), c(7, Heart), c(J, Diamond));
        player1(c(2, Heart), c(9, Heart), c(K, Heart));   // flush 3:1
        p2Filler();
        Game.scoreHands();
        assertEquals(130.0, p1());
    }

    // ------------------------------------------------------------------ folding

    @Test
    @DisplayName("Folding forfeits Ante AND Pair Plus")
    void foldForfeitsAnteAndPairPlus() {
        bet(true, 10, 15);
        decide(true, false);
        assertEquals(75.0, p1());
        assertEquals(Game.Outcome.FOLDED, Game.getPlayer1Outcome());
    }

    @Test
    @DisplayName("A folded player is not paid Pair Plus at showdown, even with trips")
    void foldedPlayerGetsNoPairPlus() {
        bet(true, 10, 10);
        bet(false, 10, 0);
        decide(true, false);
        decide(false, true);
        dealerPairOfTwos();
        player1(c(7, Spade), c(7, Heart), c(7, Diamond));
        p2Filler();
        Game.scoreHands();
        assertEquals(80.0, p1());
    }

    @Test
    @DisplayName("Folding twice only charges once")
    void doubleFold() {
        bet(true, 10, 0);
        decide(true, false);
        decide(true, false);
        assertEquals(90.0, p1());
    }

    @Test
    @DisplayName("Scoring the same round twice doesn't pay twice")
    void doubleScore() {
        bet(true, 10, 0);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        dealerPairOfTwos();
        player1(c(7, Spade), c(7, Heart), c(7, Diamond));
        p2Filler();
        Game.scoreHands();
        Game.scoreHands();
        assertEquals(120.0, p1());
    }

    @Test
    @DisplayName("Scoring never changes the dealer's money or anyone's cards")
    void scoringLeavesHandsIntact() {
        bet(true, 10, 0);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        dealerPairOfTwos();
        player1(c(3, Spade), c(4, Heart), c(9, Club));
        p2Filler();
        Game.scoreHands();
        assertEquals(Double.POSITIVE_INFINITY, Game.getDealer().getMoney());
        assertEquals(3, Game.getDealer().getHand().size());
        assertEquals(3, Game.getPlayer1().getHand().size());
    }
}
