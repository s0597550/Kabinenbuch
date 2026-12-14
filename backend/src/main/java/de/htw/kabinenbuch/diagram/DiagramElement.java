package de.htw.kabinenbuch.diagram;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Ein Element der Spielfeldskizze. Koordinaten sind relativ zum Spielfeld in Prozent (0–100),
 * damit die Skizze auf jedem Bildschirm gleich aussieht.
 *
 * @param x2    Endpunkt X – nur bei Pfeilen
 * @param y2    Endpunkt Y – nur bei Pfeilen
 * @param label Beschriftung – Pflicht bei TEXT, optional bei Spielern (z. B. Rückennummer)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DiagramElement(
        @NotNull(message = "Skizze: Elementtyp fehlt")
        ElementType type,

        @NotNull(message = "Skizze: Position fehlt")
        @DecimalMin(value = "0", message = "Skizze: Element liegt außerhalb des Spielfelds")
        @DecimalMax(value = "100", message = "Skizze: Element liegt außerhalb des Spielfelds")
        Double x,

        @NotNull(message = "Skizze: Position fehlt")
        @DecimalMin(value = "0", message = "Skizze: Element liegt außerhalb des Spielfelds")
        @DecimalMax(value = "100", message = "Skizze: Element liegt außerhalb des Spielfelds")
        Double y,

        @DecimalMin(value = "0", message = "Skizze: Pfeil endet außerhalb des Spielfelds")
        @DecimalMax(value = "100", message = "Skizze: Pfeil endet außerhalb des Spielfelds")
        Double x2,

        @DecimalMin(value = "0", message = "Skizze: Pfeil endet außerhalb des Spielfelds")
        @DecimalMax(value = "100", message = "Skizze: Pfeil endet außerhalb des Spielfelds")
        Double y2,

        @Size(max = 30, message = "Skizze: Beschriftung darf höchstens 30 Zeichen lang sein")
        String label
) {

    @JsonIgnore
    @AssertTrue(message = "Skizze: Ein Pfeil braucht einen Endpunkt")
    public boolean isArrowComplete() {
        return type == null || !type.isArrow() || x2 != null && y2 != null;
    }

    @JsonIgnore
    @AssertTrue(message = "Skizze: Ein Textfeld braucht eine Beschriftung")
    public boolean isTextLabelled() {
        return type != ElementType.TEXT || label != null && !label.isBlank();
    }
}
