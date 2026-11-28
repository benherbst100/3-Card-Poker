package edu.uic.cs342.poker.pokerGame;

import javafx.collections.ObservableList;
import java.util.Collections;
import javafx.collections.FXCollections;

public class Deck {
    private final ObservableList<Card> cards = FXCollections.observableArrayList();

    public Deck() {
        for (int i = 2; i <= 14; i++) {
            cards.add(new Card(Suit.Spade, i));
            cards.add(new Card(Suit.Heart, i));
            cards.add(new Card(Suit.Club, i));
            cards.add(new Card(Suit.Diamond, i));
        }

        shuffle();
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public Card deal() {
        return cards.removeLast();
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }
}


