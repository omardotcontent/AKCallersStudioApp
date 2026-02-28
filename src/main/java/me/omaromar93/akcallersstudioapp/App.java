package me.omaromar93.akcallersstudioapp;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.WindowEvent;
import me.omaromar93.akcallersstudioapp.Utilities.WindowsAPI;

import java.io.IOException;
import java.util.Objects;

public class App extends Application {

    @Override
    public void start(final Stage stage) throws IOException {
        final FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/Pages/loading.fxml"));
        final Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("AKCallers Studio App");
        stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/icon.png"))));
        scene.setFill(Color.TRANSPARENT);
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setMinHeight(400);
        stage.setMinWidth(600);
        stage.setScene(scene);
        stage.setFullScreenExitHint("");

        stage.getScene().getWindow().addEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, this::endIt);
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            Platform.runLater(() -> WindowsAPI.hideWindowsBar(stage.getTitle()));
        } else {
            System.out.println("Non-Windows OS Detected | Using other alternative methods.");
            stage.initStyle(StageStyle.DECORATED);
        }
        stage.show();
    }

    private void endIt(final WindowEvent event) {
        System.exit(0);
    }
}