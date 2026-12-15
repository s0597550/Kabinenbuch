package de.htw.kabinenbuch.user;

import de.htw.kabinenbuch.common.ConflictException;
import de.htw.kabinenbuch.common.NotFoundException;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/**
 * Fachlogik der Komponente „Benutzer &amp; Anmeldung“.
 */
@ApplicationScoped
public class UserService {

    @Inject
    UserRepository users;

    @Inject
    AdminPolicy adminPolicy;

    /**
     * Legt einen neuen Nutzer an. Das Passwort wird nur als BCrypt-Hash gespeichert.
     *
     * @throws ConflictException wenn der Benutzername schon vergeben ist
     */
    @Transactional
    public AppUser register(RegisterRequest request) {
        String username = request.username().trim();
        if (users.existsByUsername(username)) {
            throw new ConflictException("Benutzername ist bereits vergeben");
        }
        AppUser user = new AppUser();
        user.username = username;
        user.displayName = request.displayName().trim();
        user.passwordHash = BcryptUtil.bcryptHash(request.password());
        user.role = adminPolicy.roleFor(username);
        users.persist(user);
        return user;
    }

    public AppUser getByUsername(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Nutzer nicht gefunden"));
    }
}
