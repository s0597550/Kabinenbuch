package de.htw.kabinenbuch.library;

/**
 * Benötigte Platzgröße. Die Reihenfolge ist wichtig: VIERTEL &lt; HALB &lt; GANZ
 * (wird für Plan B verglichen).
 */
public enum FieldSize {
    VIERTEL,
    HALB,
    GANZ;

    /** true, wenn diese Platzgröße auf den verfügbaren Platz passt. */
    public boolean fitsInto(FieldSize available) {
        return this.ordinal() <= available.ordinal();
    }
}
