package com.studycards.model;

/**
 * Repräsentiert eine einzelne Lernkarte mit einer Frage und einer Antwort.
 * Jede Karte gehört zu genau einem {@link FlashcardSet}.
 */
public class Flashcard {

    private int id;
    private int setId;
    private String question;
    private String answer;

    /**
     * Erstellt eine neue Lernkarte, die noch nicht in der Datenbank existiert (id = 0).
     *
     * @param setId    ID des Lernsets, zu dem diese Karte gehört
     * @param question Fragetext
     * @param answer   Antworttext
     */
    public Flashcard(int setId, String question, String answer) {
        this(0, setId, question, answer);
    }

    /**
     * Erstellt eine Lernkarte mit bekannter ID (z.B. beim Laden aus der Datenbank).
     *
     * @param id       Primärschlüssel der Karte
     * @param setId    ID des zugehörigen Lernsets
     * @param question Fragetext
     * @param answer   Antworttext
     */
    public Flashcard(int id, int setId, String question, String answer) {
        this.id = id;
        this.setId = setId;
        this.question = question;
        this.answer = answer;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSetId() {
        return setId;
    }

    public void setSetId(int setId) {
        this.setId = setId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    @Override
    public String toString() {
        return question;
    }
}
