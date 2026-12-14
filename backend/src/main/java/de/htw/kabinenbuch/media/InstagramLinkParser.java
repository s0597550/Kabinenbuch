package de.htw.kabinenbuch.media;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Erkennt Links zu Instagram-Beiträgen und Reels: instagram.com/p/CODE, /reel/CODE, /reels/CODE, /tv/CODE.
 * Instagram-Inhalte werden nicht eingebettet, sondern als Link geöffnet.
 */
@ApplicationScoped
public class InstagramLinkParser implements MediaLinkParser {

    private static final Pattern CODE = Pattern.compile("^[A-Za-z0-9_-]{5,40}$");
    private static final Set<String> TYPES = Set.of("p", "reel", "reels", "tv");

    @Override
    public Optional<MediaLink> parse(String url) {
        return UrlParts.of(url)
                .filter(parts -> parts.host().equals("instagram.com"))
                .flatMap(InstagramLinkParser::normalize);
    }

    private static Optional<MediaLink> normalize(UrlParts parts) {
        String[] segments = parts.segments();
        // Auch Links mit Benutzername davor erlauben: instagram.com/name/reel/CODE
        for (int i = 0; i + 1 < segments.length; i++) {
            if (TYPES.contains(segments[i]) && CODE.matcher(segments[i + 1]).matches()) {
                String type = segments[i].equals("reels") ? "reel" : segments[i];
                String url = "https://www.instagram.com/" + type + "/" + segments[i + 1] + "/";
                return Optional.of(new MediaLink(url, Platform.INSTAGRAM, null));
            }
        }
        return Optional.empty();
    }
}
