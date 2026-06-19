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
        // تمیز کردن اسم فایل اگر مسیر اضافی داشته باشد
        if (fxmlFile.contains("/")) {
            fxmlFile = fxmlFile.substring(fxmlFile.lastIndexOf("/") + 1);
        }

        // مسیر استاندارد داخل پکیج ریسورس‌ها
        String resourcePath = "/com/studycards/views/" + fxmlFile;

        java.net.URL location = MainApp.class.getResource(resourcePath);

        // اگر روش اول پیدا نکرد، روش دوم (بدون اسلش اول) را تست کند
        if (location == null) {
            location = MainApp.class.getResource("com/studycards/views/" + fxmlFile);
        }

        // اگر باز هم پیدا نکرد، از کلاس لودر مستقیم استفاده کند
        if (location == null) {
            location = MainApp.class.getClassLoader().getResource("com/studycards/views/" + fxmlFile);
        }

        // اگر هنوز نال بود، یک خطای واضح بدهد که دقیقاً کجا را گشته است
        if (location == null) {
            throw new IllegalStateException("فایل FXML پیدا نشد! مسیر بررسی شده: " + resourcePath);
        }

        FXMLLoader loader = new FXMLLoader(location);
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
