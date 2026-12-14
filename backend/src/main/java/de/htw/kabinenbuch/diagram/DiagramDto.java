package de.htw.kabinenbuch.diagram;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Spielfeldskizze aus dem Übungsersteller.
 *
 * @param version  Formatversion (aktuell 1) – erlaubt spätere Erweiterungen
 * @param elements Spieler, Hütchen, Pfeile usw.
 */
public record DiagramDto(
        int version,

        @Valid
        @NotNull(message = "Skizze: Elementliste fehlt")
        @Size(max = DiagramValidator.MAX_ELEMENTS, message = "Skizze: höchstens " + DiagramValidator.MAX_ELEMENTS + " Elemente")
        List<@NotNull @Valid DiagramElement> elements
) {
}
