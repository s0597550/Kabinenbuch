package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.common.ConflictException;
import de.htw.kabinenbuch.common.NotFoundException;
import de.htw.kabinenbuch.user.AppUser;
import de.htw.kabinenbuch.visibility.Visibility;
import de.htw.kabinenbuch.visibility.VisibilityPolicy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Fachlogik für Ordner (Komponente Übungsbibliothek).
 * Nicht sichtbare oder fremde Ordner werden wie nicht vorhandene behandelt (404),
 * damit private Inhalte nicht einmal ihre Existenz preisgeben.
 */
@ApplicationScoped
public class FolderService {

    @Inject
    FolderRepository folders;

    @Inject
    ExerciseRepository exercises;

    @Inject
    VisibilityPolicy visibility;

    public List<FolderDto> listOwn(AppUser user) {
        Map<Long, Long> counts = exercises.countByFolder(user);
        return folders.listByOwner(user).stream()
                .map(f -> FolderDto.from(f, counts.getOrDefault(f.id, 0L)))
                .toList();
    }

    public FolderDto get(AppUser viewer, long id) {
        Folder folder = findVisible(viewer, id);
        return FolderDto.from(folder, exercises.count("folder", folder));
    }

    @Transactional
    public FolderDto create(AppUser user, FolderRequest request) {
        String name = request.name().trim();
        if (folders.nameTaken(user, name, null)) {
            throw new ConflictException("Du hast schon einen Ordner mit diesem Namen");
        }
        Folder folder = new Folder();
        folder.owner = user;
        folder.name = name;
        folder.description = blankToNull(request.description());
        folders.persist(folder);
        return FolderDto.from(folder, 0);
    }

    @Transactional
    public FolderDto update(AppUser user, long id, FolderRequest request) {
        Folder folder = findEditable(user, id);
        String name = request.name().trim();
        if (folders.nameTaken(user, name, folder.id)) {
            throw new ConflictException("Du hast schon einen Ordner mit diesem Namen");
        }
        folder.name = name;
        folder.description = blankToNull(request.description());
        folders.flush();
        return FolderDto.from(folder, exercises.count("folder", folder));
    }

    /** Ordner veröffentlichen oder wieder privat machen (gilt für alle Übungen darin). */
    @Transactional
    public FolderDto setVisibility(AppUser user, long id, Visibility visibility) {
        Folder folder = findEditable(user, id);
        folder.visibility = visibility;
        folders.flush();
        return FolderDto.from(folder, exercises.count("folder", folder));
    }

    /** Löscht den Ordner samt aller enthaltenen Übungen. */
    @Transactional
    public void delete(AppUser user, long id) {
        Folder folder = findEditable(user, id);
        exercises.deleteByFolder(folder);
        folders.delete(folder);
    }

    /** Ordner, den der Nutzer sehen darf – sonst 404. */
    public Folder findVisible(AppUser viewer, long id) {
        return folders.findByIdOptional(id)
                .filter(f -> visibility.canView(viewer, f))
                .orElseThrow(() -> new NotFoundException("Ordner nicht gefunden"));
    }

    /** Ordner, den der Nutzer bearbeiten darf – sonst 404. */
    public Folder findEditable(AppUser user, long id) {
        return folders.findByIdOptional(id)
                .filter(f -> visibility.canEdit(user, f))
                .orElseThrow(() -> new NotFoundException("Ordner nicht gefunden"));
    }

    static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
