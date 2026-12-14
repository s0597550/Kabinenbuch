package de.htw.kabinenbuch.search;

import java.util.List;

/**
 * Eine Seite mit Suchergebnissen.
 */
public record DiscoverPage(List<PublicExerciseDto> items, long total, int page, int size) {
}
