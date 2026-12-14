package de.htw.kabinenbuch.community;

/**
 * Bewertungsstand einer Übung nach einer Änderung.
 */
public record RatingSummary(int likeCount, int dislikeCount, Integer myRating) {
}
