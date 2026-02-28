package me.omaromar93.akcallersstudioapp;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import me.omaromar93.akcallersstudioapp.Utilities.AnimationManager;
import me.omaromar93.akcallersstudioapp.Utilities.AppCore;
import me.omaromar93.akcallersstudioapp.Utilities.BackgroundLoopManager;
import me.omaromar93.akcallersstudioapp.Utilities.ServerManager;

import java.util.List;
import java.util.Random;

public final class LoadingController {

    @FXML
    private VBox ui;

    @FXML
    private Text loading;

    @FXML
    private BorderPane main;

    public static LoadingController INSTANCE;

    private static final String[] quotes = {"Maybe have a drink?", "We're still waiting.", "This App is more animated than discord :)", "You're one unlucky human being.", "System.out.println(\"Timed out\")"};

    public LoadingController() {
        INSTANCE = this;
    }

    @FXML
    public void initialize() {
        INSTANCE = this;
        AnimationManager.INSTANCE.playToNode(
                List.of("fade", "scaleX", "scaleY"),
                List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                List.of(0f, 0.5f, 0.5f), List.of(1f, 1f, 1f),
                main,
                1,
                0.3, null);
        AppCore.INSTANCE.setupTileBar(false, true, main, true);
        startLoadingBar();
        new Thread(() -> new ServerManager("128.0.0.1", 25569)).start();
    }

    private void startLoadingBar() {
        final int[] counter = {0};
        BackgroundLoopManager.INSTANCE.runBackgroundLoop("Loading bar", () -> {
            try {
                if (counter[0] < 15) {
                    updateLoadingText("Connecting to the server");
                    Thread.sleep(500);
                    updateLoadingText("Connecting to the server.");
                    Thread.sleep(500);
                    updateLoadingText("Connecting to the server..");
                    Thread.sleep(500);
                    updateLoadingText("Connecting to the server...");
                    Thread.sleep(500);
                } else {
                    updateLoadingText(quotes[new Random().nextInt(quotes.length)]);
                    Thread.sleep(1);
                    BackgroundLoopManager.INSTANCE.endBackgroundLoop("Loading bar");
                }
                counter[0] += 1;
            } catch (final InterruptedException e) {
                System.out.println("Loading bar interrupted");
                BackgroundLoopManager.INSTANCE.endBackgroundLoop("Loading bar");
            }
        });
    }

    private void updateLoadingText(final String text) {
        Platform.runLater(() -> loading.setText(text));
    }

    public void onConnectionSuccess() {
        Platform.runLater(() -> {
            if (BackgroundLoopManager.INSTANCE.isBackgroundLoopExist("Loading bar")) {
                BackgroundLoopManager.INSTANCE.endBackgroundLoop("Loading bar");
            }
            AnimationManager.INSTANCE.playToNode(
                    List.of("fade", "scaleX", "scaleY", "blur"),
                    List.of(AnimationManager.EasingType.EXPONENTIAL_IN),
                    List.of(1f, 1f, 1f, 0f), List.of(-1f, 0.5f, 0.5f, 100f),
                    main,
                    1,
                    0.2, () -> AppCore.INSTANCE.changeScene((Stage) ui.getParent().getScene().getWindow(), "/Pages/login.fxml", true));
        });
    }
}
