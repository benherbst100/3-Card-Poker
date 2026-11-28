package edu.uic.cs342.poker.pokerGame;

import edu.uic.cs342.poker.testutil.JavaFxToolkitExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static edu.uic.cs342.poker.pokerGame.Suit.*;
import static edu.uic.cs342.poker.testutil.GameTestUtil.*;
import static org.junit.jupiter.api.Assertions.*;

/** Game-state transitions: turns, wager validation, dealing, round reset, game over. */
@ExtendWith(JavaFxToolkitExtension.class)
class GameStateTest {

    @BeforeEach
    void reset() {
        resetGame();
    }

    // ------------------------------------------------------------------ initial state

    @Test
    @DisplayName("New game: player 1 acts first, nothing scored, not over")
    void initialState() {
        assertTrue(Game.isPlayer1Turn().get());
        assertFalse(Game.isHandsScored().get());
        assertFalse(Game.isGameOver().get());
    }

    @Test
    @DisplayName("Both players start with $100, empty hands and no wagers")
    void playersStartingState() {
        for (Player p : List.of(Game.getPlayer1(), Game.getPlayer2())) {
            assertEquals(100.0, p.getMoney());
            assertTrue(p.getHand().isEmpty());
            assertEquals(0.0, p.getAnteBet());
            assertEquals(0.0, p.getPairPlusBet());
            assertEquals(0.0, p.getPlayBet());
        }
    }

    @Test
    @DisplayName("Players default to 'Player 1' / 'Player 2' without the UI")
    void defaultNames() {
        Game.setPlayerNames(null, null);
        assertNotNull(Game.getPlayer1().getName());
        assertNotNull(Game.getPlayer2().getName());
    }

    @Test
    @DisplayName("setPlayerNames renames the same player objects, keeping their money")
    void setPlayerNamesRenames() {
        Player p1 = Game.getPlayer1();
        setMoney(p1, 42);
        Game.setPlayerNames("Dana", "Eli");
        assertSame(p1, Game.getPlayer1());
        assertEquals("Dana", Game.getPlayer1().getName());
        assertEquals("Eli", Game.getPlayer2().getName());
        assertEquals(42.0, Game.getPlayer1().getMoney());
        Game.setPlayerNames("Player 1", "Player 2");
    }

    @Test
    @DisplayName("setPlayerNames ignores blank or missing names")
    void setPlayerNamesIgnoresBlank() {
        Game.setPlayerNames("Dana", "Eli");
        Game.setPlayerNames("  ", null);
        assertEquals("Dana", Game.getPlayer1().getName());
        assertEquals("Eli", Game.getPlayer2().getName());
        Game.setPlayerNames("Player 1", "Player 2");
    }

    @Test
    @DisplayName("switchTurns alternates and getCurrentPlayer follows it")
    void switchTurnsAlternates() {
        assertSame(Game.getPlayer1(), Game.getCurrentPlayer());
        Game.switchTurns();
        assertSame(Game.getPlayer2(), Game.getCurrentPlayer());
        Game.switchTurns();
        assertSame(Game.getPlayer1(), Game.getCurrentPlayer());
    }

    // ------------------------------------------------------------------ wager validation

    @Test
    @DisplayName("Ante only affects the player whose turn it is")
    void anteOnlyCurrentPlayer() {
        bet(true, 10, 0);
        assertEquals(10.0, Game.getPlayer1Bet());
        assertEquals(0.0, Game.getPlayer2Bet());
    }

    @Test
    @DisplayName("Placing the ante twice replaces it instead of adding (old P2 bug)")
    void anteReplacesNotAccumulates() {
        bet(false, 10, 0);
        bet(false, 15, 0);
        assertEquals(15.0, Game.getPlayer2Bet());
    }

    @Test
    @DisplayName("Fractional wagers are rounded to whole dollars")
    void wagersRounded() {
        bet(true, 12.6, 7.2);
        assertEquals(13.0, Game.getPlayer1Bet());
        assertEquals(7.0, Game.getPlayer1PairPlus());
    }

    @Test
    @DisplayName("Ante is clamped into the $5-$25 range")
    void anteClamped() {
        bet(true, 1, 0);
        assertEquals(5.0, Game.getPlayer1Bet());
        bet(true, 100, 0);
        assertEquals(25.0, Game.getPlayer1Bet());
    }

    @Test
    @DisplayName("Pair Plus is clamped to $5-$25; 0 means no bet")
    void pairPlusClamped() {
        bet(true, 10, 2);
        assertEquals(5.0, Game.getPlayer1PairPlus());
        bet(true, 10, 99);
        assertEquals(25.0, Game.getPlayer1PairPlus());
        bet(true, 10, 0);
        assertEquals(0.0, Game.getPlayer1PairPlus());
    }

    @Test
    @DisplayName("A player can't ante more than half their money (must cover the Play bet)")
    void anteLimitedByMoney() {
        setMoney(Game.getPlayer1(), 30);
        assertEquals(15.0, Game.maxAnte(Game.getPlayer1()));
        bet(true, 25, 0);
        assertEquals(15.0, Game.getPlayer1Bet());
    }

    @Test
    @DisplayName("Pair Plus limit is whatever is left after Ante + Play")
    void pairPlusLimitedByMoney() {
        setMoney(Game.getPlayer1(), 30);
        bet(true, 10, 0);
        assertEquals(10.0, Game.maxPairPlus(Game.getPlayer1()));
    }

    @Test
    @DisplayName("Max bets never exceed $25 for a rich player")
    void maxCappedAt25() {
        setMoney(Game.getPlayer1(), 1000);
        assertEquals(25.0, Game.maxAnte(Game.getPlayer1()));
        assertEquals(25.0, Game.maxPairPlus(Game.getPlayer1()));
    }

    @Test
    @DisplayName("A player with less than $10 can't afford a round")
    void canAffordRound() {
        setMoney(Game.getPlayer1(), 10);
        assertTrue(Game.canAffordRound(Game.getPlayer1()));
        setMoney(Game.getPlayer1(), 9);
        assertFalse(Game.canAffordRound(Game.getPlayer1()));
    }

    @Test
    @DisplayName("Worst case loss at max bets never takes a player below $0")
    void cannotGoNegative() {
        setMoney(Game.getPlayer1(), 37);
        bet(true, 99, 99);   // ante clamps to 18; only $1 left, so no Pair Plus fits
        assertEquals(18.0, Game.getPlayer1Bet());
        assertEquals(0.0, Game.getPlayer1PairPlus());
        double worstCase = Game.getPlayer1Bet() * 2 + Game.getPlayer1PairPlus();
        assertTrue(worstCase <= 37, "worst case loss " + worstCase + " exceeds $37");
    }

    @Test
    @DisplayName("Pair Plus is capped by what's left after Ante + Play")
    void pairPlusCappedByMoney() {
        setMoney(Game.getPlayer1(), 40);
        bet(true, 10, 25);
        assertEquals(20.0, Game.getPlayer1PairPlus());
    }

    // ------------------------------------------------------------------ dealing

    @Test
    @DisplayName("dealHands gives the dealer and both players exactly 3 cards")
    void dealHandsGivesThreeCards() {
        Game.dealHands();
        assertEquals(3, Game.getDealer().getHand().size());
        assertEquals(3, Game.getPlayer1().getHand().size());
        assertEquals(3, Game.getPlayer2().getHand().size());
    }

    @Test
    @DisplayName("The 9 dealt cards are all different")
    void dealtCardsAreDistinct() {
        Game.dealHands();
        List<Card> all = new ArrayList<>();
        all.addAll(Game.getDealer().getHand());
        all.addAll(Game.getPlayer1().getHand());
        all.addAll(Game.getPlayer2().getHand());
        Set<String> keys = new HashSet<>();
        all.forEach(c -> keys.add(c.getRank() + "-" + c.getSuit()));
        assertEquals(9, keys.size());
    }

    @Test
    @DisplayName("Dealt hands are sorted by rank")
    void dealtHandsSorted() {
        Game.dealHands();
        List<Card> h = Game.getPlayer1().getHand();
        assertTrue(h.get(0).getRank() <= h.get(1).getRank() && h.get(1).getRank() <= h.get(2).getRank());
    }

    @Test
    @DisplayName("Dealing twice in one round doesn't add more cards")
    void dealTwiceNoExtraCards() {
        Game.dealHands();
        Game.dealHands();
        assertEquals(3, Game.getPlayer1().getHand().size());
    }

    @Test
    @DisplayName("Dealing many rounds never runs the deck out")
    void manyRoundsRefillDeck() {
        assertDoesNotThrow(() -> {
            for (int round = 0; round < 30; round++) {
                Game.playAgain();
                Game.dealHands();
            }
        });
    }

    // ------------------------------------------------------------------ round reset / game over

    @Test
    @DisplayName("playAgain clears hands, wagers and results but keeps balances")
    void playAgainClearsRound() {
        bet(true, 10, 5);
        decide(true, false);   // -15
        Game.dealHands();
        Game.playAgain();
        assertEquals(85.0, Game.getPlayer1().getMoney());
        assertEquals(0.0, Game.getPlayer1Bet());
        assertEquals(0.0, Game.getPlayer1PairPlus());
        assertFalse(Game.getPlayer1().isFolded());
        assertFalse(Game.getPlayer1Lost().get());
        assertNull(Game.getPlayer1Outcome());
        assertTrue(Game.getPlayer1().getHand().isEmpty());
        assertFalse(Game.isHandsScored().get());
        assertTrue(Game.isPlayer1Turn().get());
    }

    @Test
    @DisplayName("Game ends when a player can no longer cover the minimum bet")
    void gameOverWhenBroke() {
        setMoney(Game.getPlayer1(), 10);
        bet(true, 5, 0);
        bet(false, 5, 0);
        decide(true, true);
        decide(false, true);
        setHand(Game.getDealer(), c(7, Spade), c(7, Heart), c(7, Diamond));
        setHand(Game.getPlayer1(), c(2, Spade), c(4, Heart), c(9, Club));
        setHand(Game.getPlayer2(), c(8, Spade), c(8, Heart), c(8, Diamond));
        Game.scoreHands();
        assertEquals(0.0, Game.getPlayer1().getMoney());
        assertTrue(Game.isGameOver().get());
    }

    @Test
    @DisplayName("Game keeps going while both players can still afford a round")
    void notOverWhileSolvent() {
        bet(true, 10, 0);
        bet(false, 10, 0);
        decide(true, true);
        decide(false, true);
        setHand(Game.getDealer(), c(7, Spade), c(7, Heart), c(7, Diamond));
        setHand(Game.getPlayer1(), c(2, Spade), c(4, Heart), c(9, Club));
        setHand(Game.getPlayer2(), c(3, Spade), c(5, Heart), c(J, Club));
        Game.scoreHands();
        assertFalse(Game.isGameOver().get());
    }

    @Test
    @DisplayName("newGame restores $100 each, clears carried antes and the game-over flag")
    void newGameResets() {
        setMoney(Game.getPlayer1(), 3);
        Game.getPlayer2().setAnteBet(10);
        Game.getPlayer2().setAnteCarried(true);
        Game.endGame();
        Game.newGame();
        assertEquals(100.0, Game.getPlayer1().getMoney());
        assertFalse(Game.hasCarriedAnte(Game.getPlayer2()));
        assertEquals(0.0, Game.getPlayer2Bet());
        assertFalse(Game.isGameOver().get());
    }
}
