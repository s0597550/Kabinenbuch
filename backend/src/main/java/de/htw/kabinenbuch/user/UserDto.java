package de.htw.kabinenbuch.user;

/**
 * Öffentliche Sicht auf einen Nutzer – ohne Passwort-Hash.
 */
/**
 * @param admin true, wenn der Nutzer den Bereich „DFB-Wissen“ bearbeiten darf
 */
public record UserDto(Long id, String username, String displayName, String avatarUrl, boolean admin) {

    public static UserDto from(AppUser user) {
        return new UserDto(user.id, user.username, user.displayName, user.avatarUrl(), user.isAdmin());
    }
}
