package de.htw.kabinenbuch.planb;

import de.htw.kabinenbuch.library.Exercise;

import java.util.List;

/**
 * Schnittstelle der Plan-B-Komponente: Welche Übungen passen zur aktuellen Lage?
 * <p>
 * Die Standard-Implementierung arbeitet regelbasiert und nachvollziehbar
 * ({@link RuleBasedMatchingStrategy}). Eine spätere Implementierung (z. B. mit KI)
 * kann über CDI ausgetauscht werden, ohne Aufrufer zu ändern.
 */
public interface MatchingStrategy {

    /**
     * @param situation  die Lage am Platz
     * @param candidates vorab nach Sichtbarkeit gefilterte Übungen
     * @return passende Übungen, noch unsortiert
     */
    List<Match> match(Situation situation, List<Exercise> candidates);
}
