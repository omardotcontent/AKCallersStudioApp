package me.omaromar93.akcallersstudioapp;

import javafx.collections.FXCollections;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import me.omaromar93.akcallersstudioapp.Utilities.AppCore;
import me.omaromar93.akcallersstudioapp.Utilities.ClientManager;
import me.omaromar93.akcallersstudioapp.Utilities.Data.Data;
import me.omaromar93.akcallersstudioapp.Utilities.Data.DataManager;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

public final class SettingsController {

    @FXML
    private ChoiceBox render;

    private static final Data settings = DataManager.INSTANCE.getorCreate("settings");

    @FXML
    private CheckBox animations;

    @FXML
    private CheckBox sounds;

    @FXML
    private CheckBox layout;

    @FXML
    private CheckBox highdpi;

    @FXML
    private Button logout;

    @FXML
    private BorderPane main;

    @FXML
    private VBox graphicsoptions;

    private static final List<String> renders = new LinkedList<>();


    public SettingsController() {
        renders.clear();
        // {"DirectX", "OpenGL ES2", "Java API", "Dummy Rendering", "Software Rendering"}
        try {
            Class.forName("com.sun.prism.d3d.D3DPipeline");
            renders.add("DirectX");
        } catch (final Exception | IllegalAccessError ignored) {
        }

        try {
            Class.forName("com.sun.prism.es2.ES2Pipeline");
            renders.add("OpenGL ES2");
        } catch (final Exception | IllegalAccessError ignored) {
        }

        try {
            Class.forName("com.sun.prism.null3d.NULL3DPipeline");
            renders.add("NULL 3D Rendering");
        } catch (final Exception | IllegalAccessError ignored) {
        }

        try {
            Class.forName("com.sun.prism.sw.SWPipeline");
            renders.add("Software Rendering");
        } catch (final Exception | IllegalAccessError ignored) {
        }

        try {
            Class.forName("com.sun.prism.j2d.J2DPipeline");
            renders.add("Java 2D");
        } catch (final Exception | IllegalAccessError ignored) {
        }

        try {
            Class.forName("com.sun.prism.stub.StubPipeline");
            renders.add("Stub Rendering");
        } catch (final Exception | IllegalAccessError ignored) {
        }

    }

    @FXML
    public void onLogout() {
        ClientManager.INSTANCE = null;
        AppCore.INSTANCE.changeScene((Stage) main.getScene().getWindow(), "/Pages/login.fxml", true);
    }

    @FXML
    public void onHighDPI() {
        settings.set("highdpi", highdpi.isSelected() ? "true" : "false");
    }


    @FXML
    public void initialize() {
        render.setItems(FXCollections.observableArrayList(renders));
        try {
            render.setValue(getValue());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        render.setOnAction(this::folderByCategory);
        animations.setSelected(settings.get("animations").equals("on"));
        layout.setSelected(settings.get("layout").equals("on"));
        sounds.setSelected(settings.get("sounds").equals("on"));
        highdpi.setSelected(settings.get("highdpi").equals("true"));
        if(ClientManager.INSTANCE == null) logout.setVisible(false);
    }

    private void folderByCategory(final Event event) {
        final String e = ((ChoiceBox<?>) event.getSource()).getValue().toString();
        settings.set("graphics", e
                .replace("DirectX", "d3d")
                .replace("OpenGL ES2", "es2")
                .replace("NULL 3D","null3d")
                .replace("Java 2D","j2d")
                .replace("Stub Rendering","stub")
                .replace("Software Rendering","sw"));
    }

    private String getValue() throws IOException {
         switch (settings.get("graphics")) {
            case "d3d" -> {
                final HBox forceGPU = new FXMLLoader(App.class.getResource("/Pages/graphicoption.fxml")).load();
                ((Text) forceGPU.getChildren().get(0)).setText("Force GPU");
                ((Text) forceGPU.getChildren().get(2)).setText("Prioritize GPU Usage.");
                final CheckBox checkBoxGPU = ((CheckBox) forceGPU.getChildren().get(1));
                checkBoxGPU.setSelected(settings.get("d3d.forceGPU").equals("true"));
                checkBoxGPU.setOnAction(e -> settings.set("d3d.forceGPU", checkBoxGPU.isSelected() ? "true" : "false"));
                graphicsoptions.getChildren().add(forceGPU);
                return getRenderer("DirectX");
            }
            case "es2" -> {
                final HBox forceGPU = new FXMLLoader(App.class.getResource("/Pages/graphicoption.fxml")).load();
                ((Text) forceGPU.getChildren().get(0)).setText("Force GPU");
                ((Text) forceGPU.getChildren().get(2)).setText("Prioritize GPU Usage.");
                final CheckBox checkBoxGPU = ((CheckBox) forceGPU.getChildren().get(1));
                checkBoxGPU.setSelected(settings.get("es2.forceGPU").equals("true"));
                checkBoxGPU.setOnAction(e -> settings.set("es2.forceGPU", checkBoxGPU.isSelected() ? "true" : "false"));
                graphicsoptions.getChildren().add(forceGPU);
                return getRenderer("OpenGL ES2");
            }
             case "null3d" -> {
                 return getRenderer("NULL 3D");
             }
             case "sw" -> {
                 return getRenderer("Software Rendering");
             }
             case "j2d" -> {
                 // Load and configure the Anti-Aliasing option
                 final HBox antiAliasing = new FXMLLoader(App.class.getResource("/Pages/graphicoption.fxml")).load();
                 ((Text) antiAliasing.getChildren().get(0)).setText("Anti-Aliasing");
                 ((Text) antiAliasing.getChildren().get(2)).setText("Makes smoother edges.");
                 final CheckBox antiAliasingCheck = (CheckBox) antiAliasing.getChildren().get(1);
                 antiAliasingCheck.setSelected(settings.get("j2d.aliasing").equals("true"));
                 antiAliasingCheck.setOnAction(e -> settings.set("j2d.aliasing", antiAliasingCheck.isSelected() ? "true" : "false"));
                 graphicsoptions.getChildren().add(antiAliasing); // Add the entire HBox to graphicsoptions

                 // Load and configure the V-Sync option
                 final HBox vsync = new FXMLLoader(App.class.getResource("/Pages/graphicoption.fxml")).load();
                 ((Text) vsync.getChildren().get(0)).setText("V-Sync");
                 ((Text) vsync.getChildren().get(2)).setText("Syncs the vertical frames to the display");
                 final CheckBox vsyncCheck = (CheckBox) vsync.getChildren().get(1);
                 vsyncCheck.setSelected(settings.get("j2d.vsync").equals("true"));
                 vsyncCheck.setOnAction(e -> settings.set("j2d.vsync", vsyncCheck.isSelected() ? "true" : "false"));
                 graphicsoptions.getChildren().add(vsync); // Add the entire HBox to graphicsoptions
                 return getRenderer("Java 2D");
             }

             case "stub" -> {
                 return getRenderer("Stub Rendering");
             }
         }
        return "";
    }

    private String getRenderer(final String r) {
        for(final Object render: render.getItems()) {
            if(render.toString().equalsIgnoreCase(r)) {
                return render.toString();
            }
        }
        return null;
    }

    @FXML
    public void onAnimations() {
        settings.set("animations", animations.isSelected() ? "on" : "off");
    }

    @FXML
    public void onSounds() {
        settings.set("sounds", sounds.isSelected() ? "on" : "off");
    }

    @FXML
    public void onLayout() {
        settings.set("layout", layout.isSelected() ? "on" : "off");
    }
}