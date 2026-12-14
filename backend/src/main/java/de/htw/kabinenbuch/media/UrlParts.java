package de.htw.kabinenbuch.media;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Optional;

/**
 * Zerlegt eine Adresse sicher in Host, Pfad und Query. Nur http/https wird akzeptiert.
 */
record UrlParts(String host, String path, String query) {

    static Optional<UrlParts> of(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        String value = raw.trim();
        if (!value.matches("(?i)^https?://.*")) {
            value = "https://" + value;
        }
        try {
            URI uri = new URI(value);
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            if (!scheme.equals("http") && !scheme.equals("https") || uri.getHost() == null) {
                return Optional.empty();
            }
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            if (host.startsWith("www.")) {
                host = host.substring(4);
            } else if (host.startsWith("m.")) {
                host = host.substring(2);
            }
            String path = uri.getPath() == null ? "" : uri.getPath();
            String query = uri.getRawQuery() == null ? "" : uri.getRawQuery();
            return Optional.of(new UrlParts(host, path, query));
        } catch (URISyntaxException e) {
            return Optional.empty();
        }
    }

    /** Wert eines Query-Parameters, z. B. v aus ?v=abc. */
    Optional<String> param(String name) {
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && pair.substring(0, eq).equals(name)) {
                return Optional.of(pair.substring(eq + 1));
            }
        }
        return Optional.empty();
    }

    /** Pfadsegmente ohne leere Einträge, z. B. /shorts/abc → [shorts, abc]. */
    String[] segments() {
        return path.replaceAll("^/+|/+$", "").split("/+");
    }
}
