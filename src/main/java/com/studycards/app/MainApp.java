package com.studycards.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Einstiegspunkt der Anwendung. Verwaltet das Hauptfenster (Stage) und
 * stellt eine zentrale Methode zum Wechseln zwischen den Ansichten bereit.
 */
public class MainApp extends Application {

    private static Stage primaryStage;
    private static Object currentController;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("Study Cards");
        switchView("overview-view.fxml", 700, 500);
        primaryStage.show();
    }

    /**
     * Wechselt die aktuell angezeigte Ansicht im Hauptfenster.
     *
     * @param fxmlFile Dateiname der FXML-Datei (relativ zu {@code com/studycards/views})
     * @param width    gewünschte Fensterbreite
     * @param height   gewünschte Fensterhöhe
     * @throws IOException wenn die FXML-Datei nicht geladen werden kann
     */
    public static void switchView(String fxmlFile, double width, double height) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/studycards/views/" + fxmlFile));
        Parent root = loader.load();
        currentController = loader.getController();
        Scene scene = new Scene(root, width, height);
        primaryStage.setScene(scene);
    }

    /**
     * Gibt den Controller der zuletzt über {@link #switchView} geladenen Ansicht zurück.
     * Wird genutzt, um nach einem Ansichtswechsel Daten an den neuen Controller zu übergeben.
     *
     * @return der aktuelle Controller
     */
    public static Object getCurrentController() {
        return currentController;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
