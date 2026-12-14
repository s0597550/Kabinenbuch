package de.htw.kabinenbuch.community;

import jakarta.validation.constraints.NotNull;

/**
 * Eingabe zum Übernehmen: in welchen eigenen Ordner soll die Kopie?
 */
public record CopyRequest(
        @NotNull(message = "Zielordner fehlt")
        Long folderId
) {
}
