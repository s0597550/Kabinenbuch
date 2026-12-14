package de.htw.kabinenbuch.planb;

import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.library.Variant;

/**
 * Eine Übung, die zur Situation passt.
 *
 * @param exercise      die passende Übung
 * @param variant       die passende Variante; null bei einem direkten Treffer
 * @param variantNumber 1-basierte Nummer der Variante; null bei einem direkten Treffer
 * @param fieldSize     tatsächlich benötigte Platzgröße (der Übung oder der Variante)
 */
public record Match(Exercise exercise, Variant variant, Integer variantNumber, FieldSize fieldSize) {

    public boolean direct() {
        return variant == null;
    }
}
