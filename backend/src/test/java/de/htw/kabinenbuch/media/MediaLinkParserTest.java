package de.htw.kabinenbuch.media;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit-Tests der Link-Erkennung – ohne Quarkus und ohne Datenbank.
 */
class MediaLinkParserTest {

    private final YouTubeLinkParser youtube = new YouTubeLinkParser();
    private final InstagramLinkParser instagram = new InstagramLinkParser();

    @ParameterizedTest
    @ValueSource(strings = {
        "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
        "https://youtube.com/watch?v=dQw4w9WgXcQ&t=42s",
        "https://m.youtube.com/watch?feature=share&v=dQw4w9WgXcQ",
        "https://youtu.be/dQw4w9WgXcQ",
        "https://youtu.be/dQw4w9WgXcQ?si=abc123",
        "https://www.youtube.com/shorts/dQw4w9WgXcQ",
        "https://www.youtube.com/embed/dQw4w9WgXcQ",
        "https://www.youtube.com/live/dQw4w9WgXcQ",
        "youtube.com/watch?v=dQw4w9WgXcQ",
        "  https://youtu.be/dQw4w9WgXcQ  "
    })
    void erkenntYouTubeVarianten(String url) {
        Optional<MediaLink> link = youtube.parse(url);
        assertTrue(link.isPresent(), url);
        assertEquals("dQw4w9WgXcQ", link.get().videoId);
        assertEquals(Platform.YOUTUBE, link.get().platform);
        assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ", link.get().url);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "https://www.youtube.com/",
        "https://www.youtube.com/watch?v=zuKurz",
        "https://www.youtube.com/@kanalname",
        "https://evil.com/watch?v=dQw4w9WgXcQ",
        "https://youtube.com.evil.com/watch?v=dQw4w9WgXcQ",
        "javascript:alert(1)",
        "ftp://youtu.be/dQw4w9WgXcQ",
        ""
    })
    void lehntUngueltigeYouTubeLinksAb(String url) {
        assertTrue(youtube.parse(url).isEmpty(), url);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "https://www.instagram.com/reel/C1a2B3c4D5e/",
        "https://instagram.com/reels/C1a2B3c4D5e",
        "https://www.instagram.com/hb_.coach/reel/C1a2B3c4D5e/?igsh=xyz",
        "instagram.com/reel/C1a2B3c4D5e"
    })
    void erkenntInstagramReels(String url) {
        Optional<MediaLink> link = instagram.parse(url);
        assertTrue(link.isPresent(), url);
        assertEquals(Platform.INSTAGRAM, link.get().platform);
        assertEquals("https://www.instagram.com/reel/C1a2B3c4D5e/", link.get().url);
        assertNull(link.get().videoId);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "https://www.instagram.com/p/Cabc123XYZ/",
        "https://www.instagram.com/tv/Cabc123XYZ"
    })
    void erkenntInstagramBeitraege(String url) {
        assertTrue(instagram.parse(url).isPresent(), url);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "https://www.instagram.com/hb_.coach/",
        "https://instagram.com.fake.de/reel/C1a2B3c4D5e",
        "https://www.tiktok.com/@x/video/123"
    })
    void lehntAndereInstagramLinksAb(String url) {
        assertTrue(instagram.parse(url).isEmpty(), url);
    }
}
