package de.htw.kabinenbuch.media;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Erkennt YouTube-Links und extrahiert die Video-ID.
 * Unterstützt: youtube.com/watch?v=ID, youtu.be/ID, youtube.com/shorts/ID,
 * youtube.com/embed/ID, youtube.com/live/ID (auch m. und www.).
 */
@ApplicationScoped
public class YouTubeLinkParser implements MediaLinkParser {

    private static final Pattern VIDEO_ID = Pattern.compile("^[A-Za-z0-9_-]{11}$");
    private static final Set<String> PATH_PREFIXES = Set.of("shorts", "embed", "live", "v");

    @Override
    public Optional<MediaLink> parse(String url) {
        return UrlParts.of(url).flatMap(YouTubeLinkParser::videoId).map(YouTubeLinkParser::toLink);
    }

    private static Optional<String> videoId(UrlParts parts) {
        String[] segments = parts.segments();
        String candidate = null;
        switch (parts.host()) {
            case "youtu.be" -> candidate = segments.length >= 1 ? segments[0] : null;
            case "youtube.com", "youtube-nocookie.com", "music.youtube.com" -> {
                if (segments.length >= 1 && segments[0].equals("watch")) {
                    candidate = parts.param("v").orElse(null);
                } else if (segments.length >= 2 && PATH_PREFIXES.contains(segments[0])) {
                    candidate = segments[1];
                }
            }
            default -> candidate = null;
        }
        return Optional.ofNullable(candidate).filter(id -> VIDEO_ID.matcher(id).matches());
    }

    private static MediaLink toLink(String videoId) {
        return new MediaLink("https://www.youtube.com/watch?v=" + videoId, Platform.YOUTUBE, videoId);
    }
}
