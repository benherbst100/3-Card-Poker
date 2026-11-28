package edu.uic.cs342.poker;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;

public final class SceneNavigator {

    private static Stage stage;
    private static Scene scene;
    private static final Deque<Parent> history = new ArrayDeque<>();

    public static void init(Parent root, double width, double height) {
        scene = new Scene(root, width, height);
        stage = new Stage();
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(850);
        stage.show();
    }

    public static void addStylesheet(String resourcePath) {
        URL url = resource(resourcePath);
        scene.getStylesheets().add(url.toExternalForm());
    }

    private static final String DARK_THEME = "/edu/uic/cs342/poker/css/dark.css";
    private static boolean darkMode = false;

    /**
     * Turns the dark theme on or off. dark.css only redefines the colours from style.css,
     * so it is added after it (later stylesheets win) and removed to go back to light.
     */
    public static void setDarkMode(boolean on) {
        darkMode = on;
        String url = resource(DARK_THEME).toExternalForm();
        scene.getStylesheets().remove(url);
        if (on) {
            scene.getStylesheets().add(url);
        }
    }

    public static boolean isDarkMode() {
        return darkMode;
    }

    private static URL resource(String path) {
        URL url = SceneNavigator.class.getResource(path);
        if (url == null) {
            throw new IllegalArgumentException("Resource not found on classpath: " + path);
        }
        return url;
    }

    public static void back() {
        if (!history.isEmpty()) {
            scene.setRoot(history.pop());
        }

    }

    public static void next(Parent root) {
        history.push(scene.getRoot());
        scene.setRoot(root);
    }

    public static Stage getStage() {
        return stage;
    }
}
