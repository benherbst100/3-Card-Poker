package edu.uic.cs342.poker.testutil;

import edu.uic.cs342.poker.pokerGame.Card;
import edu.uic.cs342.poker.pokerGame.Game;
import edu.uic.cs342.poker.pokerGame.Player;
import edu.uic.cs342.poker.pokerGame.Suit;

import java.util.ArrayList;
import java.util.List;

/**
 * Helpers for driving the static {@link Game} singleton from tests.
 */
public final class GameTestUtil {

    public static final double STARTING_MONEY = Game.STARTING_MONEY;
    public static final int J = 11, Q = 12, K = 13, A = 14;

    private GameTestUtil() {
    }

    public static Card c(int rank, Suit suit) {
        return new Card(suit, rank);
    }

    public static ArrayList<Card> hand(Card... cards) {
        return new ArrayList<>(List.of(cards));
    }

    /**
     * Puts the names chosen in Settings back to the defaults. They live in static fields of
     * WelcomeController, so a test that renames players would otherwise leak into later tests.
     */
    public static void resetSettingsNames() {
        try {
            for (String field : new String[]{"player1Name", "player2Name"}) {
                var f = edu.uic.cs342.poker.controller.WelcomeController.class.getDeclaredField(field);
                f.setAccessible(true);
                f.set(null, field.equals("player1Name") ? "Player 1" : "Player 2");
            }
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("could not reset WelcomeController names", e);
        }
        Game.setPlayerNames("Player 1", "Player 2");
    }

    /** Puts the static game back to a brand-new game: $100 each, empty table, player 1 to act. */
    public static void resetGame() {
        Game.newGame();
        Game.isPlayer1Turn().set(true);
    }

    public static void setMoney(Player p, double amount) {
        p.changeMoney(amount - p.getMoney());
    }

    /** Replaces a player's hand and sorts it exactly as {@link Game#dealHands()} does. */
    public static void setHand(Player p, Card... cards) {
        p.discard();
        for (Card card : cards) {
            p.addCard(card);
        }
        p.getHand().sort(null);
    }

    /** Places ante + pair plus for one player through the public API (pairPlus 0 = no bet). */
    public static void bet(boolean player1, double ante, double pairPlus) {
        boolean original = Game.isPlayer1Turn().get();
        Game.isPlayer1Turn().set(player1);
        Game.assignBet(ante);
        Game.assignPairPlus(pairPlus);
        Game.isPlayer1Turn().set(original);
    }

    /** Records a Play (true) or Fold (false) decision for one player. */
    public static void decide(boolean player1, boolean play) {
        boolean original = Game.isPlayer1Turn().get();
        Game.isPlayer1Turn().set(player1);
        if (play) {
            Game.play();
        } else {
            Game.fold();
        }
        Game.isPlayer1Turn().set(original);
    }
}
