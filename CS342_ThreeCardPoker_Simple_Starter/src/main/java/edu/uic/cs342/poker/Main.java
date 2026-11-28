package edu.uic.cs342.poker;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource("/edu/uic/cs342/poker/fxml/welcome.fxml"));
        Parent root = loader.load();
        SceneNavigator.init(root, 480, 280);
        SceneNavigator.addStylesheet("/edu/uic/cs342/poker/css/style.css");
    }

    public static void main(String[] args) { launch(args); }
}
