package edu.uic.cs342.poker.controller;

import edu.uic.cs342.poker.SceneNavigator;
import edu.uic.cs342.poker.pokerGame.Card;
import edu.uic.cs342.poker.pokerGame.Game;
import edu.uic.cs342.poker.pokerGame.HandType;
import edu.uic.cs342.poker.pokerGame.Player;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.net.URL;

public class GameController {
    @FXML public Label playerTurn;
    @FXML public HBox bet;
    @FXML public HBox playOrFold;
    @FXML public HBox playOrQuit;

    @FXML public Button foldHand;
    @FXML public Button playAgain;

    @FXML public ImageView deck;
    @FXML public VBox gameBoard;

    private static final BooleanProperty handDealt = new SimpleBooleanProperty(false);

    private static final Duration HALF_FLIP = Duration.millis(150);
    @FXML public Slider betSlider;
    @FXML public Button ante;
    @FXML public Button pairPlus;
    @FXML public Button noBet;

    //Dealer info
    @FXML ImageView dealerCardOne;
    @FXML ImageView dealerCardTwo;
    @FXML ImageView dealerCardThree;
    @FXML Label dealerResult;

    //Player One Info
    @FXML Label player1Name;
    @FXML Label player1Money;
    @FXML ImageView player1CardOne;
    @FXML ImageView player1CardTwo;
    @FXML ImageView player1CardThree;
    @FXML Label player1Result;

    //Player Two Info
    @FXML Label player2Name;
    @FXML Label player2Money;
    @FXML ImageView player2CardOne;
    @FXML ImageView player2CardTwo;
    @FXML ImageView player2CardThree;
    @FXML Label player2Result;

    @FXML
    public void initialize() {

        //Initialize Default Values
        {
            bet.managedProperty().bind(bet.visibleProperty());
            playOrFold.managedProperty().bind(playOrFold.visibleProperty());
            playOrQuit.managedProperty().bind(playOrQuit.visibleProperty());

            Game.setPlayerNames(WelcomeController.getPlayer1(), WelcomeController.getPlayer2());

            handDealt.set(false);
            beginBettingTurn();

            String path = "/edu/uic/cs342/poker/images/backgrounds/CardTable.png";
            URL url = Card.class.getResource(path);

            if (url == null) {
                System.err.println("Missing card image: " + path);

            } else {
                gameBoard.setBackground(new Background(new BackgroundImage(new Image(url.toExternalForm()), BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, BackgroundSize.DEFAULT)));
            }

            player1Result.visibleProperty().bind(Game.isHandsScored());
            player1Result.textProperty().bind(Bindings.createStringBinding(() ->
                    resultText(Game.getPlayer1(), Game.getPlayer1Hand(), Game.getPlayer1Outcome(), Game.getPlayer1Net()),
                    Game.isHandsScored(), Game.getPlayer1Lost()));

            player2Result.visibleProperty().bind(Game.isHandsScored());
            player2Result.textProperty().bind(Bindings.createStringBinding(() ->
                    resultText(Game.getPlayer2(), Game.getPlayer2Hand(), Game.getPlayer2Outcome(), Game.getPlayer2Net()),
                    Game.isHandsScored(), Game.getPlayer2Lost()));

            dealerResult.visibleProperty().bind(Game.isHandsScored());
            dealerResult.textProperty().bind(Bindings.createStringBinding(
                    GameController::dealerText, Game.isHandsScored()));

            deck.setImage(WelcomeController.getCardBack().getImage());

            playerTurn.textProperty().bind(Bindings.createStringBinding(() -> {
                if (Game.isGameOver().get()) {
                    return "Game over: " + brokePlayerNames() + " can't cover the minimum bet.";
                }
                Player p = Game.isPlayer1Turn().getValue() ? Game.getPlayer1() : Game.getPlayer2();
                String text = p.getName() + "'s turn.";
                if (Game.hasCarriedAnte(p) && !Game.isHandsScored().get()) {
                    text += " Ante of $" + (int) p.getAnteBet() + " carried over.";
                }
                return text;
            }, Game.isPlayer1Turn(), Game.isGameOver(), Game.isHandsScored()
            ));
            playAgain.disableProperty().bind(Game.isGameOver());
        }

        //Dealer Card Info
        {
            // Card images are NOT bound anymore: a bound imageProperty can't be changed with
            // setImage(), and a binding swaps the picture instantly. The flip animations below
            // decide when each card shows its face or its back.
            dealerCardOne.visibleProperty().bind(handDealt);
            dealerCardTwo.visibleProperty().bind(handDealt);
            dealerCardThree.visibleProperty().bind(handDealt);
        }

        //Player One Info
        {
            player1Name.textProperty().bind(Bindings.createStringBinding(() ->
                    Game.getPlayer1().getName()));
            player1Money.textProperty().bind(Bindings.createStringBinding(() ->
                    String.valueOf(Game.getPlayer1().getMoney()),
                    Game.getPlayer1().moneyProperty()));

            player1CardOne.visibleProperty().bind(handDealt);
            player1CardTwo.visibleProperty().bind(handDealt);
            player1CardThree.visibleProperty().bind(handDealt);
        }

        //Player Two Info
        {
            player2Name.setText(Game.getPlayer2().getName());
            player2Money.textProperty().bind(Bindings.createStringBinding(() ->
                    String.valueOf(Game.getPlayer2().getMoney()),
                    Game.getPlayer2().moneyProperty()));

            player2CardOne.visibleProperty().bind(handDealt);
            player2CardTwo.visibleProperty().bind(handDealt);
            player2CardThree.visibleProperty().bind(handDealt);
        }
    }

    public void handlePairPlus(ActionEvent actionEvent) {

        if (actionEvent.getSource() == pairPlus) {
            Game.assignPairPlus(betSlider.getValue());
        }

        if (!Game.isPlayer1Turn().getValue()) {
            pairPlus.setDisable(true);
            noBet.setDisable(true);
            startRound();
            Game.switchTurns();
        } else {
            Game.switchTurns();
            beginBettingTurn();
        }
    }

    public void handleBetButton(ActionEvent actionEvent) {

        Game.assignBet(betSlider.getValue());
        enablePairPlusStep();
    }

    private void beginBettingTurn() {
        Player p = Game.getCurrentPlayer();
        if (Game.hasCarriedAnte(p)) {
            enablePairPlusStep();
        } else {
            ante.setDisable(false);
            pairPlus.setDisable(true);
            noBet.setDisable(true);
            setSliderMax(Game.maxAnte(p));
        }
    }

    private void enablePairPlusStep() {
        double max = Game.maxPairPlus(Game.getCurrentPlayer());
        ante.setDisable(true);
        noBet.setDisable(false);
        pairPlus.setDisable(max < Game.MIN_BET);
        setSliderMax(max);
    }

    private void setSliderMax(double max) {
        // Slider breaks if max < min, so never go below the minimum bet.
        betSlider.setMax(Math.max(Game.MIN_BET, max));
        if (betSlider.getValue() > betSlider.getMax()) {
            betSlider.setValue(betSlider.getMax());
        }
    }

    private static String resultText(Player p, HandType hand,
                                     Game.Outcome outcome, double net) {
        if (outcome == null || hand == null) {
            return "";
        }
        String money = (net >= 0 ? " (+$" : " (-$") + (int) Math.abs(net) + ")";
        String what = switch (outcome) {
            case WON -> " scored a " + hand + " and beat the dealer!";
            case LOST -> " scored a " + hand + ", but didn't beat the dealer...";
            case PUSH -> " tied the dealer with a " + hand + ".";
            case FOLDED -> " folded.";
            // The "dealer didn't qualify" explanation lives under the dealer's cards.
            case DEALER_NOT_QUALIFIED -> " scored a " + hand + ".";
        };
        return p.getName() + what + money;
    }

    private static String dealerText() {
        HandType hand = Game.getDealerHand();
        if (hand == null) {
            return "";
        }
        if (!Game.isDealerQualified()) {
            return "Dealer has " + highCardName() + " and didn't qualify: Play bets returned, Antes carry over.";
        }
        if (hand == HandType.HighCard) {
            return "Dealer qualifies with " + highCardName() + ".";
        }
        return "Dealer qualifies with a " + hand + ".";
    }

    private static String highCardName() {
        int top = 0;
        for (Card c : Game.getDealer().getHand()) {
            top = Math.max(top, c.getRank());
        }
        String rank = switch (top) {
            case 11 -> "Jack";
            case 12 -> "Queen";
            case 13 -> "King";
            case 14 -> "Ace";
            default -> String.valueOf(top);
        };
        return rank + "-high";
    }

    private static String brokePlayerNames() {
        boolean p1 = !Game.canAffordRound(Game.getPlayer1());
        boolean p2 = !Game.canAffordRound(Game.getPlayer2());
        if (p1 && p2) return Game.getPlayer1().getName() + " and " + Game.getPlayer2().getName();
        return p1 ? Game.getPlayer1().getName() : Game.getPlayer2().getName();
    }

    private void startRound() {
        switchPlayState();
        Game.dealHands();

        // Every card starts as a card back.
        for (ImageView card : allCards()) {
            card.setImage(cardBack());
        }

        handDealt.set(true);
        playOrFold.setDisable(true);   // no Play/Fold clicks until player 1 can see their cards

        animateDeal(() -> {
            Animation reveal = flipHand(Game.getPlayer1(), true, player1Cards());
            reveal.setOnFinished(e -> playOrFold.setDisable(false));
            reveal.play();
        });
    }

    private ImageView[] player1Cards() { return new ImageView[]{player1CardOne, player1CardTwo, player1CardThree}; }
    private ImageView[] player2Cards() { return new ImageView[]{player2CardOne, player2CardTwo, player2CardThree}; }
    @FXML
    private ImageView[] dealerCards()  { return new ImageView[]{dealerCardOne, dealerCardTwo, dealerCardThree}; }

    private ImageView[] allCards() {
        return new ImageView[]{
                player1CardOne, player1CardTwo, player1CardThree,
                player2CardOne, player2CardTwo, player2CardThree,
                dealerCardOne,  dealerCardTwo,  dealerCardThree
        };
    }

    private Image cardBack() {
        return WelcomeController.getCardBack().getImage();
    }

    private Animation flipHand(Player owner, boolean faceUp, ImageView... cards) {
        ParallelTransition flips = new ParallelTransition();

        for (int i = 0; i < cards.length; i++) {
            Image target = faceUp ? owner.getHand().get(i).getImage().getImage() : cardBack();
            if (cards[i].getImage() != target) {
                flips.getChildren().add(flipCard(cards[i], target));
            }
        }
        return flips;
    }

    private Animation flipCard(ImageView card, Image newSide) {
        ScaleTransition shrink = new ScaleTransition(HALF_FLIP, card);
        shrink.setFromX(1);
        shrink.setToX(0);
        shrink.setOnFinished(e -> card.setImage(newSide));

        ScaleTransition grow = new ScaleTransition(HALF_FLIP, card);
        grow.setFromX(0);
        grow.setToX(1);

        return new SequentialTransition(shrink, grow);
    }

    private void animateDeal(Runnable afterDeal) {
        ImageView[] dealOrder = {
                player1CardOne,   player2CardOne,   dealerCardOne,
                player1CardTwo,   player2CardTwo,   dealerCardTwo,
                player1CardThree, player2CardThree, dealerCardThree
        };

        // SequentialTransition plays its children one after another,
        // instead of all at once like calling play() on each transition.
        SequentialTransition deal = new SequentialTransition();

        for (ImageView card : dealOrder) {
            Point2D fromDeck = offsetFromDeck(card);

            // Hide the card and park it on top of the deck until its turn comes.
            card.setOpacity(0);
            card.setTranslateX(fromDeck.getX());
            card.setTranslateY(fromDeck.getY());

            // Draw the card's containers above the rest of the board while it flies,
            // otherwise it can slide *under* rows that come later in the VBox.
            raiseAncestors(card, -1);

            TranslateTransition slide = new TranslateTransition(Duration.millis(300), card);
            slide.setFromX(fromDeck.getX());
            slide.setFromY(fromDeck.getY());
            slide.setToX(0);   // translate (0,0) == the card's normal laid-out position
            slide.setToY(0);

            FadeTransition show = new FadeTransition(Duration.millis(60), card);
            show.setFromValue(0);
            show.setToValue(1);

            deal.getChildren().add(new ParallelTransition(slide, show));
        }

        deal.setOnFinished(e -> {
            for (ImageView card : dealOrder) {
                raiseAncestors(card, 0);
            }
            afterDeal.run();   // e.g. flip player 1's cards once the last card lands
        });
        deal.play();
    }

    private Point2D offsetFromDeck(ImageView card) {
        Point2D deckInScene = deck.localToScene(0, 0);
        Point2D deckInCardParent = card.getParent().sceneToLocal(deckInScene);
        return new Point2D(
                deckInCardParent.getX() - card.getLayoutX(),
                deckInCardParent.getY() - card.getLayoutY());
    }

    private void raiseAncestors(Node card, double viewOrder) {
        Node n = card;
        while (n != null && n != gameBoard) {
            n.setViewOrder(viewOrder);
            n = n.getParent();
        }
    }

    public void handlePlayerAction(ActionEvent actionEvent) {

        if (actionEvent.getSource() == foldHand) {
            Game.fold();
        } else {
            // Play wager always equals the Ante (the slider is hidden at this point anyway).
            Game.play();
        }

        Animation flips;
        if (Game.isPlayer1Turn().getValue()) {
            // Player 1 is done: hide their hand, then show player 2's.
            flips = new SequentialTransition(
                    flipHand(Game.getPlayer1(), false, player1Cards()),
                    flipHand(Game.getPlayer2(), true, player2Cards()));
        } else {
            // Player 2 is done: everyone's cards go face up together.
            Game.scoreHands();
            switchPlayState();
            flips = new ParallelTransition(
                    flipHand(Game.getPlayer1(), true, player1Cards()),
                    flipHand(Game.getPlayer2(), true, player2Cards()),
                    flipHand(Game.getDealer(), true, dealerCards()));
        }

        // Block double-clicks while the cards are turning over.
        playOrFold.setDisable(true);
        flips.setOnFinished(e -> playOrFold.setDisable(false));
        flips.play();

        Game.switchTurns();
    }

    private void switchPlayState() {

        if (bet.isVisible()) {
            bet.setVisible(false);
            playOrFold.setVisible(true);
        } else if (playOrFold.isVisible()) {
            playOrFold.setVisible(false);
            playOrQuit.setVisible(true);
        } else {
            bet.setVisible(true);
            playOrQuit.setVisible(false);
        }

    }

    public void handleContinueButton(ActionEvent ignoredActionEvent) {
        if (Game.isGameOver().get()) {
            return;
        }
        Game.playAgain();
        handDealt.set(false);
        switchPlayState();
        beginBettingTurn();
    }

    public void handleEndGameButton(ActionEvent ignoredActionEvent) {
        // Leave the model in a clean state: otherwise the next board would start with the
        // old hands still in Game (so nothing gets dealt) and the old wagers still placed.
        if (Game.isGameOver().get()) {
            Game.newGame();
        } else {
            Game.playAgain();
        }
        handDealt.set(false);
        SceneNavigator.back();
    }
}
