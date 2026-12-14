package de.htw.kabinenbuch.search;

import de.htw.kabinenbuch.library.AgeGroup;
import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.library.Topic;
import de.htw.kabinenbuch.media.Platform;

import java.time.OffsetDateTime;

/**
 * Öffentliche Übung als Karte auf der Startseite.
 */
public record PublicExerciseDto(
        Long id,
        String title,
        Topic topic,
        AgeGroup ageGroup,
        int minPlayers,
        int maxPlayers,
        FieldSize fieldSize,
        Integer durationMinutes,
        int variantCount,
        boolean hasVideo,
        boolean hasDiagram,
        String ownerName,
        int likeCount,
        int dislikeCount,
        int copyCount,
        OffsetDateTime createdAt
) {

    public static PublicExerciseDto from(Exercise e) {
        boolean hasVideo = e.mediaLinks.stream().anyMatch(l -> l.platform == Platform.YOUTUBE);
        return new PublicExerciseDto(e.id, e.title, e.topic, e.ageGroup, e.minPlayers, e.maxPlayers,
                e.fieldSize, e.durationMinutes, e.variants.size(), hasVideo, e.diagramJson != null, e.owner.displayName,
                e.likeCount, e.dislikeCount, e.copyCount, e.createdAt);
    }
}
