package de.htw.kabinenbuch.user;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Legt fest, wer Administrator ist: alle Benutzernamen aus {@code kabinenbuch.admin-users}
 * (im Betrieb die Umgebungsvariable ADMIN_USERS, z. B. „batu,alex“). Admins pflegen den Bereich „DFB-Wissen“.
 */
@ApplicationScoped
public class AdminPolicy {

    private final Set<String> admins;

    public AdminPolicy(@ConfigProperty(name = "kabinenbuch.admin-users") Optional<String> adminUsers) {
        this.admins = Arrays.stream(adminUsers.orElse("").split(","))
                .map(s -> s.trim().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean isAdmin(String username) {
        return username != null && admins.contains(username.toLowerCase(Locale.ROOT));
    }

    /** Rolle, die ein Nutzer mit diesem Benutzernamen bekommt. */
    public String roleFor(String username) {
        return isAdmin(username) ? AppUser.ROLE_ADMIN : AppUser.ROLE_USER;
    }
}
