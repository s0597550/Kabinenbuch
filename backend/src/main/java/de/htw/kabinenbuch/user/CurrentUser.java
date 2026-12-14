package de.htw.kabinenbuch.user;

import io.quarkus.security.UnauthorizedException;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import java.util.Optional;

/**
 * Liefert den Nutzer der aktuellen HTTP-Anfrage (einmal pro Anfrage aus der Datenbank geladen).
 */
@RequestScoped
public class CurrentUser {

    @Inject
    SecurityIdentity identity;

    @Inject
    UserRepository users;

    private AppUser cached;

    /** Angemeldeter Nutzer oder leer, wenn niemand angemeldet ist. */
    public Optional<AppUser> find() {
        if (cached == null && !identity.isAnonymous()) {
            cached = users.findByUsername(identity.getPrincipal().getName()).orElse(null);
        }
        return Optional.ofNullable(cached);
    }

    /** Angemeldeter Nutzer; wirft 401, wenn niemand angemeldet ist. */
    public AppUser get() {
        return find().orElseThrow(UnauthorizedException::new);
    }
}
