package de.htw.kabinenbuch.knowledge;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Eingabe der Admins für einen Abschnitt der Spielphilosophie.
 */
public record PhilosophySectionRequest(
        @Min(value = 0, message = "Position darf nicht negativ sein")
        @Max(value = 999, message = "Position ist zu groß")
        int position,

        @NotBlank(message = "Überschrift fehlt")
        @Size(max = 120, message = "Überschrift darf höchstens 120 Zeichen lang sein")
        String title,

        @NotBlank(message = "Text fehlt")
        @Size(max = 4000, message = "Text darf höchstens 4000 Zeichen lang sein")
        String body,

        @Size(max = 500, message = "Link ist zu lang")
        @Pattern(regexp = "^(https://\\S+)?$", message = "Quelle muss ein https-Link sein")
        String sourceUrl
) {
}
