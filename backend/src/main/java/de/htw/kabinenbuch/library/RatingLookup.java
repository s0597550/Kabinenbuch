package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.user.AppUser;

/**
 * Schnittstelle, über die die Übungsbibliothek die eigene Bewertung eines Nutzers erfährt.
 * Implementiert wird sie von der Community-Komponente – so hängt die Bibliothek nicht
 * von der Community ab (Abhängigkeitsumkehr).
 */
public interface RatingLookup {

    /** +1, -1 oder null, wenn der Nutzer die Übung (noch) nicht bewertet hat. */
    Integer ratingOf(AppUser user, Exercise exercise);
}
