package de.htw.kabinenbuch.user;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

/**
 * Datenbankzugriff auf Nutzer (Persistenz-Komponente).
 */
@ApplicationScoped
public class UserRepository implements PanacheRepository<AppUser> {

    public Optional<AppUser> findByUsername(String username) {
        return find("lower(username)", username.toLowerCase()).firstResultOptional();
    }

    public boolean existsByUsername(String username) {
        return count("lower(username)", username.toLowerCase()) > 0;
    }
}
