package de.htw.kabinenbuch.media;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Geprüfter Link zu einem Video oder Beitrag. Gespeichert wird nur die Adresse –
 * Videos werden nie heruntergeladen oder auf dem Server abgelegt.
 */
@Embeddable
public class MediaLink {

    @Column(name = "url", nullable = false, length = 500)
    public String url;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform", nullable = false, length = 20)
    public Platform platform;

    /** Video-ID für die YouTube-Einbettung; null bei Instagram. */
    @Column(name = "video_id", length = 20)
    public String videoId;

    public MediaLink() {
    }

    public MediaLink(String url, Platform platform, String videoId) {
        this.url = url;
        this.platform = platform;
        this.videoId = videoId;
    }
}
