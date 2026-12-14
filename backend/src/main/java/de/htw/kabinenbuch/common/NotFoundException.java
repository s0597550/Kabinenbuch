package de.htw.kabinenbuch.common;

/**
 * Gesuchtes Objekt existiert nicht oder ist für den Nutzer nicht sichtbar (HTTP 404).
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
