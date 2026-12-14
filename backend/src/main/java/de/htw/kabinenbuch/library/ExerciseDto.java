package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.media.MediaLinkDto;
import de.htw.kabinenbuch.user.AppUser;
import de.htw.kabinenbuch.visibility.Visibility;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Vollständige Ausgabe einer Übung.
 *
 * @param own true, wenn die Übung dem anfragenden Nutzer gehört (Frontend zeigt dann „Bearbeiten“)
 */
public record ExerciseDto(
        Long id,
        Long folderId,
        String folderName,
        String title,
        String description,
        Topic topic,
        AgeGroup ageGroup,
        int minPlayers,
        int maxPlayers,
        FieldSize fieldSize,
        Integer durationMinutes,
        Visibility visibility,
        List<MaterialDto> materials,
        List<VariantDto> variants,
        List<MediaLinkDto> mediaLinks,
        String ownerName,
        boolean own,
        Long basedOnId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

    public static ExerciseDto from(Exercise e, AppUser viewer) {
        boolean own = viewer != null && Objects.equals(viewer.id, e.owner.id);
        return new ExerciseDto(
                e.id,
                e.folder.id,
                e.folder.name,
                e.title,
                e.description,
                e.topic,
                e.ageGroup,
                e.minPlayers,
                e.maxPlayers,
                e.fieldSize,
                e.durationMinutes,
                e.visibility,
                e.materials.stream().map(MaterialDto::from).toList(),
                e.variants.stream().map(VariantDto::from).toList(),
                e.mediaLinks.stream().map(MediaLinkDto::from).toList(),
                e.owner.displayName,
                own,
                e.basedOn == null ? null : e.basedOn.id,
                e.createdAt,
                e.updatedAt);
    }
}
