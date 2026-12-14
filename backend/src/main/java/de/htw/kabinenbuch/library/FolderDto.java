package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.visibility.Visibility;

import java.time.OffsetDateTime;

/**
 * Ausgabe eines Ordners inklusive Anzahl der enthaltenen Übungen.
 */
public record FolderDto(
        Long id,
        String name,
        String description,
        Visibility visibility,
        long exerciseCount,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

    public static FolderDto from(Folder folder, long exerciseCount) {
        return new FolderDto(folder.id, folder.name, folder.description, folder.visibility,
                exerciseCount, folder.createdAt, folder.updatedAt);
    }
}
