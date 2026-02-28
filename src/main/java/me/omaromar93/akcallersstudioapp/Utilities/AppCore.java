package me.omaromar93.akcallersstudioapp.Utilities;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;


import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class AppCore {

    public static AppCore INSTANCE;
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    final static String osName = System.getProperty("os.name").toLowerCase();

    public AppCore(final String[] args) {
        INSTANCE = this;
        for (final String arg : args) {
            if (arg.equals("FPS")) {
                System.out.println("FPS Mode");
                Platform.startup(CustomFPSCounter::new);
            }
        }
    }

    public static AppCore getInstance() {
        return INSTANCE;
    }

    public void runAfterSeconds(final long seconds, final Runnable runnable) {
        scheduler.schedule(() -> Platform.runLater(runnable), seconds, TimeUnit.SECONDS);
    }

    public void setupTileBar(final boolean n, final boolean b, final BorderPane root, final boolean a) {
        Platform.runLater(() -> {
            final Stage stage = (Stage) root.getScene().getWindow();
            final HBox tilebar = new HBox();
            tilebar.setSpacing(20);
            tilebar.setAlignment(Pos.BASELINE_LEFT);
            tilebar.setStyle("-fx-background-color: white; -fx-padding: 12px; -fx-font-size: 15px;");
            root.setTop(tilebar);
            tilebar.setAlignment(Pos.CENTER_LEFT);
            Platform.runLater(() -> {
                if(WindowsAPI.getHwnd() == null) {
                    tilebar.setOnMousePressed(pressEvent -> tilebar.setOnMouseDragged(dragEvent -> {
                        stage.setX(dragEvent.getScreenX() - pressEvent.getSceneX());
                        stage.setY(dragEvent.getScreenY() - pressEvent.getSceneY());
                    }));
                } else {
                    tilebar.setOnMouseDragged(e -> WindowsAPI.dragWindow(WindowsAPI.getHwnd()));
                }
            });
            if (n) {
                final ImageView imageView = new ImageView(Objects.requireNonNull(getClass().getResource("/images/akcallers_cover.png")).toExternalForm());
                imageView.setFitWidth(100);
                imageView.setFitHeight(100);
                imageView.setPreserveRatio(true);
                tilebar.getChildren().add(imageView);
            }
            if (b && osName.contains("win")) {
                final HBox buttons = new HBox();
                buttons.setAlignment(Pos.CENTER_RIGHT);
                for (final String b1 : List.of("-", "⬜", "X")) {
                    final Button button = getButton(b1, stage);
                    buttons.getChildren().add(button);
                }
                tilebar.getChildren().add(buttons);
            }
            if (a) {
                AnimationManager.INSTANCE.playToNode(
                        List.of("fade","moveY"),
                        List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                        List.of(0f,-100F), List.of(1f,0f),
                        tilebar,
                        1,
                        1, null);
            }
        });
    }

    private static Button getButton(final String b1, final Stage stage) {
        final Button button = new Button(b1);
        button.setStyle("-fx-background-color: transparent");
        switch (b1) {
            case "-" -> button.setOnAction(event -> stage.setIconified(!stage.isIconified()));
            case "⬜" -> button.setOnAction(event -> stage.setMaximized(!stage.isMaximized()));
            case "X" -> button.setOnAction(event -> AnimationManager.INSTANCE.playToNode(
                    List.of("scaleX", "scaleY", "fade", "blur"),
                    List.of(AnimationManager.EasingType.EXPONENTIAL_IN),
                    List.of(1f, 1f, 1f, 0f), List.of(1.5f, 1.5f, -2f, 100f),
                    stage.getScene().getRoot(),
                    1,
                    0, () -> System.exit(0)));
        }
        return button;
    }

    public void changeScene(final Stage stage, final String fxmlFilePath, final boolean animate) {
        if (stage == null) {
            System.out.println("Cannot change scenes while the Stage is null");
            return;
        }

        if (fxmlFilePath == null || fxmlFilePath.trim().isEmpty()) {
            System.err.println("Invalid FXML file path: " + fxmlFilePath);
            return;
        }

        Platform.runLater(() -> {
            try {
                stage.setWidth(stage.getWidth());
                stage.setHeight(stage.getHeight());
                stage.setMaximized(stage.isMaximized());
                stage.setIconified(stage.isIconified());

                // Load the FXML resource
                final FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFilePath));
                final Parent loadedRoot = loader.load();

                // Create and set the new scene
                final Scene scene = new Scene(loadedRoot);

                stage.setScene(scene);
                // Display the stage
                stage.show();

                if (CustomFPSCounter.getInstance() != null && loadedRoot instanceof BorderPane) {
                    CustomFPSCounter.getInstance().addToScene((BorderPane) loadedRoot, animate);
                }

            } catch (final IOException e) {
                System.err.println("Failed to load FXML file: " + fxmlFilePath);
            }
        });
    }





    public boolean doesMessageHaveAttachments(final int channel_id, final int unique_id) {
        try {
            final URL url = new URL("http://de1.arioxa.cloud:25570/attachments/%d/%d".formatted(channel_id, unique_id));
            final HttpURLConnection http = (HttpURLConnection) url.openConnection();
            final int statusCode = http.getResponseCode();
            return statusCode != 404;
        } catch (final Exception e) {
            return false;
        }
    }

    public List<String> getMessageAttachments(final int channel_id, final int unique_id) {
        final List<String> files = new ArrayList<>();
        try {
            final URL url = new URL("http://de1.arioxa.cloud:25570/attachments/%d/%d".formatted(channel_id, unique_id));
            final HttpURLConnection http = (HttpURLConnection) url.openConnection();
            final int statusCode = http.getResponseCode();
            if(statusCode != 404) {
                final BufferedReader in = new BufferedReader(new InputStreamReader(http.getInputStream()));
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    files.add(inputLine);
                }
            }
        } catch (final Exception e) {
            return null;
        }
        return files;
    }

    public void sendNotification(final Stage stage, final String title, final String context) {
        if (!SystemTray.isSupported()) {
            System.err.println("System tray not supported!");
            return;
        }

        // Get the system tray instance
        final SystemTray tray = SystemTray.getSystemTray();

        // Load an image for the tray icon (you can replace this with any image file)
        final Image image = Toolkit.getDefaultToolkit().createImage(stage.getIcons().get(1).getUrl());

        // Create a tray icon
        final TrayIcon trayIcon = new TrayIcon(image, stage.getTitle());
        trayIcon.setImageAutoSize(true);
        trayIcon.setToolTip(stage.getTitle() + "'s Notification");
        
        try {
            // Add the tray icon to the system tray
            tray.add(trayIcon);

            // Display the notification
            trayIcon.displayMessage(title, context, TrayIcon.MessageType.INFO);

            // Schedule a task to remove the tray icon after a delay
            final Timer timer = new Timer();
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    tray.remove(trayIcon);
                    timer.cancel();
                }
            }, 5000); // 5 seconds delay
        } catch (final AWTException e) {
            System.err.println("Unable to add tray icon: " + e.getMessage());
        }
    }

}