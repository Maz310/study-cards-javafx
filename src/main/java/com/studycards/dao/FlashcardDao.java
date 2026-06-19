package com.studycards.dao;

import com.studycards.model.Flashcard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Datenzugriffsklasse (DAO) für Lernkarten ({@link Flashcard}).
 * Kapselt alle SQL-Operationen auf der Tabelle {@code flashcards}.
 */
public class FlashcardDao {

    /**
     * Lädt alle Karten eines bestimmten Lernsets.
     *
     * @param setId ID des Lernsets
     * @return Liste der Karten dieses Sets, sortiert nach ID
     * @throws SQLException bei einem Datenbankfehler
     */
    public List<Flashcard> findBySetId(int setId) throws SQLException {
        String sql = "SELECT id, set_id, question, answer FROM flashcards WHERE set_id = ? ORDER BY id;";
        List<Flashcard> result = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, setId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(new Flashcard(
                            rs.getInt("id"),
                            rs.getInt("set_id"),
                            rs.getString("question"),
                            rs.getString("answer")
                    ));
                }
            }
        }
        return result;
    }

    /**
     * Legt eine neue Karte in der Datenbank an.
     *
     * @param card Karte mit gesetztem setId, question und answer (id wird ignoriert)
     * @return die gespeicherte Karte inklusive generierter ID
     * @throws SQLException bei einem Datenbankfehler
     */
    public Flashcard create(Flashcard card) throws SQLException {
        String sql = "INSERT INTO flashcards (set_id, question, answer) VALUES (?, ?, ?);";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, card.getSetId());
            stmt.setString(2, card.getQuestion());
            stmt.setString(3, card.getAnswer());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    card.setId(keys.getInt(1));
                }
            }
        }
        return card;
    }

    /**
     * Aktualisiert Frage und Antwort einer bestehenden Karte.
     *
     * @param card Karte mit gesetzter ID und neuen Werten für Frage/Antwort
     * @throws SQLException bei einem Datenbankfehler
     */
    public void update(Flashcard card) throws SQLException {
        String sql = "UPDATE flashcards SET question = ?, answer = ? WHERE id = ?;";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, card.getQuestion());
            stmt.setString(2, card.getAnswer());
            stmt.setInt(3, card.getId());
            stmt.executeUpdate();
        }
    }

    /**
     * Löscht eine Karte anhand ihrer ID.
     *
     * @param cardId ID der zu löschenden Karte
     * @throws SQLException bei einem Datenbankfehler
     */
    public void delete(int cardId) throws SQLException {
        String sql = "DELETE FROM flashcards WHERE id = ?;";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, cardId);
            stmt.executeUpdate();
        }
    }
}
