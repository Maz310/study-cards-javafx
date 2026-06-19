module org.example.studycard {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;

    opens com.studycards.app to javafx.graphics, javafx.fxml;
    opens com.studycards.controller to javafx.fxml;

    exports com.studycards.app;
}