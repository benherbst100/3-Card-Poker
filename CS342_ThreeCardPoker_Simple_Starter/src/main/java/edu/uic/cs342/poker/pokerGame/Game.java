package edu.uic.cs342.poker.pokerGame;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

public final class Game {

    public static final double STARTING_MONEY = 100.0;
    public static final double MIN_BET = 5;
    public static final double MAX_BET = 25;

    /** How a player's round ended. */
    public enum Outcome {
        WON, LOST, PUSH, FOLDED, DEALER_NOT_QUALIFIED
    }

    private static Deck deck = new Deck();

    private static final Player dealer = new Player("Dealer", Double.POSITIVE_INFINITY);
    private static HandType dealerHand;
    private static boolean dealerQualified;

    private static final Player player1 = new Player("Player 1", STARTING_MONEY);
    private static HandType player1Hand;
    private static Outcome player1Outcome;
    private static double player1Net;
    private static final BooleanProperty player1Lost = new SimpleBooleanProperty(false);

    private static final Player player2 = new Player("Player 2", STARTING_MONEY);
    private static HandType player2Hand;
    private static Outcome player2Outcome;
    private static double player2Net;
    private static final BooleanProperty player2Lost = new SimpleBooleanProperty(false);

    private static final BooleanProperty player1Turn = new SimpleBooleanProperty(true);
    private static final BooleanProperty handsScored = new SimpleBooleanProperty(false);
    private static final BooleanProperty gameOver = new SimpleBooleanProperty(false);

    private Game() {
    }

    // ------------------------------------------------------------------ getters

    public static Player getDealer() { return dealer; }
    public static HandType getDealerHand() { return dealerHand; }
    public static boolean isDealerQualified() { return dealerQualified; }

    public static Player getPlayer1() { return player1; }
    public static HandType getPlayer1Hand() { return player1Hand; }
    public static BooleanProperty getPlayer1Lost() { return player1Lost; }
    public static Outcome getPlayer1Outcome() { return player1Outcome; }
    public static double getPlayer1Net() { return player1Net; }

    public static Player getPlayer2() { return player2; }
    public static HandType getPlayer2Hand() { return player2Hand; }
    public static BooleanProperty getPlayer2Lost() { return player2Lost; }
    public static Outcome getPlayer2Outcome() { return player2Outcome; }
    public static double getPlayer2Net() { return player2Net; }

    public static BooleanProperty isPlayer1Turn() { return player1Turn; }
    public static BooleanProperty isGameOver() { return gameOver; }
    public static BooleanProperty isHandsScored() { return handsScored; }

    public static void setPlayerNames(String name1, String name2) {
        if (name1 != null && !name1.isBlank()) {
            player1.setName(name1);
        }
        if (name2 != null && !name2.isBlank()) {
            player2.setName(name2);
        }
    }

    public static Player getCurrentPlayer() {
        return player1Turn.get() ? player1 : player2;
    }

    public static void switchTurns() {
        player1Turn.set(!player1Turn.getValue());
    }

    /** Ante wager for the current player. Ignored if their ante was carried over from last round. */
    public static void assignBet(double bet) {
        Player p = getCurrentPlayer();
        if (p.isAnteCarried()) {
            return;
        }
        p.setAnteBet(clamp(Math.round(bet), MIN_BET, maxAnte(p)));
    }

    /**
     * Optional Pair Plus wager for the current player; 0 means no Pair Plus bet.
     * If the player can't cover even the minimum on top of Ante + Play, no bet is placed.
     */
    public static void assignPairPlus(double bet) {
        Player p = getCurrentPlayer();
        double max = maxPairPlus(p);
        if (bet <= 0 || max < MIN_BET) {
            p.setPairPlusBet(0);
        } else {
            p.setPairPlusBet(clamp(Math.round(bet), MIN_BET, max));
        }
    }

    /** Current player stays in: the Play wager always equals their Ante. */
    public static void play() {
        Player p = getCurrentPlayer();
        p.setPlayBet(p.getAnteBet());
    }

    public static double getPlayer1Bet() { return player1.getAnteBet(); }
    public static double getPlayer2Bet() { return player2.getAnteBet(); }
    public static double getPlayer1PairPlus() { return player1.getPairPlusBet(); }
    public static double getPlayer2PairPlus() { return player2.getPairPlusBet(); }
    public static double getPlayer1PlayBet() { return player1.getPlayBet(); }
    public static double getPlayer2PlayBet() { return player2.getPlayBet(); }

    public static boolean hasCarriedAnte(Player p) {
        return p.isAnteCarried();
    }

    /**
     * Largest Ante a player can place: they must be able to cover the Ante and the
     * matching Play wager, so nobody can be driven below $0.
     */
    public static double maxAnte(Player p) {
        return Math.min(MAX_BET, Math.floor(p.getMoney() / 2));
    }

    /** Largest Pair Plus a player can add on top of their Ante + Play. May be below MIN_BET. */
    public static double maxPairPlus(Player p) {
        return Math.min(MAX_BET, Math.floor(p.getMoney() - 2 * p.getAnteBet()));
    }

    /** Whether a player has enough money to cover a minimum round (or their carried ante). */
    public static boolean canAffordRound(Player p) {
        double ante = p.isAnteCarried() ? p.getAnteBet() : MIN_BET;
        return p.getMoney() >= 2 * ante;
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    // ------------------------------------------------------------------ round flow

    public static void dealHands() {

        if (deck.size() < 9) {
            deck = new Deck();
        }

        if (dealer.getHand().size() >= 3
                || player1.getHand().size() >= 3
                || player2.getHand().size() >= 3) {
            return;
        }

        for (int i = 0; i < 3; i++) {
            dealer.addCard(deck.deal());
            player1.addCard(deck.deal());
            player2.addCard(deck.deal());
        }

        dealer.getHand().sort(null);
        player1.getHand().sort(null);
        player2.getHand().sort(null);
    }

    public static void fold() {
        Player p = getCurrentPlayer();
        if (p.isFolded()) {
            return;
        }

        double lost = p.getAnteBet() + p.getPairPlusBet();
        p.setFolded(true);
        p.setPlayBet(0);
        p.setAnteCarried(false);
        p.changeMoney(-lost);

        if (p == player1) {
            player1Lost.set(true);
            player1Outcome = Outcome.FOLDED;
            player1Net = -lost;
        } else {
            player2Lost.set(true);
            player2Outcome = Outcome.FOLDED;
            player2Net = -lost;
        }
    }

    public static void scoreHands() {
        if (handsScored.get()) {
            return;   // never pay out the same round twice
        }

        dealerHand = ThreeCardLogic.handType(dealer.getHand());
        dealerQualified = ThreeCardLogic.dealerQualifies(dealer.getHand());
        player1Hand = ThreeCardLogic.handType(player1.getHand());
        player2Hand = ThreeCardLogic.handType(player2.getHand());

        if (!player1.isFolded()) {
            Settlement s = settle(player1);
            player1Net = s.net();
            player1Outcome = s.outcome();
            player1Lost.set(s.outcome() == Outcome.LOST);
        }
        if (!player2.isFolded()) {
            Settlement s = settle(player2);
            player2Net = s.net();
            player2Outcome = s.outcome();
            player2Lost.set(s.outcome() == Outcome.LOST);
        }

        handsScored.set(true);

        if (!canAffordRound(player1) || !canAffordRound(player2)) {
            endGame();
        }
    }

    private record Settlement(double net, Outcome outcome) {
    }

    /** Pays out one player who stayed in and reports their net change and outcome. */
    private static Settlement settle(Player p) {
        double net = 0;
        Outcome outcome;

        // Pair Plus is independent of the dealer.
        if (p.getPairPlusBet() > 0) {
            int won = ThreeCardLogic.evalPPWinnings(p.getHand(), (int) p.getPairPlusBet());
            net += (won > 0) ? won : -p.getPairPlusBet();
        }

        double ante = p.getAnteBet();
        double play = p.getPlayBet();

        if (!dealerQualified) {
            // Play wager is returned; Ante stays on the table for the next round.
            p.setAnteCarried(true);
            outcome = Outcome.DEALER_NOT_QUALIFIED;
        } else {
            p.setAnteCarried(false);
            int result = ThreeCardLogic.compareHands(dealer.getHand(), p.getHand());
            if (result == ThreeCardLogic.PLAYER_WINS) {
                net += ante + play;
                outcome = Outcome.WON;
            } else if (result == ThreeCardLogic.DEALER_WINS) {
                net -= ante + play;
                outcome = Outcome.LOST;
            } else {
                outcome = Outcome.PUSH;
            }
        }

        p.changeMoney(net);
        return new Settlement(net, outcome);
    }

    /** Clears the table for another round. Balances (and any carried ante) are kept. */
    public static void playAgain() {
        player1Turn.set(true);
        handsScored.set(false);

        dealer.discard();
        dealerHand = null;
        dealerQualified = false;

        player1.clearBets();
        player1.discard();
        player1Hand = null;
        player1Outcome = null;
        player1Net = 0;
        player1Lost.set(false);

        player2.clearBets();
        player2.discard();
        player2Hand = null;
        player2Outcome = null;
        player2Net = 0;
        player2Lost.set(false);
    }

    /** Starts over from scratch: fresh table, $100 each, no carried antes. */
    public static void newGame() {
        player1.setAnteCarried(false);
        player2.setAnteCarried(false);
        playAgain();
        player1.changeMoney(STARTING_MONEY - player1.getMoney());
        player2.changeMoney(STARTING_MONEY - player2.getMoney());
        gameOver.set(false);
    }

    public static void endGame() {
        gameOver.setValue(true);
    }

}
