package de.htw.kabinenbuch.common;

/**
 * Fachlicher Konflikt, z. B. ein bereits vergebener Benutzername (HTTP 409).
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
