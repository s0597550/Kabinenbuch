package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.user.AppUser;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Datenbankzugriff auf Übungen (Persistenz-Komponente).
 */
@ApplicationScoped
public class ExerciseRepository implements PanacheRepository<Exercise> {

    public List<Exercise> listByFolder(Folder folder) {
        return list("folder = ?1 order by lower(title)", folder);
    }

    /** Anzahl Übungen je Ordner eines Nutzers: Ordner-ID → Anzahl. */
    public Map<Long, Long> countByFolder(AppUser owner) {
        List<Object[]> rows = getEntityManager()
                .createQuery("select e.folder.id, count(e) from Exercise e where e.owner = :owner group by e.folder.id",
                        Object[].class)
                .setParameter("owner", owner)
                .getResultList();
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : rows) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return counts;
    }

    /** Löscht alle Übungen eines Ordners (Material und Varianten löscht die Datenbank mit). */
    public long deleteByFolder(Folder folder) {
        return delete("folder", folder);
    }
}
