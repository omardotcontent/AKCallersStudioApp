package me.omaromar93.akcallersstudioapp;

import javafx.fxml.FXML;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.MouseButton;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;

public final class ImagePreviewController {
    @FXML
    private ImageView image;

    private static final Clipboard clipboard = Clipboard.getSystemClipboard();
    private static final ClipboardContent content = new ClipboardContent();

    @FXML
    public void initialize() {
        image.imageProperty().addListener((obs, oldImage, newImage) -> setupImage());

        setupRightClickMenu();
    }

    private void setupImage() {
        if (image.getImage() == null) {
            return;
        }

        final double originalWidth = image.getImage().getWidth();
        final double originalHeight = image.getImage().getHeight();

        final double maxSize = 500.0;

        double newWidth = originalWidth;
        double newHeight = originalHeight;

        if (originalWidth > maxSize || originalHeight > maxSize) {
            final double scale = Math.min(maxSize / originalWidth, maxSize / originalHeight);
            newWidth = originalWidth * scale;
            newHeight = originalHeight * scale;
        }

        image.setPreserveRatio(true);
        image.setFitWidth(newWidth);
        image.setFitHeight(newHeight);
    }

    private void setupRightClickMenu() {
        final ContextMenu contextMenu = new ContextMenu();
        final MenuItem openURLItem = new MenuItem("Open Link URL");
        final MenuItem copyURL = new MenuItem("Copy Link URL");

        // Add action to the menu item
        openURLItem.setOnAction(event -> {
            if (image.getImage() != null && image.getImage().getUrl() != null) {
                openURLInBrowser(image.getImage().getUrl());
            }
        });

        copyURL.setOnAction(event -> {
            if (image.getImage() != null && image.getImage().getUrl() != null) {
                content.putString(image.getImage().getUrl());
                clipboard.setContent(content);
            }
        });

        // Add the menu items to the context menu
        contextMenu.getItems().addAll(openURLItem, copyURL);

        // Set the context menu to open on right-click
        image.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                contextMenu.show(image, e.getScreenX(), e.getScreenY());
            }
        });
    }

    private void openURLInBrowser(final String url) {
        if (Desktop.isDesktopSupported()) {
            final Desktop desktop = Desktop.getDesktop();
            try {
                desktop.browse(new URI(url));
            } catch (final IOException | URISyntaxException e) {
                System.err.println(Arrays.toString(e.getStackTrace()));
            }
        }
    }
}
