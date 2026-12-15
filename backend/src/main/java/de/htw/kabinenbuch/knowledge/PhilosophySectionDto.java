package de.htw.kabinenbuch.knowledge;

/**
 * Abschnitt der Seite „Spielphilosophie“.
 */
public record PhilosophySectionDto(Long id, int position, String title, String body, String sourceUrl) {

    public static PhilosophySectionDto from(PhilosophySection s) {
        return new PhilosophySectionDto(s.id, s.position, s.title, s.body, s.sourceUrl);
    }
}
