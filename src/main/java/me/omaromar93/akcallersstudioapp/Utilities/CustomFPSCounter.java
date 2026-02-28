package me.omaromar93.akcallersstudioapp.Utilities;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Random;

public final class CustomFPSCounter {
    private static CustomFPSCounter INSTANCE;
    private final Label fpsLabel;
    private long lastUpdate = 0;
    private int frames = 0, oldFps = 0;
    private static final Random rn = new Random();

    public CustomFPSCounter() {
        fpsLabel = new Label();
        INSTANCE = this;
        // Custom animation loop
        final AnimationTimer animator = new AnimationTimer() {
            @Override
            public void handle(long now) {
                frames++;
                if (now - lastUpdate >= 1_000_000_000) {
                    final int fps = frames;
                    Platform.runLater(() -> {
                        if (fps != oldFps) {
                            AnimationManager.INSTANCE.playToNode(
                                    List.of("scaleX", "scaleY", "rotate"),
                                    List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                                    List.of(1.2f, 1.2f, rn.nextBoolean() ? -5f : 5f),
                                    List.of(1f, 1f, 0f),
                                    fpsLabel,
                                    0.5,
                                    0, null
                            );
                            oldFps = fps;
                            fpsLabel.setText("FPS: " + fps);
                        }
                    });
                    frames = 0;
                    lastUpdate = now;
                }
            }
        };
        animator.start();
    }

    public static CustomFPSCounter getInstance() {
        return INSTANCE;
    }

    public void addToScene(final BorderPane root, final boolean animated) {
        Platform.runLater(() -> {
            if (root.getTop() != null) {
                fpsLabel.setTranslateX(0);
                fpsLabel.setTranslateY(0);
                final HBox tilebar = (HBox) root.getTop();
                tilebar.getChildren().add(fpsLabel);
                if (animated) {
                    AnimationManager.INSTANCE.playToNode(
                            List.of("moveY"),
                            List.of(AnimationManager.EasingType.EXPONENTIAL_OUT),
                            List.of(-100F), List.of(0f),
                            fpsLabel,
                            1,
                            1.1, null
                    );
                }
            }
        });
    }
}
