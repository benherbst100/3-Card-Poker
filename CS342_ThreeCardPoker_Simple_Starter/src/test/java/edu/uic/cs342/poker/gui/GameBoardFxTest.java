package edu.uic.cs342.poker.gui;

import edu.uic.cs342.poker.Main;
import edu.uic.cs342.poker.SceneNavigator;
import edu.uic.cs342.poker.controller.WelcomeController;
import edu.uic.cs342.poker.pokerGame.Game;
import edu.uic.cs342.poker.pokerGame.Player;
import edu.uic.cs342.poker.testutil.GameTestUtil;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static edu.uic.cs342.poker.pokerGame.Suit.*;
import static edu.uic.cs342.poker.testutil.GameTestUtil.*;
import static org.junit.jupiter.api.Assertions.*;

/** Game-board behaviour driven through real button clicks. */
@ExtendWith(ApplicationExtension.class)
class GameBoardFxTest {

    private static final String[] DEALER = {"#dealerCardOne", "#dealerCardTwo", "#dealerCardThree"};
    private static final String[] P1 = {"#player1CardOne", "#player1CardTwo", "#player1CardThree"};
    private static final String[] P2 = {"#player2CardOne", "#player2CardTwo", "#player2CardThree"};

    private FxRobot robot;

    @Start
    void start(Stage ignored) throws Exception {
        new Main().start(ignored);
        // Windows opens a new process's window *behind* the app in the foreground, and the
        // robot clicks real screen coordinates -- so without this, clicks and keystrokes can
        // land in whatever other window overlaps the game.
        SceneNavigator.getStage().setAlwaysOnTop(true);
        SceneNavigator.getStage().toFront();
    }

    @BeforeEach
    void openBoard(FxRobot robot) {
        this.robot = robot;
        robot.interact(GameTestUtil::resetGame);
        robot.clickOn("#playGame");
        // The app's default window (480x280) is smaller than the board's min size;
        // enlarge it so every control is on-screen before the robot clicks.
        robot.interact(() -> {
            SceneNavigator.getStage().setWidth(1000);
            SceneNavigator.getStage().setHeight(850);
            SceneNavigator.getStage().centerOnScreen();
        });
        WaitForAsyncUtils.waitForFxEvents();
    }

    @AfterEach
    void tearDown() throws Exception {
        robot.interact(GameTestUtil::resetSettingsNames);
        FxToolkit.cleanupStages();
    }

    // ------------------------------------------------------------------ helpers

    private Node node(String id) {
        return robot.lookup(id).query();
    }

    private String text(String id) {
        return robot.lookup(id).queryAs(Label.class).getText();
    }

    private Image image(String id) {
        return robot.lookup(id).queryAs(ImageView.class).getImage();
    }

    private Image cardBack() {
        return WelcomeController.getCardBack().getImage();
    }

    private void waitUntil(String what, Callable<Boolean> condition) {
        try {
            WaitForAsyncUtils.waitFor(15, TimeUnit.SECONDS, condition);
        } catch (TimeoutException e) {
            fail("Timed out waiting for: " + what);
        }
        WaitForAsyncUtils.waitForFxEvents();
    }

    /** Waits until Play/Fold is shown and clickable (deal + flip animations finished). */
    private void waitForDecision() {
        waitUntil("Play/Fold to be enabled",
                () -> node("#playOrFold").isVisible() && !node("#playOrFold").isDisabled());
    }

    private void setSlider(double value) {
        robot.interact(() -> robot.lookup("#betSlider").queryAs(Slider.class).setValue(value));
    }

    /** One player's betting turn: Ante at {@code ante}, then Pair Plus ({@code pp > 0}) or No Extra Bet. */
    private void betTurn(double ante, double pp) {
        setSlider(ante);
        robot.clickOn("#ante");
        if (pp > 0) {
            setSlider(pp);
            robot.clickOn("#pairPlus");
        } else {
            robot.clickOn("#noBet");
        }
        WaitForAsyncUtils.waitForFxEvents();
    }

    private void bothBetAndDeal(double p1Ante, double p1PP, double p2Ante, double p2PP) {
        betTurn(p1Ante, p1PP);
        betTurn(p2Ante, p2PP);
        waitForDecision();
    }

    private void act(String buttonId) {
        robot.clickOn(buttonId);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /** Clicks Play/Fold for player 1, waits for the hand-over flips, then for player 2. */
    private void bothDecide(String p1Button, String p2Button) {
        act(p1Button);
        waitForDecision();
        act(p2Button);
        waitUntil("round to finish", () -> node("#playOrQuit").isVisible());
    }

    private void rig(Runnable r) {
        robot.interact(r);
    }

    private void assertFaceUp(String[] ids, Player owner) {
        for (int i = 0; i < 3; i++) {
            assertSame(owner.getHand().get(i).getImage().getImage(), image(ids[i]),
                    ids[i] + " should show " + owner.getName() + "'s card face");
        }
    }

    private void assertFaceDown(String[] ids) {
        for (String id : ids) {
            assertSame(cardBack(), image(id), id + " should show the card back");
        }
    }

    private Bounds sceneBounds(String id) {
        Node n = node(id);
        return n.localToScene(n.getBoundsInLocal());
    }

    // ------------------------------------------------------------------ layout

    @Test
    @DisplayName("Dealer's cards use the same spacing as the players' cards")
    void dealerSpacingMatchesPlayers() {
        HBox dealerRow = (HBox) node("#dealerCards");
        // Card -> its slot -> the row.
        HBox p1Row = (HBox) node("#player1CardOne").getParent().getParent();
        HBox p2Row = (HBox) node("#player2CardOne").getParent().getParent();
        assertEquals(p1Row.getSpacing(), dealerRow.getSpacing());
        assertEquals(p2Row.getSpacing(), dealerRow.getSpacing());

        double dealerGap = sceneBounds("#dealerCardTwo").getMinX() - sceneBounds("#dealerCardOne").getMinX();
        double playerGap = sceneBounds("#player1CardTwo").getMinX() - sceneBounds("#player1CardOne").getMinX();
        assertEquals(playerGap, dealerGap, 0.5, "card-to-card distance differs between dealer and player rows");
    }

    @Test
    @DisplayName("Every card position and the deck sit on a darker card-slot spot")
    void everyCardHasASlot() {
        for (String[] group : new String[][]{DEALER, P1, P2, {"#deck"}}) {
            for (String id : group) {
                Node slot = node(id).getParent();
                assertTrue(slot.getStyleClass().contains("card-slot"), id + " is not on a card slot");
                Bounds s = slot.localToScene(slot.getBoundsInLocal());
                Bounds c = sceneBounds(id);
                assertTrue(s.getMinX() < c.getMinX() && s.getMaxX() > c.getMaxX()
                                && s.getMinY() < c.getMinY() && s.getMaxY() > c.getMaxY(),
                        "slot doesn't frame " + id);
            }
        }
    }

    @Test
    @DisplayName("Card slots are visible before any cards are dealt")
    void slotsVisibleBeforeDeal() {
        Node slot = node("#dealerCardOne").getParent();
        assertTrue(slot.isVisible());
        assertFalse(node("#dealerCardOne").isVisible());
        assertNotNull(((javafx.scene.layout.Region) slot).getBackground(), "slot has no CSS background");
    }

    @Test
    @DisplayName("There is visible space between the dealer's cards and the deck")
    void gapBetweenDealerAndDeck() {
        double dealerBottom = sceneBounds("#dealerCards").getMaxY();
        double deckTop = sceneBounds("#deck").getMinY();
        assertTrue(deckTop - dealerBottom >= 30,
                "only " + (deckTop - dealerBottom) + "px between dealer cards and deck");
    }

    // ------------------------------------------------------------------ betting

    @Test
    @DisplayName("Initial board: player 1's turn, $100 each, only Ante is enabled")
    void initialBoard() {
        assertEquals("Player 1's turn.", text("#playerTurn"));
        assertTrue(text("#player1Money").contains("100"));
        assertTrue(text("#player2Money").contains("100"));
        assertTrue(node("#bet").isVisible());
        assertFalse(node("#playOrFold").isVisible());
        assertFalse(node("#ante").isDisabled());
        assertTrue(node("#pairPlus").isDisabled());
        assertTrue(node("#noBet").isDisabled());
    }

    @Test
    @DisplayName("No cards are visible before betting")
    void cardsHiddenBeforeDeal() {
        for (String[] group : new String[][]{DEALER, P1, P2}) {
            for (String id : group) {
                assertFalse(node(id).isVisible(), id + " should be hidden before the deal");
            }
        }
    }

    @Test
    @DisplayName("Ante locks in and unlocks the Pair Plus step")
    void anteUnlocksPairPlus() {
        setSlider(15);
        robot.clickOn("#ante");
        assertEquals(15.0, Game.getPlayer1Bet());
        assertTrue(node("#ante").isDisabled());
        assertFalse(node("#pairPlus").isDisabled());
        assertFalse(node("#noBet").isDisabled());
    }

    @Test
    @DisplayName("Bet slider only produces whole-dollar wagers")
    void sliderSnapsToWholeDollars() {
        setSlider(12.6);
        robot.clickOn("#ante");
        double ante = Game.getPlayer1Bet();
        assertEquals(Math.rint(ante), ante, "ante was " + ante);
    }

    @Test
    @DisplayName("After player 1 bets, it's player 2's turn with a fresh Ante button and nothing dealt")
    void player1BetPassesTurn() {
        betTurn(10, 0);
        assertEquals("Player 2's turn.", text("#playerTurn"));
        assertFalse(node(P1[0]).isVisible());
        assertFalse(node("#ante").isDisabled());
        assertTrue(node("#pairPlus").isDisabled());
    }

    @Test
    @DisplayName("Slider can't go above what the current player can cover")
    void sliderCappedByMoney() {
        // Player 2's betting turn is set up after player 1 finishes, so it sees this balance.
        rig(() -> setMoney(Game.getPlayer2(), 30));
        betTurn(10, 0);
        Slider slider = robot.lookup("#betSlider").queryAs(Slider.class);
        assertEquals(15.0, slider.getMax(), "ante slider should stop at half of $30");

        setSlider(10);
        robot.clickOn("#ante");
        assertEquals(10.0, slider.getMax(), "pair plus slider should stop at $30 - 2 x $10");
    }

    @Test
    @DisplayName("Once both players bet, cards are dealt and Play/Fold replaces betting")
    void bothBetsDeal() {
        bothBetAndDeal(10, 0, 10, 0);
        assertEquals(3, Game.getPlayer1().getHand().size());
        for (String[] group : new String[][]{DEALER, P1, P2}) {
            for (String id : group) {
                assertTrue(node(id).isVisible(), id + " should be visible after the deal");
            }
        }
        assertFalse(node("#bet").isVisible());
        assertTrue(node("#playOrFold").isVisible());
        assertEquals("Player 1's turn.", text("#playerTurn"));
    }

    @Test
    @DisplayName("Pair Plus button records the Pair Plus wager")
    void pairPlusRecorded() {
        bothBetAndDeal(10, 20, 5, 5);
        assertEquals(20.0, Game.getPlayer1PairPlus());
        assertEquals(5.0, Game.getPlayer2PairPlus());
    }

    // ------------------------------------------------------------------ card visibility

    @Test
    @DisplayName("After the deal player 1 sees their cards; player 2's and the dealer's stay face down")
    void player1SeesOwnCards() {
        bothBetAndDeal(10, 0, 10, 0);
        assertFaceUp(P1, Game.getPlayer1());
        assertFaceDown(P2);
        assertFaceDown(DEALER);
    }

    @Test
    @DisplayName("On player 2's turn, player 2's cards are shown and player 1's are hidden")
    void player2SeesOwnCards() {
        bothBetAndDeal(10, 0, 10, 0);
        act("#playHand");
        waitForDecision();
        assertEquals("Player 2's turn.", text("#playerTurn"));
        assertFaceUp(P2, Game.getPlayer2());
        assertFaceDown(P1);
        assertFaceDown(DEALER);
    }

    @Test
    @DisplayName("At showdown everyone's cards, including the dealer's, are face up")
    void showdownRevealsAll() {
        bothBetAndDeal(10, 0, 10, 0);
        bothDecide("#playHand", "#playHand");
        waitUntil("flips to finish", () -> !node("#playOrFold").isDisabled());
        assertFaceUp(DEALER, Game.getDealer());
        assertFaceUp(P1, Game.getPlayer1());
        assertFaceUp(P2, Game.getPlayer2());
    }

    // ------------------------------------------------------------------ money

    @Test
    @DisplayName("Play wager equals the Ante even if the slider was moved afterwards (old bug)")
    void playEqualsAnteNotSlider() {
        bothBetAndDeal(10, 0, 25, 0);   // slider is left at 25 by player 2
        act("#playHand");
        assertEquals(10.0, Game.getPlayer1PlayBet());
    }

    @Test
    @DisplayName("Folding forfeits Ante + Pair Plus and the money label updates")
    void foldForfeitsAnteAndPairPlus() {
        bothBetAndDeal(10, 5, 10, 0);
        act("#foldHand");
        assertEquals(85.0, Game.getPlayer1().getMoney());
        assertTrue(text("#player1Money").contains("85"), "label was: " + text("#player1Money"));
    }

    @Test
    @DisplayName("Rigged win: Ante + Play + Pair Plus paid and shown in labels")
    void riggedWinPaysOut() {
        bothBetAndDeal(10, 5, 10, 0);
        rig(() -> {
            setHand(Game.getDealer(), c(2, Spade), c(2, Heart), c(9, Club));
            setHand(Game.getPlayer1(), c(7, Spade), c(7, Heart), c(7, Diamond));
            setHand(Game.getPlayer2(), c(3, Club), c(5, Diamond), c(8, Spade));
        });
        bothDecide("#playHand", "#playHand");
        assertEquals(270.0, Game.getPlayer1().getMoney());   // +20 ante/play, +150 pair plus
        assertEquals(80.0, Game.getPlayer2().getMoney());
        assertTrue(text("#player1Money").contains("270"));
        assertTrue(node("#player1Result").isVisible());
        assertTrue(text("#player1Result").contains("beat the dealer"), text("#player1Result"));
        assertTrue(text("#player1Result").contains("+$170"), text("#player1Result"));
        assertTrue(text("#player2Result").contains("-$20"), text("#player2Result"));
        assertTrue(text("#player1Result").contains("Three of a Kind"), text("#player1Result"));
        assertEquals("Dealer qualifies with a Pair.", text("#dealerResult"));
    }

    @Test
    @DisplayName("Dealer qualifying on high card names its top card")
    void dealerQualifiesOnHighCard() {
        bothBetAndDeal(10, 0, 10, 0);
        rig(() -> setHand(Game.getDealer(), c(3, Spade), c(8, Heart), c(K, Club)));
        bothDecide("#foldHand", "#foldHand");
        assertEquals("Dealer qualifies with King-high.", text("#dealerResult"));
    }

    @Test
    @DisplayName("Dealer result is hidden until the showdown and after Play Again")
    void dealerResultHiddenOutsideShowdown() {
        assertFalse(node("#dealerResult").isVisible());
        bothBetAndDeal(10, 0, 10, 0);
        assertFalse(node("#dealerResult").isVisible(), "must not leak the dealer's hand early");
        bothDecide("#foldHand", "#foldHand");
        assertTrue(node("#dealerResult").isVisible());
        act("#playAgain");
        assertFalse(node("#dealerResult").isVisible());
    }

    @Test
    @DisplayName("Dealer doesn't qualify: no ante/play money moves and the ante carries to next round")
    void dealerNotQualifiedCarriesAnte() {
        bothBetAndDeal(10, 0, 15, 0);
        rig(() -> {
            setHand(Game.getDealer(), c(2, Spade), c(7, Heart), c(J, Diamond));
            setHand(Game.getPlayer1(), c(3, Spade), c(4, Heart), c(9, Club));
            setHand(Game.getPlayer2(), c(5, Spade), c(6, Heart), c(10, Club));
        });
        bothDecide("#playHand", "#playHand");
        assertEquals(100.0, Game.getPlayer1().getMoney());
        assertTrue(node("#dealerResult").isVisible());
        assertEquals("Dealer has Jack-high and didn't qualify: Play bets returned, Antes carry over.",
                text("#dealerResult"));
        assertFalse(text("#player1Result").contains("qualify"),
                "qualification text belongs under the dealer: " + text("#player1Result"));
        assertTrue(sceneBounds("#dealerResult").getMinY() >= sceneBounds("#dealerCards").getMaxY(),
                "dealer result should sit under the dealer's cards");

        act("#playAgain");
        assertTrue(text("#playerTurn").contains("carried over"), text("#playerTurn"));
        assertTrue(node("#ante").isDisabled(), "carried ante can't be re-placed");
        assertFalse(node("#noBet").isDisabled());
        assertEquals(10.0, Game.getPlayer1Bet());
    }

    @Test
    @DisplayName("Player 1 plays, player 2 folds: round ends with Play Again / Main Menu")
    void playThenFoldEndsRound() {
        bothBetAndDeal(10, 0, 10, 0);
        bothDecide("#playHand", "#foldHand");
        assertEquals(90.0, Game.getPlayer2().getMoney());
        assertTrue(text("#player2Result").contains("folded"), text("#player2Result"));
        assertFalse(node("#playOrFold").isVisible());
        assertTrue(node("#playOrQuit").isVisible());
    }

    // ------------------------------------------------------------------ next round / navigation

    @Test
    @DisplayName("Play Again clears the table and returns to betting with balances kept")
    void playAgainResets() {
        bothBetAndDeal(10, 0, 10, 0);
        bothDecide("#foldHand", "#foldHand");
        act("#playAgain");
        assertTrue(node("#bet").isVisible());
        assertFalse(node("#player1Result").isVisible());
        assertFalse(node(P1[0]).isVisible());
        assertEquals(90.0, Game.getPlayer1().getMoney());
        assertEquals("Player 1's turn.", text("#playerTurn"));
        assertFalse(node("#ante").isDisabled());
    }

    @Test
    @DisplayName("Main Menu after a round, then Start: fresh table, no leftover hands or wagers")
    void mainMenuThenStartIsClean() {
        bothBetAndDeal(10, 5, 10, 0);
        bothDecide("#foldHand", "#foldHand");
        act("#endGame");
        assertTrue(robot.lookup("#welcomeLabel").tryQuery().isPresent());
        assertTrue(Game.getPlayer1().getHand().isEmpty(), "old hand would block the next deal");
        assertEquals(0.0, Game.getPlayer1Bet());

        robot.clickOn("#playGame");
        WaitForAsyncUtils.waitForFxEvents();
        assertFalse(node(P1[0]).isVisible());
        assertFalse(node("#player1Result").isVisible());
        assertEquals(85.0, Game.getPlayer1().getMoney(), "balances survive a trip to the menu");
    }

    @Test
    @DisplayName("Going broke ends the game: Play Again disabled, Main Menu starts over at $100")
    void brokePlayerEndsGame() {
        rig(() -> setMoney(Game.getPlayer1(), 10));
        bothBetAndDeal(5, 0, 5, 0);
        rig(() -> {
            setHand(Game.getDealer(), c(7, Spade), c(7, Heart), c(7, Diamond));
            setHand(Game.getPlayer1(), c(2, Spade), c(4, Heart), c(9, Club));
            setHand(Game.getPlayer2(), c(3, Club), c(5, Diamond), c(8, Spade));
        });
        bothDecide("#playHand", "#playHand");
        assertEquals(0.0, Game.getPlayer1().getMoney());
        assertTrue(Game.isGameOver().get());
        assertTrue(robot.lookup("#playAgain").queryAs(Button.class).isDisabled());
        assertTrue(text("#playerTurn").startsWith("Game over"), text("#playerTurn"));

        act("#endGame");
        assertEquals(100.0, Game.getPlayer1().getMoney());
        assertFalse(Game.isGameOver().get());
    }

    @Test
    @DisplayName("Names changed in Settings after a game show up on the next Start (old bug)")
    void renameAfterFirstGameApplies() {
        bothBetAndDeal(10, 0, 10, 0);
        bothDecide("#foldHand", "#foldHand");
        act("#endGame");

        robot.clickOn("#settings");
        waitUntil("Settings to open", () -> robot.lookup("#player1").tryQuery().isPresent());
        robot.clickOn("#player1");
        robot.interact(() -> robot.lookup("#player1").queryAs(TextField.class).setText("Dana"));
        robot.clickOn("#player2");
        robot.interact(() -> robot.lookup("#player2").queryAs(TextField.class).setText("Eli"));
        robot.clickOn("#back");
        waitUntil("menu", () -> robot.lookup("#welcomeLabel").tryQuery().isPresent());

        robot.clickOn("#playGame");
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("Dana", text("#player1Name"));
        assertEquals("Eli", text("#player2Name"));
        assertEquals("Dana's turn.", text("#playerTurn"));
        assertEquals(90.0, Game.getPlayer1().getMoney(), "renaming must not reset the balance");
    }
}
