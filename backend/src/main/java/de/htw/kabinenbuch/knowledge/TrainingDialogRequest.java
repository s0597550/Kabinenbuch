package de.htw.kabinenbuch.knowledge;

import de.htw.kabinenbuch.library.Topic;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Eingabe der Admins zum Anlegen oder Ändern eines Trainingsdialogs.
 */
public record TrainingDialogRequest(
        @Min(value = 1, message = "Nummer muss mindestens 1 sein")
        @Max(value = 999, message = "Nummer ist zu groß")
        int number,

        @NotBlank(message = "Titel fehlt")
        @Size(max = 150, message = "Titel darf höchstens 150 Zeichen lang sein")
        String title,

        LocalDate heldOn,

        @Size(max = 40, message = "Zeitraum darf höchstens 40 Zeichen lang sein")
        String period,

        @NotBlank(message = "Zusammenfassung fehlt")
        @Size(max = 2000, message = "Zusammenfassung darf höchstens 2000 Zeichen lang sein")
        String summary,

        @Size(max = 2000, message = "Kernideen dürfen höchstens 2000 Zeichen lang sein")
        String keyPoints,

        Topic topic,

        @Size(max = 80, message = "Zielgruppe darf höchstens 80 Zeichen lang sein")
        String audience,

        @Size(max = 500, message = "Link ist zu lang")
        @Pattern(regexp = "^(https://\\S+)?$", message = "Quelle muss ein https-Link sein")
        String sourceUrl
) {
}
