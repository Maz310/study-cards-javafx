package com.studycards.dao;

import com.studycards.model.FlashcardSet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Datenzugriffsklasse (DAO) für Lernsets ({@link FlashcardSet}).
 * Kapselt alle SQL-Operationen auf der Tabelle {@code flashcard_sets}.
 */
public class FlashcardSetDao {

    /**
     * Lädt alle Lernsets aus der Datenbank, sortiert nach ID.
     *
     * @return Liste aller vorhandenen Lernsets
     * @throws SQLException bei einem Datenbankfehler
     */
    public List<FlashcardSet> findAll() throws SQLException {
        String sql = "SELECT id, name FROM flashcard_sets ORDER BY id;";
        List<FlashcardSet> result = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                result.add(new FlashcardSet(rs.getInt("id"), rs.getString("name")));
            }
        }
        return result;
    }

    /**
     * Legt ein neues Lernset in der Datenbank an.
     *
     * @param name Name des neuen Lernsets
     * @return das gespeicherte Lernset inklusive generierter ID
     * @throws SQLException bei einem Datenbankfehler
     */
    public FlashcardSet create(String name) throws SQLException {
        String sql = "INSERT INTO flashcard_sets (name) VALUES (?);";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return new FlashcardSet(keys.getInt(1), name);
                }
            }
        }
        return new FlashcardSet(name);
    }

    /**
     * Aktualisiert den Namen eines bestehenden Lernsets.
     *
     * @param set Lernset mit gesetzter ID und neuem Namen
     * @throws SQLException bei einem Datenbankfehler
     */
    public void update(FlashcardSet set) throws SQLException {
        String sql = "UPDATE flashcard_sets SET name = ? WHERE id = ?;";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, set.getName());
            stmt.setInt(2, set.getId());
            stmt.executeUpdate();
        }
    }

    /**
     * Löscht ein Lernset sowie alle zugehörigen Karten (über ON DELETE CASCADE).
     *
     * @param setId ID des zu löschenden Lernsets
     * @throws SQLException bei einem Datenbankfehler
     */
    public void delete(int setId) throws SQLException {
        String sql = "DELETE FROM flashcard_sets WHERE id = ?;";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, setId);
            stmt.executeUpdate();
        }
    }
}
