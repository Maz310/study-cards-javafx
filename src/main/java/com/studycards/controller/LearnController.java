package com.studycards.controller;

import com.studycards.app.MainApp;
import com.studycards.dao.FlashcardDao;
import com.studycards.model.Flashcard;
import com.studycards.model.FlashcardSet;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Controller für den Lernmodus. Zeigt Karten eines Lernsets nacheinander an,
 * erlaubt das Aufdecken der Antwort und die Bewertung gewusst/nicht gewusst.
 * Am Ende wird eine kurze Zusammenfassung der Sitzung angezeigt.
 */
public class LearnController {

    @FXML
    private Label setTitleLabel;

    @FXML
    private Label progressLabel;

    @FXML
    private Label cardTextLabel;

    @FXML
    private Button revealButton;

    @FXML
    private HBox ratingBox;

    private final FlashcardDao cardDao = new FlashcardDao();

    private FlashcardSet currentSet;
    private List<Flashcard> cards;
    private int currentIndex;
    private boolean answerRevealed;

    private int knownCount;
    private int notKnownCount;

    /**
     * Setzt das zu lernende Lernset und startet die Lernsitzung von vorne.
     *
     * @param set das ausgewählte Lernset
     */
    public void setFlashcardSet(FlashcardSet set) {//این متد جادویی شروع آزمون است. وقتی در صفحه قبل روی "شروع آزمون" کلیک می‌شود، این متد صدا زده شده و تمام کارت‌های مربوط به این مجموعه را از طریق cardDao لود می‌کند و متغیرها را به حالت اولیه (صفر) برمی‌گرداند.
        this.currentSet = set;
        setTitleLabel.setText("Lernmodus: " + set.getName());
        try {
            cards = cardDao.findBySetId(set.getId());//کشیدن تمام کارت ها این مجموعه از دیتابیس
        } catch (SQLException e) {
            showError("Karten konnten nicht geladen werden:\n" + e.getMessage());
            cards = List.of();
        }
        currentIndex = 0;//شروع از کارت اول
        knownCount = 0;//صفر کردن شمارنده بلد بوده ها
        notKnownCount = 0;//صفر کردن شمارنده بلد نبوده ها
        showCurrentCard();
    }

    private void showCurrentCard() {
        if (cards.isEmpty()) {
            cardTextLabel.setText("Dieses Lernset enthält noch keine Karten.");
            progressLabel.setText("");
            revealButton.setVisible(false);
            revealButton.setManaged(false);
            ratingBox.setVisible(false);
            ratingBox.setManaged(false);
            return;
        }

        if (currentIndex >= cards.size()) {
            showSummary();//اگر کارت ها تمام شد کارنامه را نشان بده
            return;
        }

        Flashcard card = cards.get(currentIndex);
        answerRevealed = false;//جواب هنوز مخفی است
        cardTextLabel.setText(card.getQuestion());//نمایش متن سوال
        progressLabel.setText("Karte " + (currentIndex + 1) + " von " + cards.size());//نمایش وضعین پیشرفت مثلا کارت 2 از 10

        revealButton.setVisible(true);//دکمه"نمایش جواب"ظاهر میشود.
        revealButton.setManaged(true);
        ratingBox.setVisible(false);//دکمه های امتیاز دهی مخفی بمانند
        ratingBox.setManaged(false);
    }

    /**
     * Deckt die Antwort der aktuellen Karte auf und zeigt die Bewertungsbuttons an.
     */
    @FXML
    private void onReveal() {//اشکارسازی پاسخ
        if (cards.isEmpty() || currentIndex >= cards.size()) {
            return;
        }
        Flashcard card = cards.get(currentIndex);
        cardTextLabel.setText(card.getAnswer());//نمایش متن جواب
        answerRevealed = true;

        revealButton.setVisible(false);//مخفی کردن نمایش جواب
        revealButton.setManaged(false);
        ratingBox.setVisible(true);//نمایان کردن دکمه های Gewusst nicht gewusst
        ratingBox.setManaged(true);
    }

    /**
     * Markiert die aktuelle Karte als "gewusst" und geht zur nächsten Karte.
     */
    @FXML
    private void onKnown() {
        if (!answerRevealed) {//تا جواب را ندیده نباید امتیاز ثبت شود
            return;
        }
        knownCount++;//یه امتیاز به بلد بوده ها اضافه کن
        nextCard();//برو کارت بعدی
    }

    /**
     * Markiert die aktuelle Karte als "nicht gewusst" und geht zur nächsten Karte.
     */
    @FXML
    private void onNotKnown() {
        if (!answerRevealed) {
            return;
        }
        notKnownCount++;
        nextCard();
    }

    private void nextCard() {
        currentIndex++;
        showCurrentCard();
    }

    private void showSummary() {//پایان ازمون و نمایش نتیجه
        cardTextLabel.setText(
                "Lernsitzung abgeschlossen!\n\n"
                        + "Gewusst: " + knownCount + "\n"
                        + "Nicht gewusst: " + notKnownCount);
        progressLabel.setText("");
        revealButton.setVisible(false);
        revealButton.setManaged(false);
        ratingBox.setVisible(false);
        ratingBox.setManaged(false);
    }

    /**
     * Kehrt zur Übersichtsansicht zurück.
     */
    @FXML
    private void onBack() {
        try {
            MainApp.switchView("overview-view.fxml", 700, 500);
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
