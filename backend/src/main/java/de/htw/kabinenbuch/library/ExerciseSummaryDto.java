package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.visibility.Visibility;

/**
 * Kurzfassung einer Übung für Listen.
 */
public record ExerciseSummaryDto(
        Long id,
        Long folderId,
        String title,
        Topic topic,
        AgeGroup ageGroup,
        int minPlayers,
        int maxPlayers,
        FieldSize fieldSize,
        Integer durationMinutes,
        Visibility visibility,
        int variantCount
) {

    public static ExerciseSummaryDto from(Exercise e) {
        return new ExerciseSummaryDto(e.id, e.folder.id, e.title, e.topic, e.ageGroup, e.minPlayers,
                e.maxPlayers, e.fieldSize, e.durationMinutes, e.visibility, e.variants.size());
    }
}
