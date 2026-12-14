package de.htw.kabinenbuch.community;

import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.RatingLookup;
import de.htw.kabinenbuch.user.AppUser;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

/**
 * Datenbankzugriff auf Bewertungen; liefert der Übungsbibliothek die eigene Bewertung.
 */
@ApplicationScoped
public class RatingRepository implements PanacheRepository<Rating>, RatingLookup {

    public Optional<Rating> findBy(AppUser user, Exercise exercise) {
        return find("user = ?1 and exercise = ?2", user, exercise).firstResultOptional();
    }

    public int countValue(Exercise exercise, int value) {
        return (int) count("exercise = ?1 and value = ?2", exercise, (short) value);
    }

    @Override
    public Integer ratingOf(AppUser user, Exercise exercise) {
        return findBy(user, exercise).map(r -> (int) r.value).orElse(null);
    }
}
