package com.studycards.controller;

import com.studycards.app.MainApp;
import com.studycards.dao.FlashcardSetDao;
import com.studycards.model.FlashcardSet;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Controller für die Übersichtsansicht. Zeigt alle vorhandenen Lernsets an
 * und ermöglicht das Anlegen, Umbenennen und Löschen von Sets sowie die
 * Navigation in die Kartenverwaltung und den Lernmodus.
 */
public class OverviewController {

    @FXML
    private ListView<FlashcardSet> setListView;

    @FXML
    private TextField newSetNameField;

    private final FlashcardSetDao setDao = new FlashcardSetDao();

    private final ObservableList<FlashcardSet> sets = FXCollections.observableArrayList();

    /**
     * Wird von JavaFX automatisch nach dem Laden der FXML-Datei aufgerufen.
     * Lädt alle Lernsets aus der Datenbank.
     */
    @FXML
    public void initialize() {
        setListView.setItems(sets);
        loadSets();
    }

    /**
     * Lädt alle Lernsets neu aus der Datenbank und aktualisiert die Liste.
     */
    private void loadSets() {
        try {
            sets.setAll(setDao.findAll());
        } catch (SQLException e) {
            showError("Lernsets konnten nicht geladen werden:\n" + e.getMessage());
        }
    }

    /**
     * Erstellt ein neues Lernset mit dem im Textfeld eingegebenen Namen.
     */
    @FXML
    private void onCreateSet() {
        String name = newSetNameField.getText().trim();
        if (name.isEmpty()) {
            showError("Bitte einen Namen für das Lernset eingeben.");
            return;
        }
        try {
            FlashcardSet created = setDao.create(name);
            sets.add(created);
            newSetNameField.clear();
        } catch (SQLException e) {
            showError("Lernset konnte nicht erstellt werden:\n" + e.getMessage());
        }
    }

    /**
     * Benennt das aktuell ausgewählte Lernset um.
     */
    @FXML
    private void onRenameSet() {
        FlashcardSet selected = setListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Bitte zuerst ein Lernset auswählen.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getName());
        dialog.setTitle("Lernset umbenennen");
        dialog.setHeaderText(null);
        dialog.setContentText("Neuer Name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newName -> {
            String trimmed = newName.trim();
            if (trimmed.isEmpty()) {
                return;
            }
            selected.setName(trimmed);
            try {
                setDao.update(selected);
                setListView.refresh();
            } catch (SQLException e) {
                showError("Lernset konnte nicht aktualisiert werden:\n" + e.getMessage());
            }
        });
    }

    /**
     * Löscht das aktuell ausgewählte Lernset nach einer Sicherheitsabfrage.
     */
    @FXML
    private void onDeleteSet() {
        FlashcardSet selected = setListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Bitte zuerst ein Lernset auswählen.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Lernset löschen");
        confirm.setHeaderText(null);
        confirm.setContentText("Lernset \"" + selected.getName() + "\" inklusive aller Karten löschen?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                setDao.delete(selected.getId());
                sets.remove(selected);
            } catch (SQLException e) {
                showError("Lernset konnte nicht gelöscht werden:\n" + e.getMessage());
            }
        }
    }

    /**
     * Öffnet die Kartenverwaltung für das ausgewählte Lernset.
     */
    @FXML
    private void onManageCards() {
        FlashcardSet selected = setListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Bitte zuerst ein Lernset auswählen.");
            return;
        }
        try {
            MainApp.switchView("cards-view.fxml", 700, 500);
            CardsController controller = (CardsController) MainApp.getCurrentController();
            controller.setFlashcardSet(selected);
        } catch (IOException e) {
            showError("Ansicht konnte nicht geladen werden:\n" + e.getMessage());
        }
    }

    /**
     * Startet den Lernmodus für das ausgewählte Lernset.
     */
    @FXML
    private void onStartLearning() {
        FlashcardSet selected = setListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Bitte zuerst ein Lernset auswählen.");
            return;
        }
        try {
            MainApp.switchView("learn-view.fxml", 700, 500);
            LearnController controller = (LearnController) MainApp.getCurrentController();
            controller.setFlashcardSet(selected);
        } catch (IOException e) {
            showError("Ansicht konnte nicht geladen werden:\n" + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fehler");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
