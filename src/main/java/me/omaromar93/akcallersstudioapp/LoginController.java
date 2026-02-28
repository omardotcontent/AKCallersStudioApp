package me.omaromar93.akcallersstudioapp;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import me.omaromar93.akcallersstudioapp.Utilities.*;
import org.controlsfx.control.PopOver;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public final class LoginController {

    @FXML
    private VBox popup;

    @FXML
    private PasswordField password;

    @FXML
    private TextField email;

    @FXML
    private Button login;

    @FXML
    private BorderPane main;

    @FXML
    private Button settings;

    final static PopOver popOver = new PopOver();

    final static BorderPane p;
    static {
        try {
            p = FXMLLoader.load(Objects.requireNonNull(LoginController.class.getResource("/Pages/settings.fxml")));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public LoginController() {
    }


    @FXML
    public void onUserSettings() {
        if (popOver.isShowing()) {
            popOver.hide();
        } else {
            AnimationManager.INSTANCE.playToNode(
                    List.of("scaleX", "scaleY"),
                    List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                    List.of(0.5f, 0.5f),
                    List.of(1f, 1f),
                    popOver.getScene().getRoot(),
                    0.5,
                    0, null);
            popOver.show(settings);
        }
    }

    private void setupPopOver() {
        popOver.setContentNode(p);
        popOver.setAutoFix(true);
        popOver.setAutoHide(true);
        popOver.setHideOnEscape(true);
        popOver.setDetachable(false);
        popOver.setCornerRadius(20);
        popOver.setTitle("User Settings");
        popOver.setArrowSize(0);
    }

    @FXML
    public void initialize() {
        setupPopOver();
        Platform.runLater(() -> ServerManager.INSTANCE.setCurrentStage(main.getScene().getWindow()));
        AppCore.INSTANCE.setupTileBar(true, true, main, true);
        AnimationManager.INSTANCE.playToNode(
                List.of("fade", "scaleX", "scaleY", "blur"),
                List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                List.of(0f, 1.5f, 1.5f, 100f), List.of(1f, 1f, 1f, 0f),
                main,
                1,
                1.5, null);

        AnimationManager.INSTANCE.playToNode(
                List.of("fade", "scaleX", "scaleY"),
                List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                List.of(0f, 1.5f, 1.5f), List.of(1f, 1f, 1f),
                popup,
                1,
                1.7, null);

        BackgroundLoopManager.INSTANCE.runBackgroundLoop("Login Thread", () ->
                Platform.runLater(() ->
                        login.setDisable(password.getText().isEmpty() || !email.getText().matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,10}$"))
                )
        );
    }

    @FXML
    public void onLogin() {
        BackgroundLoopManager.INSTANCE.pauseBackgroundLoop("Login Thread");
        login.setDisable(true);
        new Thread(() -> {
            final boolean validUser = ServerManager.INSTANCE.isValidUser(email.getText(), password.getText());
            Platform.runLater(() -> {
                if (validUser) {
                    BackgroundLoopManager.INSTANCE.endBackgroundLoop("Login Thread");
                    new ClientManager();
                    ClientManager.INSTANCE.setDisplayname(ServerManager.INSTANCE.getDisplayname(email.getText()));
                    ClientManager.INSTANCE.setUsername(ServerManager.INSTANCE.getUsername(email.getText()));
                    SoundHandler.INSTANCE.playSound("swoosh-6428.mp3");
                    login.setDisable(true);
                    AnimationManager.INSTANCE.playToNode(
                            List.of("fade", "scaleX", "scaleY", "blur"),
                            List.of(AnimationManager.EasingType.EXPONENTIAL_IN),
                            List.of(1f, 1f, 1f, 0f), List.of(0f, 1.2f, 1.2f, 100f),
                            main,
                            1,
                            0, () -> AppCore.INSTANCE.changeScene((Stage) main.getScene().getWindow(), "/Pages/Main.fxml", false));
                } else {
                    BackgroundLoopManager.INSTANCE.resumeBackgroundLoop("Login Thread");
                    System.out.println("User Doesn't Exist");
                }
            });
        }).start();
    }
}