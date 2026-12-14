package de.htw.kabinenbuch.planb;

import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.library.Material;
import de.htw.kabinenbuch.library.Variant;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Regelbasiertes Matching für Plan B:
 * <ol>
 *     <li><b>Thema:</b> Ist ein Thema angegeben, muss es übereinstimmen.</li>
 *     <li><b>Spielerzahl:</b> liegt sie im Bereich der Übung → direkter Treffer.
 *         Sonst wird die erste Variante gesucht, deren Bereich passt → Treffer mit Variante.</li>
 *     <li><b>Platz:</b> Die benötigte Platzgröße (der Übung bzw. der Variante) darf den
 *         verfügbaren Platz nicht überschreiten (Viertel &lt; Halb &lt; Ganz).</li>
 *     <li><b>Material:</b> Ist Material angegeben, muss jede Anforderung der Übung gedeckt sein.</li>
 * </ol>
 */
@ApplicationScoped
public class RuleBasedMatchingStrategy implements MatchingStrategy {

    @Override
    public List<Match> match(Situation situation, List<Exercise> candidates) {
        List<Match> matches = new ArrayList<>();
        for (Exercise exercise : candidates) {
            if (topicFits(situation, exercise) && materialFits(situation, exercise)) {
                findMatch(situation, exercise).ifPresent(matches::add);
            }
        }
        return matches;
    }

    /** Direkter Treffer hat Vorrang; sonst die erste passende Variante. */
    static Optional<Match> findMatch(Situation situation, Exercise exercise) {
        int n = situation.players();
        if (exercise.minPlayers <= n && n <= exercise.maxPlayers && fieldFits(situation, exercise.fieldSize)) {
            return Optional.of(new Match(exercise, null, null, exercise.fieldSize));
        }
        for (int i = 0; i < exercise.variants.size(); i++) {
            Variant variant = exercise.variants.get(i);
            FieldSize needed = variant.fieldSize != null ? variant.fieldSize : exercise.fieldSize;
            if (variant.minPlayers <= n && n <= variant.maxPlayers && fieldFits(situation, needed)) {
                return Optional.of(new Match(exercise, variant, i + 1, needed));
            }
        }
        return Optional.empty();
    }

    static boolean topicFits(Situation situation, Exercise exercise) {
        return situation.topic() == null || situation.topic() == exercise.topic;
    }

    static boolean fieldFits(Situation situation, FieldSize needed) {
        return situation.field() == null || needed.fitsInto(situation.field());
    }

    static boolean materialFits(Situation situation, Exercise exercise) {
        if (situation.materials() == null) {
            return true;
        }
        for (Material material : exercise.materials) {
            int available = situation.materials().getOrDefault(material.type, 0);
            if (available < material.quantity) {
                return false;
            }
        }
        return true;
    }
}
