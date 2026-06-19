package com.studycards.model;

/**
 * Repräsentiert ein Lernset (eine Kategorie von Lernkarten), z.B. "Java Grundlagen".
 * Die eigentlichen Karten werden separat über das DAO geladen, um unnötige
 * Datenbankabfragen zu vermeiden, solange nur die Übersicht angezeigt wird.
 */
public class FlashcardSet {

    private int id;
    private String name;

    /**
     * Erstellt ein neues Lernset, das noch nicht in der Datenbank existiert (id = 0).
     *
     * @param name Name des Lernsets
     */
    public FlashcardSet(String name) {
        this(0, name);
    }

    /**
     * Erstellt ein Lernset mit bekannter ID (z.B. beim Laden aus der Datenbank).
     *
     * @param id   Primärschlüssel des Lernsets
     * @param name Name des Lernsets
     */
    public FlashcardSet(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
