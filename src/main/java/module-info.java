module com.example.adventskalendar {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires javafx.media;

    opens com.example.adventskalendar to javafx.fxml;
    exports com.example.adventskalendar;
}