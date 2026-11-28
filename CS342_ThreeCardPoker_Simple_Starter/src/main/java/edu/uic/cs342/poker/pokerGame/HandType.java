package edu.uic.cs342.poker.pokerGame;

/** Declared weakest to strongest, so ordinal order is hand strength. */
public enum HandType{
    HighCard("High Card"),
    Pair("Pair"),
    Flush("Flush"),
    Straight("Straight"),
    ThreeOfAKind("Three of a Kind"),
    StraightFlush("Straight Flush");

    private final String displayName;

    HandType(String displayName) {
        this.displayName = displayName;
    }

    /** Readable name for labels, e.g. "Three of a Kind" instead of "ThreeOfAKind". */
    @Override
    public String toString() {
        return displayName;
    }
}
