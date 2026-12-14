package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.user.AppUser;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Datenbankzugriff auf Ordner (Persistenz-Komponente).
 */
@ApplicationScoped
public class FolderRepository implements PanacheRepository<Folder> {

    public List<Folder> listByOwner(AppUser owner) {
        return list("owner = ?1 order by lower(name)", owner);
    }

    /** Gibt es beim Nutzer schon einen anderen Ordner mit diesem Namen (Groß-/Kleinschreibung egal)? */
    public boolean nameTaken(AppUser owner, String name, Long exceptId) {
        if (exceptId == null) {
            return count("owner = ?1 and lower(name) = ?2", owner, name.toLowerCase()) > 0;
        }
        return count("owner = ?1 and lower(name) = ?2 and id <> ?3", owner, name.toLowerCase(), exceptId) > 0;
    }
}
