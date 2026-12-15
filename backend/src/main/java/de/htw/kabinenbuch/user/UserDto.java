package de.htw.kabinenbuch.user;

/**
 * Öffentliche Sicht auf einen Nutzer – ohne Passwort-Hash.
 */
public record UserDto(Long id, String username, String displayName, String avatarUrl) {

    public static UserDto from(AppUser user) {
        return new UserDto(user.id, user.username, user.displayName, user.avatarUrl());
    }
}
