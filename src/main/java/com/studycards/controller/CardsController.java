package com.studycards.controller;

import com.studycards.app.MainApp;
import com.studycards.dao.FlashcardDao;
import com.studycards.model.Flashcard;
import com.studycards.model.FlashcardSet;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Controller für die Kartenverwaltung eines einzelnen Lernsets.
 * Erlaubt das Erstellen, Bearbeiten und Löschen von Lernkarten.
 */
public class CardsController {

    @FXML
    private Label setTitleLabel;

    @FXML
    private Label formTitleLabel;

    @FXML
    private ListView<Flashcard> cardListView;

    @FXML
    private TextArea questionField;

    @FXML
    private TextArea answerField;

    private final FlashcardDao cardDao = new FlashcardDao();

    private final ObservableList<Flashcard> cards = FXCollections.observableArrayList();

    private FlashcardSet currentSet;

    /** Karte, die aktuell im Formular bearbeitet wird; null bedeutet "neue Karte". */
    private Flashcard editingCard;

    @FXML
    public void initialize() {
        cardListView.setItems(cards);
        cardListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> loadIntoForm(newVal));
    }

    /**
     * Setzt das anzuzeigende Lernset und lädt dessen Karten.
     * Muss direkt nach dem Laden dieser View aufgerufen werden.
     *
     * @param set das ausgewählte Lernset
     */
    public void setFlashcardSet(FlashcardSet set) {
        this.currentSet = set;
        setTitleLabel.setText("Karten: " + set.getName());
        loadCards();
    }

    private void loadCards() {
        try {
            cards.setAll(cardDao.findBySetId(currentSet.getId()));
        } catch (SQLException e) {
            showError("Karten konnten nicht geladen werden:\n" + e.getMessage());
        }
    }

    private void loadIntoForm(Flashcard card) {
        editingCard = card;
        if (card == null) {
            formTitleLabel.setText("Neue Karte");
            questionField.clear();
            answerField.clear();
        } else {
            formTitleLabel.setText("Karte bearbeiten");
            questionField.setText(card.getQuestion());
            answerField.setText(card.getAnswer());
        }
    }

    /**
     * Speichert die im Formular eingegebene Karte. Ist eine Karte zur
     * Bearbeitung ausgewählt, wird sie aktualisiert, ansonsten neu angelegt.
     */
    @FXML
    private void onSaveCard() {//متد هوشمند ذخیره و ویرایش :این متد متوجه می‌شود که دکمه ذخیره برای یک کارت جدید فشرده شده یا ویرایش یک کارت قدیمی
        String question = questionField.getText().trim();
        String answer = answerField.getText().trim();

        if (question.isEmpty() || answer.isEmpty()) {
            showError("Frage und Antwort dürfen nicht leer sein.");
            return;
        }
       //بررسی خالی نبودن فیلد ه
        try {
            if (editingCard == null) {//ساخت کارت جدید
                Flashcard newCard = new Flashcard(currentSet.getId(), question, answer);
                cardDao.create(newCard);//ذخیره در دیتابیس
                cards.add(newCard);//اضافه شدن به لیست گرافیکی
            } else {//ویرایش کارت موچود
                editingCard.setQuestion(question);
                editingCard.setAnswer(answer);
                cardDao.update(editingCard);//به روز رسانی در دیتابیس
                cardListView.refresh();//رفرش ظاهر لیست
            }
            onClearForm();
        } catch (SQLException e) {
            showError("Karte konnte nicht gespeichert werden:\n" + e.getMessage());
        }
    }

    /**
     * Setzt das Formular zurück (Wechsel in den "Neue Karte"-Modus).
     */
    @FXML
    private void onClearForm() {
        cardListView.getSelectionModel().clearSelection();
        loadIntoForm(null);
    }

    /**
     * Löscht die aktuell ausgewählte Karte nach einer Sicherheitsabfrage.
     */
    @FXML
    private void onDeleteCard() {//متد حذف کارت
        Flashcard selected = cardListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Bitte zuerst eine Karte auswählen.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);//ساخت پنجره تایید
        confirm.setTitle("Karte löschen");
        confirm.setHeaderText(null);
        confirm.setContentText("Diese Karte wirklich löschen?");//نمایش پیام ایا مطمین هستید؟

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                cardDao.delete(selected.getId());//حذف از دیتابیس
                cards.remove(selected);//حذف از ایست گرافیکی
                onClearForm();
            } catch (SQLException e) {
                showError("Karte konnte nicht gelöscht werden:\n" + e.getMessage());
            }
        }
    }

    /**
     * Kehrt zur Übersichtsansicht zurück.
     */
    @FXML
    private void onBack() {
        try {
            MainApp.switchView("overview-view.fxml", 700, 500);//با صدا زدن متد استاتیک switchView در کلاس MainApp، کاربر را به صفحه اصلی (Overview) برمی‌گرداند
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
