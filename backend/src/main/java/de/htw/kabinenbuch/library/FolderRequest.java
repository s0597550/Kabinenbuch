package de.htw.kabinenbuch.library;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Eingabe zum Anlegen oder Ändern eines Ordners.
 */
public record FolderRequest(
        @NotBlank(message = "Ordnername fehlt")
        @Size(max = 60, message = "Ordnername darf höchstens 60 Zeichen lang sein")
        String name,

        @Size(max = 500, message = "Beschreibung darf höchstens 500 Zeichen lang sein")
        String description
) {
}
