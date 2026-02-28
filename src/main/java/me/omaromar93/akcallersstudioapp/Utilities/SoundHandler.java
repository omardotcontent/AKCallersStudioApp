package me.omaromar93.akcallersstudioapp.Utilities;

import javafx.scene.media.MediaPlayer;
import javafx.scene.media.Media;
import me.omaromar93.akcallersstudioapp.App;
import me.omaromar93.akcallersstudioapp.Utilities.Data.Data;
import me.omaromar93.akcallersstudioapp.Utilities.Data.DataManager;

import java.util.Objects;

public final class SoundHandler {

    public static SoundHandler INSTANCE;
    Media sound;
    MediaPlayer mediaPlayer;
    private static final Data settings = DataManager.INSTANCE.getorCreate("settings");
    public SoundHandler() {INSTANCE = this;}

    public void playSound(final String name) {
        if(Objects.equals(settings.get("sounds"), "on")) {
            sound = new Media(Objects.requireNonNull(App.class.getResource("/sounds/" + name)).toExternalForm());
            mediaPlayer = new MediaPlayer(sound);
            mediaPlayer.play();
        }
    }

}