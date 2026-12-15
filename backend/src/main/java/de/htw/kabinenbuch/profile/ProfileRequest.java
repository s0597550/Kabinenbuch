package de.htw.kabinenbuch.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Änderbare Profilangaben aus den Einstellungen.
 *
 * @param club     Verein oder Ort
 * @param coaching wen man trainiert
 * @param bio      freier Text über sich
 */
public record ProfileRequest(
        @NotBlank(message = "Anzeigename fehlt")
        @Size(max = 60, message = "Anzeigename darf höchstens 60 Zeichen lang sein")
        String displayName,

        @Size(max = 80, message = "Verein / Ort darf höchstens 80 Zeichen lang sein")
        String club,

        @Size(max = 120, message = "„Ich trainiere“ darf höchstens 120 Zeichen lang sein")
        String coaching,

        @Size(max = 500, message = "Über mich darf höchstens 500 Zeichen lang sein")
        String bio
) {
}
