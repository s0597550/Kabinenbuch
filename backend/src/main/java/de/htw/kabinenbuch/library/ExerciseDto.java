package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.diagram.DiagramDto;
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
        DiagramDto diagram,
        DialogRef trainingDialog,
        Long ownerId,
        String ownerName,
        String ownerAvatarUrl,
        boolean own,
        int likeCount,
        int dislikeCount,
        int copyCount,
        Integer myRating,
        Long basedOnId,
        String basedOnTitle,
        String basedOnOwnerName,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

    /**
     * @param myRating       eigene Bewertung des Nutzers oder null
     * @param basedOnVisible darf der Nutzer das Original sehen? Nur dann werden Titel und Autor genannt.
     * @param diagram        bereits eingelesene Spielfeldskizze oder null
     * @param dialog         zugeordneter Trainingsdialog oder null
     */
    public static ExerciseDto from(Exercise e, AppUser viewer, Integer myRating, boolean basedOnVisible,
                                   DiagramDto diagram, DialogRef dialog) {
        boolean own = viewer != null && Objects.equals(viewer.id, e.owner.id);
        boolean showBasedOn = e.basedOn != null && basedOnVisible;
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
                diagram,
                dialog,
                e.owner.id,
                e.owner.displayName,
                e.owner.avatarUrl(),
                own,
                e.likeCount,
                e.dislikeCount,
                e.copyCount,
                myRating,
                showBasedOn ? e.basedOn.id : null,
                showBasedOn ? e.basedOn.title : null,
                showBasedOn ? e.basedOn.owner.displayName : null,
                e.createdAt,
                e.updatedAt);
    }
}
