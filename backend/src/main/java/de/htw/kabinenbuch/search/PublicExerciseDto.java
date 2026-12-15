package de.htw.kabinenbuch.search;

import de.htw.kabinenbuch.diagram.DiagramDto;
import de.htw.kabinenbuch.library.AgeGroup;
import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.library.Topic;
import de.htw.kabinenbuch.media.Platform;

import java.time.OffsetDateTime;

/**
 * Öffentliche Übung als Karte auf der Startseite.
 *
 * @param teaser  Anfang der Beschreibung (höchstens {@value #TEASER_LENGTH} Zeichen) für die Karte
 * @param diagram Spielfeldskizze als Vorschaubild auf der Karte; null = keine Skizze
 */
public record PublicExerciseDto(
        Long id,
        String title,
        String teaser,
        Topic topic,
        AgeGroup ageGroup,
        int minPlayers,
        int maxPlayers,
        FieldSize fieldSize,
        Integer durationMinutes,
        int variantCount,
        boolean hasVideo,
        boolean hasDiagram,
        Long ownerId,
        String ownerName,
        String ownerAvatarUrl,
        int likeCount,
        int dislikeCount,
        int copyCount,
        OffsetDateTime createdAt,
        DiagramDto diagram
) {

    public static final int TEASER_LENGTH = 140;

    public static PublicExerciseDto from(Exercise e, DiagramDto diagram) {
        boolean hasVideo = e.mediaLinks.stream().anyMatch(l -> l.platform == Platform.YOUTUBE);
        return new PublicExerciseDto(e.id, e.title, teaser(e.description), e.topic, e.ageGroup, e.minPlayers, e.maxPlayers,
                e.fieldSize, e.durationMinutes, e.variants.size(), hasVideo, e.diagramJson != null,
                e.owner.id, e.owner.displayName, e.owner.avatarUrl(),
                e.likeCount, e.dislikeCount, e.copyCount, e.createdAt, diagram);
    }

    /** Kürzt die Beschreibung auf eine Zeile für die Karte, an einer Wortgrenze mit „…“. */
    static String teaser(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        String text = description.strip().replaceAll("\\s+", " ");
        if (text.length() <= TEASER_LENGTH) {
            return text;
        }
        int cut = text.lastIndexOf(' ', TEASER_LENGTH - 1);
        return text.substring(0, cut > TEASER_LENGTH / 2 ? cut : TEASER_LENGTH - 1) + "…";
    }
}
