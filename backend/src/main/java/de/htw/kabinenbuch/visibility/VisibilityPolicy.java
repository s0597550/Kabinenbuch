package de.htw.kabinenbuch.visibility;

import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.Folder;
import de.htw.kabinenbuch.user.AppUser;

/**
 * Schnittstelle der Sichtbarkeits-Komponente: Wer darf welche Ordner und Übungen sehen
 * oder bearbeiten? Alle anderen Komponenten fragen ausschließlich hier nach.
 * <p>
 * {@code viewer} ist {@code null}, wenn niemand angemeldet ist.
 */
public interface VisibilityPolicy {

    boolean canView(AppUser viewer, Folder folder);

    boolean canView(AppUser viewer, Exercise exercise);

    boolean canEdit(AppUser viewer, Folder folder);

    boolean canEdit(AppUser viewer, Exercise exercise);
}
