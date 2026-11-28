package edu.uic.cs342.poker.gui;

import edu.uic.cs342.poker.Main;
import edu.uic.cs342.poker.SceneNavigator;
import edu.uic.cs342.poker.controller.WelcomeController;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/** Main menu navigation plus the Settings screen (names and card backs). */
@ExtendWith(ApplicationExtension.class)
class WelcomeScreenFxTest {

    /** Settings toggle fx:id -> image file it should select. */
    private static final String[][] CARD_BACKS = {
            {"#backOne", "back_1.png"},
            {"#backTwo", "back_2.png"},
            {"#backThree", "back_3.png"},
            {"#backFour", "back_4.png"},
            {"#backFive", "back_6.png"},
            {"#backSix", "back_7.png"},
            {"#backSeven", "back_8.png"},
    };

    @Start
    void start(Stage ignored) throws Exception {
        new Main().start(ignored);
        // Windows opens a new process's window *behind* the app in the foreground, and the
        // robot clicks real screen coordinates -- so without this, clicks and keystrokes can
        // land in whatever other window overlaps the game.
        SceneNavigator.getStage().setAlwaysOnTop(true);
        SceneNavigator.getStage().toFront();
    }

    @AfterEach
    void tearDown() throws Exception {
        FxToolkit.cleanupStages();
    }

    private static Optional<Label> labelWithText(FxRobot robot, String text) {
        return robot.lookup(n -> n instanceof Label l && text.equals(l.getText()))
                .tryQueryAs(Label.class);
    }

    private static boolean onWelcomeScreen(FxRobot robot) {
        return robot.lookup("#welcomeLabel").tryQuery().isPresent();
    }

    private static void openSettings(FxRobot robot) {
        robot.clickOn("#settings");
        try {
            WaitForAsyncUtils.waitFor(5, java.util.concurrent.TimeUnit.SECONDS,
                    () -> robot.lookup("#player1").tryQuery().isPresent());
        } catch (java.util.concurrent.TimeoutException e) {
            fail("Settings screen didn't open");
        }
        // Settings is wider than the 480px starting window; make every control reachable.
        robot.interact(() -> {
            SceneNavigator.getStage().setWidth(1000);
            SceneNavigator.getStage().setHeight(850);
            SceneNavigator.getStage().centerOnScreen();
        });
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Fills a name field. Sets the text directly instead of robot keystrokes: on Windows a
     * freshly started test JVM may not own keyboard focus, and keystrokes would then be
     * typed into whatever other window is in the foreground.
     */
    private static void enterName(FxRobot robot, String fieldId, String name) {
        robot.clickOn(fieldId);
        robot.interact(() -> robot.lookup(fieldId).queryAs(TextField.class).setText(name));
    }

    // ------------------------------------------------------------------ main menu

    @Test
    @DisplayName("Welcome screen shows the title and all menu buttons")
    void showsTitleAndButtons(FxRobot robot) {
        assertEquals("3 Card Poker", robot.lookup("#welcomeLabel").queryAs(Label.class).getText());
        assertEquals("Start", robot.lookup("#playGame").queryButton().getText());
        assertEquals("How to Play", robot.lookup("#tutorial").queryButton().getText());
        assertEquals("Settings", robot.lookup("#settings").queryButton().getText());
        assertEquals("Quit", robot.lookup("#quit").queryButton().getText());
    }

    @Test
    @DisplayName("How to Play opens the rules screen and Back returns to the menu")
    void tutorialAndBack(FxRobot robot) {
        robot.clickOn("#tutorial");
        assertFalse(onWelcomeScreen(robot));
        robot.clickOn("#back");
        assertTrue(onWelcomeScreen(robot));
    }

    @Test
    @DisplayName("Quit asks for confirmation and No returns to the menu")
    void quitThenNo(FxRobot robot) {
        robot.clickOn("#quit");
        assertTrue(labelWithText(robot, "Are you sure you want to exit?").isPresent());
        assertTrue(robot.lookup("#yes").tryQuery().isPresent());
        robot.clickOn("#no");
        assertTrue(onWelcomeScreen(robot));
    }

    @Test
    @DisplayName("Start opens the game board with player 1 to act")
    void startOpensGameBoard(FxRobot robot) {
        robot.clickOn("#playGame");
        assertFalse(onWelcomeScreen(robot));
        assertTrue(robot.lookup("#playerTurn").queryAs(Label.class).getText().endsWith("'s turn."));
    }

    @Test
    @DisplayName("The window is large enough to show the whole game board")
    void gameBoardFitsWindow(FxRobot robot) {
        robot.clickOn("#playGame");
        WaitForAsyncUtils.waitForFxEvents();
        var root = (javafx.scene.layout.Region) SceneNavigator.getStage().getScene().getRoot();
        assertTrue(root.getScene().getWidth() >= root.getMinWidth()
                        && root.getScene().getHeight() >= root.getMinHeight(),
                "Scene is " + root.getScene().getWidth() + "x" + root.getScene().getHeight()
                        + " but the board needs " + root.getMinWidth() + "x" + root.getMinHeight());
    }

    // ------------------------------------------------------------------ settings: names

    @Test
    @DisplayName("Settings screen shows both name fields, card backs and a Back button")
    void settingsScreenContents(FxRobot robot) {
        openSettings(robot);
        assertNotNull(robot.lookup("#player1").queryAs(TextField.class));
        assertNotNull(robot.lookup("#player2").queryAs(TextField.class));
        for (String[] pair : CARD_BACKS) {
            assertTrue(robot.lookup(pair[0]).tryQuery().isPresent(), "missing " + pair[0]);
        }
        assertTrue(robot.lookup("#back").tryQuery().isPresent());
    }

    @Test
    @DisplayName("Entering names in Settings updates the player names")
    void settingsChangesNames(FxRobot robot) {
        openSettings(robot);
        enterName(robot, "#player1", "Alice");
        enterName(robot, "#player2", "Bob");
        robot.clickOn("#back");

        assertTrue(onWelcomeScreen(robot));
        assertEquals("Alice", WelcomeController.getPlayer1());
        assertEquals("Bob", WelcomeController.getPlayer2());
    }

    @Test
    @DisplayName("Names survive re-opening Settings and leaving without edits (old bug: reset to defaults)")
    void namesSurviveSecondSettingsVisit(FxRobot robot) {
        openSettings(robot);
        enterName(robot, "#player1", "Carol");
        robot.clickOn("#back");

        openSettings(robot);
        robot.clickOn("#back");

        assertEquals("Carol", WelcomeController.getPlayer1());
    }

    // ------------------------------------------------------------------ settings: card backs

    @Test
    @DisplayName("Each card-back toggle selects the matching, loadable image")
    void eachCardBackSelectsMatchingImage(FxRobot robot) {
        openSettings(robot);
        List<String> problems = new ArrayList<>();
        for (String[] pair : CARD_BACKS) {
            robot.clickOn(robot.lookup(pair[0]).queryAs(ToggleButton.class));
            WaitForAsyncUtils.waitForFxEvents();
            Image img = WelcomeController.getCardBack().getImage();
            if (img == null || img.isError() || !img.getUrl().endsWith(pair[1])) {
                problems.add(pair[0] + " -> " + (img == null ? "null" : img.getUrl()));
            }
        }
        assertTrue(problems.isEmpty(), "Wrong/unloadable card back: " + problems);
    }

    @Test
    @DisplayName("Chosen card back is used for the deck on the game board")
    void chosenCardBackUsedOnBoard(FxRobot robot) {
        openSettings(robot);
        robot.clickOn("#backThree");
        robot.clickOn("#back");
        robot.clickOn("#playGame");
        WaitForAsyncUtils.waitForFxEvents();
        Image deck = robot.lookup("#deck").queryAs(ImageView.class).getImage();
        assertTrue(deck.getUrl().endsWith("back_3.png"), deck.getUrl());
    }
}
