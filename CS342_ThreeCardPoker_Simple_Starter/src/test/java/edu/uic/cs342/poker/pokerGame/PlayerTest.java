package edu.uic.cs342.poker.pokerGame;

import edu.uic.cs342.poker.testutil.JavaFxToolkitExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(JavaFxToolkitExtension.class)
class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player("Alice", 100.0);
    }

    @Test
    @DisplayName("Constructor stores name and starting money")
    void constructor() {
        assertEquals("Alice", player.getName());
        assertEquals(100.0, player.getMoney());
        assertEquals(100.0, player.moneyProperty().get());
    }

    @Test
    @DisplayName("New player has an empty hand")
    void startsWithEmptyHand() {
        assertTrue(player.getHand().isEmpty());
    }

    @Test
    @DisplayName("changeMoney adds winnings")
    void changeMoneyPositive() {
        player.changeMoney(25.0);
        assertEquals(125.0, player.getMoney());
    }

    @Test
    @DisplayName("changeMoney subtracts losses")
    void changeMoneyNegative() {
        player.changeMoney(-40.0);
        assertEquals(60.0, player.getMoney());
    }

    @Test
    @DisplayName("changeMoney(0) leaves money unchanged")
    void changeMoneyZero() {
        player.changeMoney(0);
        assertEquals(100.0, player.getMoney());
    }

    @Test
    @DisplayName("moneyProperty notifies listeners when money changes")
    void moneyPropertyNotifies() {
        AtomicReference<Number> seen = new AtomicReference<>();
        player.moneyProperty().addListener((obs, oldV, newV) -> seen.set(newV));
        player.changeMoney(10);
        assertEquals(110.0, seen.get().doubleValue());
    }

    @Test
    @DisplayName("addCard adds cards to the hand in order")
    void addCard() {
        Card a = new Card(Suit.Heart, 2);
        Card b = new Card(Suit.Club, 9);
        player.addCard(a);
        player.addCard(b);
        assertEquals(2, player.getHand().size());
        assertSame(a, player.getHand().get(0));
        assertSame(b, player.getHand().get(1));
    }

    @Test
    @DisplayName("discard empties the hand")
    void discard() {
        player.addCard(new Card(Suit.Heart, 2));
        player.addCard(new Card(Suit.Heart, 3));
        player.discard();
        assertTrue(player.getHand().isEmpty());
    }

    @Test
    @DisplayName("New player has no wagers placed")
    void startsWithNoWagers() {
        assertEquals(0.0, player.getAnteBet());
        assertEquals(0.0, player.getPairPlusBet());
        assertEquals(0.0, player.getPlayBet());
        assertFalse(player.isFolded());
        assertFalse(player.isAnteCarried());
    }

    @Test
    @DisplayName("clearBets zeroes every wager and the fold flag")
    void clearBets() {
        player.setAnteBet(10);
        player.setPairPlusBet(5);
        player.setPlayBet(10);
        player.setFolded(true);
        player.clearBets();
        assertEquals(0.0, player.getAnteBet());
        assertEquals(0.0, player.getPairPlusBet());
        assertEquals(0.0, player.getPlayBet());
        assertFalse(player.isFolded());
    }

    @Test
    @DisplayName("clearBets keeps a carried-over ante")
    void clearBetsKeepsCarriedAnte() {
        player.setAnteBet(15);
        player.setPlayBet(15);
        player.setAnteCarried(true);
        player.clearBets();
        assertEquals(15.0, player.getAnteBet());
        assertEquals(0.0, player.getPlayBet());
    }

    @Test
    @DisplayName("Placing wagers doesn't move money by itself")
    void wagersDontMoveMoney() {
        player.setAnteBet(25);
        player.setPairPlusBet(25);
        assertEquals(100.0, player.getMoney());
    }

    @Test
    @DisplayName("discard on an empty hand is a no-op")
    void discardEmpty() {
        assertDoesNotThrow(player::discard);
        assertTrue(player.getHand().isEmpty());
    }
}
