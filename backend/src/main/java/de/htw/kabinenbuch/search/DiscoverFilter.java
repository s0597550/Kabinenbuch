package de.htw.kabinenbuch.search;

import de.htw.kabinenbuch.library.AgeGroup;
import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.library.Topic;

/**
 * Filter der Startseite. Alle Felder sind optional (null = egal).
 *
 * @param text    Suchtext im Titel
 * @param players Spielerzahl, die passen muss – direkt oder über eine Variante
 * @param field   verfügbarer Platz; gefunden werden Übungen, die höchstens so viel Platz brauchen
 * @param popular true = nach Beliebtheit sortieren, sonst die neuesten zuerst
 */
public record DiscoverFilter(
        String text,
        Topic topic,
        AgeGroup ageGroup,
        Integer players,
        FieldSize field,
        boolean popular
) {
}
