module me.omaromar93.akcallersstudioapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.sun.jna.platform;
    requires com.sun.jna;

    requires org.controlsfx.controls;
    requires javafx.graphics;
    requires java.desktop;
    requires javafx.media;

    opens me.omaromar93.akcallersstudioapp to javafx.fxml;
    exports me.omaromar93.akcallersstudioapp;
}