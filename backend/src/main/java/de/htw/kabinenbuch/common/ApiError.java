package de.htw.kabinenbuch.common;

/**
 * Einheitliche Fehlerantwort der REST-API.
 */
public record ApiError(int status, String message) {
}
