package de.htw.kabinenbuch.planb;

import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.library.MaterialType;
import de.htw.kabinenbuch.library.Topic;

import java.util.Map;

/**
 * Die aktuelle Lage am Platz, z. B. „Passspiel, 9 Spieler, Viertelplatz, 6 Hütchen“.
 *
 * @param players   Anzahl der anwesenden Spieler (Pflicht)
 * @param topic     gewünschtes Thema; null = egal
 * @param field     verfügbarer Platz; null = egal
 * @param materials verfügbares Material; null = nicht prüfen. Fehlt eine Materialart, zählt sie als 0.
 */
public record Situation(
        int players,
        Topic topic,
        FieldSize field,
        Map<MaterialType, Integer> materials
) {
}
