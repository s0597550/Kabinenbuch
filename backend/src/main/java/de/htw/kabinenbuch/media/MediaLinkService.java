package de.htw.kabinenbuch.media;

import de.htw.kabinenbuch.common.BadRequestException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Medien-Link-Komponente: prüft eingegebene Adressen mit allen verfügbaren
 * {@link MediaLinkParser}-Implementierungen (per CDI eingesammelt).
 */
@ApplicationScoped
public class MediaLinkService {

    @Inject
    Instance<MediaLinkParser> parsers;

    /** Erkennt eine Adresse oder liefert leer, wenn keine Plattform passt. */
    public Optional<MediaLink> parse(String url) {
        for (MediaLinkParser parser : parsers) {
            Optional<MediaLink> link = parser.parse(url);
            if (link.isPresent()) {
                return link;
            }
        }
        return Optional.empty();
    }

    /**
     * Prüft alle Adressen; doppelte Links werden nur einmal übernommen.
     *
     * @throws BadRequestException mit Hinweis auf die erste ungültige Adresse
     */
    public List<MediaLink> parseAll(List<String> urls) {
        Map<String, MediaLink> unique = new LinkedHashMap<>();
        for (String url : urls) {
            if (url == null || url.isBlank()) {
                continue;
            }
            MediaLink link = parse(url).orElseThrow(() -> new BadRequestException(
                    "Kein gültiger YouTube- oder Instagram-Link: " + shorten(url)));
            unique.putIfAbsent(link.url, link);
        }
        return new ArrayList<>(unique.values());
    }

    private static String shorten(String url) {
        String trimmed = url.trim();
        return trimmed.length() > 60 ? trimmed.substring(0, 57) + "…" : trimmed;
    }
}
