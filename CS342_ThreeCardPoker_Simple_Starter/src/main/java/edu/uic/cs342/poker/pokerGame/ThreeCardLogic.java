package edu.uic.cs342.poker.pokerGame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ThreeCardLogic {

    public static final int HIGH_CARD = 0;
    public static final int STRAIGHT_FLUSH = 1;
    public static final int THREE_OF_A_KIND = 2;
    public static final int STRAIGHT = 3;
    public static final int FLUSH = 4;
    public static final int PAIR = 5;

    public static final int TIE = 0;
    public static final int DEALER_WINS = 1;
    public static final int PLAYER_WINS = 2;

    public static final int DEALER_QUALIFYING_RANK = 12;

    private ThreeCardLogic() {
    }

    // ------------------------------------------------------------------ classification

    public static int evalHand(ArrayList<Card> hand) {
        return switch (handType(hand)) {
            case HighCard -> HIGH_CARD;
            case StraightFlush -> STRAIGHT_FLUSH;
            case ThreeOfAKind -> THREE_OF_A_KIND;
            case Straight -> STRAIGHT;
            case Flush -> FLUSH;
            case Pair -> PAIR;
        };
    }

    /** Classifies a 3-card hand. Card order doesn't matter. */
    public static HandType handType(List<Card> hand) {
        int[] r = ranksAscending(hand);
        boolean flush = hand.get(0).getSuit() == hand.get(1).getSuit()
                && hand.get(1).getSuit() == hand.get(2).getSuit();
        boolean straight = isStraight(r);

        if (straight && flush) return HandType.StraightFlush;
        if (r[0] == r[1] && r[1] == r[2]) return HandType.ThreeOfAKind;
        if (straight) return HandType.Straight;
        if (flush) return HandType.Flush;
        if (r[0] == r[1] || r[1] == r[2]) return HandType.Pair;
        return HandType.HighCard;
    }

    /** Dealer qualifies with any pair or better, or a Queen-high (or higher) hand. */
    public static boolean dealerQualifies(List<Card> dealer) {
        if (handType(dealer) != HandType.HighCard) {
            return true;
        }
        return ranksAscending(dealer)[2] >= DEALER_QUALIFYING_RANK;
    }

    // ------------------------------------------------------------------ pair plus

    /** Pays 40:1, 30:1, 6:1, 3:1, 1:1 -- returns the multiplier (0 = the bet loses). */
    public static int pairPlusMultiplier(HandType type) {
        return switch (type) {
            case StraightFlush -> 40;
            case ThreeOfAKind -> 30;
            case Straight -> 6;
            case Flush -> 3;
            case Pair -> 1;
            case HighCard -> 0;
        };
    }

    /** Amount won on a Pair Plus bet (not counting the returned stake); 0 if it loses. */
    public static int evalPPWinnings(ArrayList<Card> hand, int bet) {
        if (bet <= 0) {
            return 0;
        }
        return bet * pairPlusMultiplier(handType(hand));
    }

    // ------------------------------------------------------------------ comparison

    /** @return {@link #TIE}, {@link #DEALER_WINS} or {@link #PLAYER_WINS}. */
    public static int compareHands(ArrayList<Card> dealer, ArrayList<Card> player) {
        int cmp = compare(player, dealer);
        if (cmp > 0) return PLAYER_WINS;
        if (cmp < 0) return DEALER_WINS;
        return TIE;
    }

    /** Signed comparison: positive if {@code a} beats {@code b}, 0 on an exact tie. */
    static int compare(List<Card> a, List<Card> b) {
        HandType ta = handType(a);
        HandType tb = handType(b);
        if (ta != tb) {
            return ta.compareTo(tb);
        }
        return Arrays.compare(tieBreakRanks(a, ta), tieBreakRanks(b, tb));
    }

    /**
     * The ranks to compare, most significant first, for two hands of the same type.
     * Straights compare by their top card, with A-2-3 the lowest straight (top card 3).
     * Pairs compare the pair first, then the kicker. Everything else compares
     * highest card, then second, then third.
     */
    private static int[] tieBreakRanks(List<Card> hand, HandType type) {
        int[] r = ranksAscending(hand);
        return switch (type) {
            case Straight, StraightFlush -> new int[]{isWheel(r) ? 3 : r[2]};
            case ThreeOfAKind -> new int[]{r[0]};
            case Pair -> (r[0] == r[1]) ? new int[]{r[0], r[2]} : new int[]{r[2], r[0]};
            case Flush, HighCard -> new int[]{r[2], r[1], r[0]};
        };
    }

    // ------------------------------------------------------------------ helpers

    private static int[] ranksAscending(List<Card> hand) {
        if (hand == null || hand.size() != 3) {
            throw new IllegalArgumentException("A Three Card Poker hand must have exactly 3 cards");
        }
        int[] r = {hand.get(0).getRank(), hand.get(1).getRank(), hand.get(2).getRank()};
        Arrays.sort(r);
        return r;
    }

    /** A-2-3: Ace plays low. Ranks are sorted ascending, so it shows up as 2, 3, 14. */
    private static boolean isWheel(int[] r) {
        return r[0] == 2 && r[1] == 3 && r[2] == 14;
    }

    private static boolean isStraight(int[] r) {
        return (r[0] + 1 == r[1] && r[1] + 1 == r[2]) || isWheel(r);
    }
}
