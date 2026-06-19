package com.studycards.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Stellt die Verbindung zur PostgreSQL-Datenbank bereit.
 * <p>
 * Zugangsdaten sind hier für die lokale Entwicklung hinterlegt. Vor dem
 * ersten Start muss das Schema aus {@code sql/schema.sql} eingespielt werden.
 */
public final class DatabaseManager {

    private static final String URL = "jdbc:postgresql://localhost:5432/postgres";
    private static final String USER = "postgres";
    private static final String PASSWORD = "";

    private DatabaseManager() {
        // Utility-Klasse, keine Instanzen erlaubt
    }

    /**
     * Öffnet eine neue Verbindung zur Datenbank.
     *
     * @return eine aktive {@link Connection}
     * @throws SQLException wenn die Verbindung nicht aufgebaut werden kann
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
