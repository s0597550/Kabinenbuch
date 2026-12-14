package de.htw.kabinenbuch.info;

/**
 * Antwort des Info-Endpunkts: Name, Version und Status der Anwendung.
 */
public record AppInfo(String name, String version, String status) {
}
