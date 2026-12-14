package de.htw.kabinenbuch.visibility;

import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.Folder;
import de.htw.kabinenbuch.user.AppUser;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Objects;

/**
 * Standard-Sichtbarkeitsregel von Kabinenbuch:
 * <ul>
 *     <li>Die Besitzerin oder der Besitzer sieht und bearbeitet alles Eigene.</li>
 *     <li>Alle anderen sehen nur, was öffentlich ist. Eine Übung ist öffentlich,
 *         wenn sie selbst oder ihr Ordner öffentlich ist.</li>
 *     <li>Bearbeiten darf ausschließlich die Besitzerin oder der Besitzer.</li>
 * </ul>
 */
@ApplicationScoped
public class OwnerOrPublicPolicy implements VisibilityPolicy {

    @Override
    public boolean canView(AppUser viewer, Folder folder) {
        return isOwner(viewer, folder.owner) || folder.visibility == Visibility.PUBLIC;
    }

    @Override
    public boolean canView(AppUser viewer, Exercise exercise) {
        return isOwner(viewer, exercise.owner)
                || exercise.visibility == Visibility.PUBLIC
                || exercise.folder.visibility == Visibility.PUBLIC;
    }

    @Override
    public boolean canEdit(AppUser viewer, Folder folder) {
        return isOwner(viewer, folder.owner);
    }

    @Override
    public boolean canEdit(AppUser viewer, Exercise exercise) {
        return isOwner(viewer, exercise.owner);
    }

    private static boolean isOwner(AppUser viewer, AppUser owner) {
        return viewer != null && owner != null && Objects.equals(viewer.id, owner.id);
    }
}
