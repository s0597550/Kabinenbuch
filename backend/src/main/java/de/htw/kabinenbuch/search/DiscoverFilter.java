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
 * @param ownerId nur Übungen dieses Trainers (für die Profilseite)
 * @param trainingDialogId nur Übungen, die diesem DFB-Trainingsdialog zugeordnet sind
 */
public record DiscoverFilter(
        String text,
        Topic topic,
        AgeGroup ageGroup,
        Integer players,
        FieldSize field,
        boolean popular,
        Long ownerId,
        Long trainingDialogId
) {

    /** Alle öffentlichen Übungen eines Trainers, neueste zuerst. */
    public static DiscoverFilter byOwner(Long ownerId) {
        return new DiscoverFilter(null, null, null, null, null, false, ownerId, null);
    }

    /** Alle öffentlichen Übungen zu einem Trainingsdialog, beliebteste zuerst. */
    public static DiscoverFilter byTrainingDialog(Long dialogId) {
        return new DiscoverFilter(null, null, null, null, null, true, null, dialogId);
    }
}
