package edu.uic.cs342.poker.pokerGame;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

import java.util.ArrayList;

public class Player {
    private String name;
    private final DoubleProperty money;
    private final ArrayList<Card> hand = new ArrayList<>();

    private double anteBet;
    private double pairPlusBet;
    private double playBet;
    private boolean folded;
    private boolean anteCarried;

    public Player(String name, double money) {
        this.name = name;
        this.money = new SimpleDoubleProperty(money);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getMoney() {
        return money.getValue();
    }

    public DoubleProperty moneyProperty() {
        return money;
    }

    public void changeMoney(double bet) {
        money.set(money.getValue() + bet);
    }

    public ArrayList<Card> getHand() {
        return hand;
    }

    public void addCard(Card card) {
        hand.add(card);
    }

    public void discard() {
        hand.clear();
    }

    public double getAnteBet() { return anteBet; }
    public void setAnteBet(double anteBet) { this.anteBet = anteBet; }

    public double getPairPlusBet() { return pairPlusBet; }
    public void setPairPlusBet(double pairPlusBet) { this.pairPlusBet = pairPlusBet; }

    public double getPlayBet() { return playBet; }
    public void setPlayBet(double playBet) { this.playBet = playBet; }

    public boolean isFolded() { return folded; }
    public void setFolded(boolean folded) { this.folded = folded; }

    public boolean isAnteCarried() { return anteCarried; }
    public void setAnteCarried(boolean anteCarried) { this.anteCarried = anteCarried; }

    public void clearBets() {
        if (!anteCarried) {
            anteBet = 0;
        }
        pairPlusBet = 0;
        playBet = 0;
        folded = false;
    }
}
