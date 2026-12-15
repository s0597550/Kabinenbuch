package de.htw.kabinenbuch.profile;

import de.htw.kabinenbuch.user.AppUser;

/**
 * Eigenes Profil für die Einstellungen (enthält auch den Benutzernamen).
 */
public record ProfileDto(
        Long id,
        String username,
        String displayName,
        String club,
        String coaching,
        String bio,
        String avatarUrl
) {

    public static ProfileDto from(AppUser u) {
        return new ProfileDto(u.id, u.username, u.displayName, u.club, u.coaching, u.bio, u.avatarUrl());
    }
}
