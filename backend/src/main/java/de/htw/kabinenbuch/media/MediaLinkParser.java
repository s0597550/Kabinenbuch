package de.htw.kabinenbuch.media;

import java.util.Optional;

/**
 * Schnittstelle der Medien-Link-Komponente: erkennt Links einer bestimmten Plattform.
 * Neue Plattformen (z. B. Vimeo) lassen sich als weitere Implementierung ergänzen,
 * ohne den restlichen Code zu ändern.
 */
public interface MediaLinkParser {

    /**
     * Prüft die Adresse.
     *
     * @return den normalisierten Link, wenn die Adresse zu dieser Plattform gehört, sonst leer
     */
    Optional<MediaLink> parse(String url);
}
