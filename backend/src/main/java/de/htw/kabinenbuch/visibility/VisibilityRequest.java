package de.htw.kabinenbuch.visibility;

import jakarta.validation.constraints.NotNull;

/**
 * Eingabe zum Umschalten zwischen privat und öffentlich.
 */
public record VisibilityRequest(
        @NotNull(message = "Sichtbarkeit fehlt (PRIVATE oder PUBLIC)")
        Visibility visibility
) {
}
