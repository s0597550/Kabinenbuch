package de.htw.kabinenbuch.profile;

import de.htw.kabinenbuch.search.PublicExerciseDto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Öffentliche Profilseite eines Trainers – ohne Benutzernamen und ohne private Übungen.
 *
 * @param exercises   die öffentlichen Übungen dieses Trainers (neueste zuerst)
 * @param totalLikes  Summe der Daumen hoch auf seine öffentlichen Übungen
 */
public record CoachProfileDto(
        Long id,
        String displayName,
        String club,
        String coaching,
        String bio,
        String avatarUrl,
        OffsetDateTime memberSince,
        long publicExerciseCount,
        long totalLikes,
        List<PublicExerciseDto> exercises
) {
}
