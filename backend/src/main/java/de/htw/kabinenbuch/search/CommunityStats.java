package de.htw.kabinenbuch.search;

/**
 * Kennzahlen für die Startseite.
 *
 * @param publicExercises Anzahl öffentlicher Übungen
 * @param coaches         Anzahl Trainerinnen und Trainer, die mindestens eine Übung veröffentlicht haben
 */
public record CommunityStats(long publicExercises, long coaches) {
}
