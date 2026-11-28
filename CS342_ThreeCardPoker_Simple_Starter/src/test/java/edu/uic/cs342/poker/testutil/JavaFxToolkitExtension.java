package edu.uic.cs342.poker.testutil;

import javafx.application.Platform;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Starts the JavaFX toolkit once per JVM so that model classes which create
 * {@link javafx.scene.image.Image}s (e.g. {@code Card}) can be unit tested
 * without launching the application UI.
 */
public class JavaFxToolkitExtension implements BeforeAllCallback {

    private static volatile boolean started = false;

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        if (started) {
            return;
        }
        synchronized (JavaFxToolkitExtension.class) {
            if (started) {
                return;
            }
            CountDownLatch latch = new CountDownLatch(1);
            try {
                Platform.startup(latch::countDown);
            } catch (IllegalStateException alreadyRunning) {
                latch.countDown();
            }
            Platform.setImplicitExit(false);
            if (!latch.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("JavaFX toolkit failed to start");
            }
            started = true;
        }
    }
}
