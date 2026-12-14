package de.htw.kabinenbuch.media;

/**
 * Ausgabe eines Medien-Links.
 */
public record MediaLinkDto(String url, Platform platform, String videoId) {

    public static MediaLinkDto from(MediaLink link) {
        return new MediaLinkDto(link.url, link.platform, link.videoId);
    }
}
