package de.htw.kabinenbuch.community;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

/**
 * Eingabe zum Bewerten: +1 (Daumen hoch) oder -1 (Daumen runter).
 */
public record RateRequest(
        @NotNull(message = "Bewertung fehlt (1 oder -1)")
        Integer value
) {

    @JsonIgnore
    @AssertTrue(message = "Bewertung muss 1 (Daumen hoch) oder -1 (Daumen runter) sein")
    public boolean isValueValid() {
        return value == null || value == 1 || value == -1;
    }
}
