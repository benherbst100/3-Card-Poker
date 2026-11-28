package edu.uic.cs342.poker.pokerGame;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;

public class Card implements Comparable<Card>{

    private final Suit suit;
    private final int rank;
    private ImageView image = null;

    public Card(Suit suit, int rank) {
        this.suit = suit;
        this.rank = rank;

        String rankName;

        if (rank == 11) {
            rankName = "J";
        } else if (rank == 12) {
            rankName = "Q";
        } else if (rank == 13) {
            rankName = "K";
        } else if (rank == 14) {
            rankName = "A";
        } else {
            rankName = String.valueOf(rank);
        }

        // Example url
        // "/src/main/resources/edu.uic.cs342.poker/images/playing_cards/2_of_clubs.png"
        String path = "/edu/uic/cs342/poker/images/playing_cards/" + rankName + "_of_" + suit.toString().toLowerCase() + "s.png";

        URL url = Card.class.getResource(path);
        if (url == null) {
            System.err.println("Missing card image: " + path);
        } else {
            image = new ImageView(new Image(url.toExternalForm()));
        }
    }

    public Suit getSuit() {
        return suit;
    }

    public int getRank() {
        return rank;
    }

    public ImageView getImage() { return image; }

    @Override
    public int compareTo(Card o) {
        return this.rank - o.rank;
    }
}
