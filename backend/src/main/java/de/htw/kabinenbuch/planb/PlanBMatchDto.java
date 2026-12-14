package de.htw.kabinenbuch.planb;

import de.htw.kabinenbuch.library.AgeGroup;
import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.library.Topic;
import de.htw.kabinenbuch.library.VariantDto;

/**
 * Ein Plan-B-Treffer für das Frontend.
 *
 * @param matchType     DIRECT = passt wie geplant, VARIANT = passt mit der angegebenen Variante
 * @param neededField   Platzgröße, die mit dieser Lösung tatsächlich gebraucht wird
 * @param variant       die zu nutzende Variante (nur bei VARIANT)
 */
public record PlanBMatchDto(
        Long id,
        String title,
        Topic topic,
        AgeGroup ageGroup,
        int minPlayers,
        int maxPlayers,
        FieldSize fieldSize,
        Integer durationMinutes,
        String ownerName,
        boolean own,
        int likeCount,
        String matchType,
        FieldSize neededField,
        Integer variantNumber,
        VariantDto variant
) {

    public static PlanBMatchDto from(Match match, boolean own) {
        Exercise e = match.exercise();
        return new PlanBMatchDto(e.id, e.title, e.topic, e.ageGroup, e.minPlayers, e.maxPlayers, e.fieldSize,
                e.durationMinutes, e.owner.displayName, own, e.likeCount,
                match.direct() ? "DIRECT" : "VARIANT",
                match.fieldSize(),
                match.variantNumber(),
                match.variant() == null ? null : VariantDto.from(match.variant()));
    }
}
