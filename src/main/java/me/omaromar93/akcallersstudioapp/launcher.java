package me.omaromar93.akcallersstudioapp;

import javafx.application.Application;
import me.omaromar93.akcallersstudioapp.Utilities.*;
import me.omaromar93.akcallersstudioapp.Utilities.Data.Data;
import me.omaromar93.akcallersstudioapp.Utilities.Data.DataManager;

public final class launcher {

    public static void main(String[] args) {
        new DataManager();
        enableProperties();
        new AnimationManager();
        new AppCore(args);
        new SoundHandler();
        new BackgroundLoopManager();
        Application.launch(App.class, args);
    }


    private static void enableProperties() {
        final Data settings = DataManager.INSTANCE.getorCreate("settings");
        final String osName = System.getProperty("os.name").toLowerCase();

        // Optimize graphics settings based on OS
        if (osName.contains("win") && settings.get("graphics") == null) {
            System.setProperty("prism.order", "d3d");
            settings.set("graphics", "d3d");
        } else if (settings.get("graphics") == null) {
            System.setProperty("prism.order", "sw");
            settings.set("graphics", "sw");
        } else {
            System.setProperty("prism.order", settings.get("graphics"));
        }

        // Enable animations and layout optimizations
        if (settings.get("animations") == null) {
            settings.set("animations", "on");
        }
        if (settings.get("sounds") == null) {
            settings.set("sounds", "on");
        }
        if (settings.get("layout") == null) {
            settings.set("layout", "on");
        }

        if (settings.get("highdpi") == null) {
            settings.set("highdpi", "true");
        }

        switch (settings.get("graphics")) {
            case "d3d" -> {
                if (settings.get("d3d.forceGPU") == null) {
                    settings.set("d3d.forceGPU", "true");
                }
                System.setProperty("prism.forceGPU", settings.get("d3d.forceGPU"));
            }
            case "es2" -> {
                if (settings.get("es2.forceGPU") == null) {
                    settings.set("es2.forceGPU", "true");
                }
                System.setProperty("prism.forceGPU", settings.get("es2.forceGPU"));
            }
            case "j2d" -> {
                if (settings.get("j2d.aliasing") == null) {
                    settings.set("j2d.aliasing", "true");
                }
                System.setProperty("prism.j2d.paint", settings.get("j2d.aliasing"));
                if (settings.get("j2d.vsync") == null) {
                    settings.set("j2d.vsync", "true");
                }
                System.setProperty("prism.j2d.vsync", settings.get("j2d.vsync"));
            }
        }

        // Performance tuning properties
        System.setProperty("prism.cacheshapes", "true");            // Enables shape caching         // Enables vertical sync
        System.setProperty("javafx.animation.fullspeed", "true");   // Full speed animation rendering
        System.setProperty("prism.scrollcacheopt", "true");         // Scroll cache optimization
        System.setProperty("prism.verbose", "false");               // Disables verbose logging to reduce overhead
        System.setProperty("prism.maxvram", "2048m");               // Increases max VRAM usage to 2GB
        System.setProperty("prism.targetvram", "512m");             // Targets 512MB of VRAM
        System.setProperty("prism.text", "t2k");                    // Optimizes text rendering with T2K
        System.setProperty("prism.shaderpixellocalstorage", "true"); // Enables pixel local storage in shaders
        System.setProperty("prism.allowhidpi", settings.get("highdpi"));           // Enables high DPI support
        System.setProperty("prism.dirtyopts", "true");              // Enables dirty region optimization
    }

}