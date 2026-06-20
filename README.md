# Study Cards

Desktop-Anwendung zum Erstellen, Verwalten und Lernen mit digitalen Lernkarten.
Java 17, JavaFX, Maven, PostgreSQL.

## Funktionen

- Lernsets erstellen, umbenennen, löschen
- Karten erstellen, bearbeiten, löschen, einem Set zuordnen
- Lernmodus: Frage anzeigen → Antwort aufdecken → Bewertung gewusst/nicht gewusst
- Navigation zwischen Übersicht, Kartenverwaltung und Lernmodus

## Voraussetzungen

- Java 17 oder höher
- Maven
- PostgreSQL (lokal, Standardport 5432)

## Setup

1. PostgreSQL starten und Schema einspielen:

   ```bash
   psql -U postgres -d postgres -f sql/schema.sql
   ```

   Standard-Zugangsdaten im Code (`src/main/java/com/studycards/dao/DatabaseManager.java`):
   Host `localhost:5432`, Datenbank `postgres`, Benutzer `postgres`, Passwort ``.


2. Anwendung starten:

   ```bash
   mvn javafx:run
   ```

## Architektur

- `model` – Datenmodell (`Flashcard`, `FlashcardSet`)
- `dao` – Datenzugriff (`DatabaseManager`, `FlashcardDao`, `FlashcardSetDao`), reines JDBC
- `controller` – JavaFX-Controller pro Ansicht (`OverviewController`, `CardsController`, `LearnController`)
- `app` – Einstiegspunkt (`MainApp`), verwaltet Szenenwechsel zwischen den FXML-Views
- `resources/.../views` – FXML-Layouts (Übersicht, Kartenverwaltung, Lernmodus)

Saubere Trennung: Controller enthalten keine SQL-Logik, DAOs kennen keine UI-Klassen.

## Hinweis zur Nutzung von KI

Teile dieses Projekts wurden mit Unterstützung von Claude  erstellt:
Aufbau des Maven-Projekts (`pom.xml`), Strukturierung in model/dao/controller/app,
Implementierung der DAO-Klassen, der FXML-Views und der Controller-Logik für
Übersicht, Kartenverwaltung und Lernmodus. Die generierten Inhalte wurden
durchgesehen und angepasst.
