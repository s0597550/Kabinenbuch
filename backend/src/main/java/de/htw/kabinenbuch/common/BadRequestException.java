package de.htw.kabinenbuch.common;

/**
 * Fachlich ungültige Eingabe, die nicht per Bean Validation geprüft werden kann (HTTP 400).
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
