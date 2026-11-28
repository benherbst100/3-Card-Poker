package edu.uic.cs342.poker.controller;

import edu.uic.cs342.poker.Main;
import edu.uic.cs342.poker.SceneNavigator;
import edu.uic.cs342.poker.pokerGame.Card;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.io.IOException;
import java.net.URL;

import static javafx.application.Platform.exit;

public class WelcomeController{

    @FXML private ToggleButton backOne;
    @FXML private ToggleButton backTwo;
    @FXML private ToggleButton backThree;
    @FXML private ToggleButton backFour;
    @FXML private ToggleButton backFive;
    @FXML private ToggleButton backSix;
    @FXML private ToggleButton backSeven;

    @FXML
    public TextField player1;
    private static String player1Name;

    @FXML
    public TextField player2;
    private static String player2Name;

    @FXML
    public ToggleButton darkMode;

    // C:/Users/benhe/OneDrive/Desktop/Fall 2026/CS 342/Project 2/CS342_ThreeCardPoker_Simple_Starter/src/main/resources/edu/uic/cs342/poker/images/
    private static ImageView cardBack;

    @FXML
    public void initialize() {

        // Every screen that uses this controller (menu, settings, tutorial, quit) runs
        // initialize(), so only set defaults once -- otherwise opening Settings again
        // would wipe the chosen names and card back.
        if (cardBack == null) {
            String path = "/edu/uic/cs342/poker/images/card_backs/back_1.png";

            URL url = Card.class.getResource(path);
            if (url == null) {
                System.err.println("Missing card image: " + path);
            } else {
                cardBack = new ImageView(new Image(url.toExternalForm()));
            }
        }

        // Only the Settings screen has this toggle; keep it in sync with the current theme.
        if (darkMode != null) {
            darkMode.setSelected(SceneNavigator.isDarkMode());
        }

        if (player1Name == null) {
            player1Name = "Player 1";
        }
        if (player2Name == null) {
            player2Name = "Player 2";
        }
    }

    public static ImageView getCardBack() {
        return cardBack;
    }

    @FXML
    private void handleStartButton() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource("/edu/uic/cs342/poker/fxml/gameBoard.fxml"));
        SceneNavigator.next(loader.load());

    }

    @FXML
    public void handleTutorialButton() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource("/edu/uic/cs342/poker/fxml/tutorial.fxml"));
        SceneNavigator.next(loader.load());
    }

    @FXML
    public void handleSettingsButton() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource("/edu/uic/cs342/poker/fxml/settings.fxml"));
        SceneNavigator.next(loader.load());
    }

    @FXML
    public void handleQuitButton() throws IOException {

        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource("/edu/uic/cs342/poker/fxml/confirmationWindow.fxml"));

        SceneNavigator.next(loader.load());
    }

    public void handleBackButton() {
        SceneNavigator.back();
    }

    public void handleConfirmButton() {
        exit();
    }

    public static String getPlayer1() {
        return player1Name;
    }

    public static String getPlayer2() {
        return player2Name;
    }

    public void handleSettingsBackButton() {
        if (!player1.getText().isEmpty()) {
            player1Name = player1.getText();
            player1.setPromptText(player1Name);
        }

        if (!player2.getText().isEmpty()) {
            player2Name = player2.getText();
            player2.setPromptText(player2Name);
        }

        SceneNavigator.back();
    }

    public void handleDarkModeToggle() {
        SceneNavigator.setDarkMode(darkMode.isSelected());
    }

    public void handleChangeBackground(ActionEvent actionEvent) {

        ToggleButton source = (ToggleButton) actionEvent.getSource();

        if (source != backOne) {
            backOne.setSelected(false);
        }

        if (source != backTwo) {
            backTwo.setSelected(false);
        }

        if (source != backThree) {
            backThree.setSelected(false);
        }

        if (source != backFour) {
            backFour.setSelected(false);
        }

        if (source != backFive) {
            backFive.setSelected(false);
        }

        if (source != backSix) {
            backSix.setSelected(false);
        }

        if (source != backSeven) {
            backSeven.setSelected(false);
        }

        String path = "/edu/uic/cs342/poker/images/card_backs/";

        if (source.getText().equals("Card Back 1")) {
            path += "back_1.png";

        } else if (source.getText().equals("Card Back 2")) {
            path += "back_2.png";

        } else if (source.getText().equals("Card Back 3")) {
            path += "back_3.png";

        } else if (source.getText().equals("Card Back 4")) {
            path += "back_4.png";

        } else if (source.getText().equals("Card Back 5")) {
            path += "back_6.png";

        } else if (source.getText().equals("Card Back 6")) {
            path += "back_7.png";

        } else if (source.getText().equals("Card Back 7")) {
            path += "back_8.png";
        }

        URL url = Card.class.getResource(path);
        if (url == null) {
            System.err.println("Missing card image: " + path);
        } else {
            cardBack = new ImageView(new Image(url.toExternalForm()));
        }
    }
}
