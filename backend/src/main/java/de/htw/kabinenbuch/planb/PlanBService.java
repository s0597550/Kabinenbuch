package de.htw.kabinenbuch.planb;

import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.user.AppUser;
import de.htw.kabinenbuch.visibility.Visibility;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Plan-B-Komponente: sammelt die Kandidaten (eigene und auf Wunsch öffentliche Übungen),
 * lässt die {@link MatchingStrategy} entscheiden und sortiert das Ergebnis.
 */
@ApplicationScoped
public class PlanBService {

    static final int MAX_RESULTS = 30;

    @Inject
    EntityManager em;

    @Inject
    MatchingStrategy strategy;

    public List<PlanBMatchDto> find(AppUser user, PlanBRequest request) {
        Situation situation = request.toSituation();
        List<Exercise> candidates = new ArrayList<>(ownExercises(user, situation));
        if (request.searchPublic()) {
            candidates.addAll(publicExercisesOfOthers(user, situation));
        }
        return strategy.match(situation, candidates).stream()
                .sorted(order(user))
                .limit(MAX_RESULTS)
                .map(m -> PlanBMatchDto.from(m, isOwn(user, m.exercise())))
                .toList();
    }

    /**
     * Reihenfolge: eigene vor öffentlichen, direkte Treffer vor Varianten,
     * dann nach Beliebtheit (Daumen hoch minus runter), dann alphabetisch.
     */
    static Comparator<Match> order(AppUser user) {
        return Comparator
                .comparing((Match m) -> !isOwn(user, m.exercise()))
                .thenComparing(m -> !m.direct())
                .thenComparing(m -> -(m.exercise().likeCount - m.exercise().dislikeCount))
                .thenComparing(m -> m.exercise().title.toLowerCase());
    }

    private static boolean isOwn(AppUser user, Exercise exercise) {
        return Objects.equals(user.id, exercise.owner.id);
    }

    private List<Exercise> ownExercises(AppUser user, Situation situation) {
        String jpql = "select e from Exercise e join fetch e.owner where e.owner = :user"
                + (situation.topic() != null ? " and e.topic = :topic" : "");
        TypedQuery<Exercise> query = em.createQuery(jpql, Exercise.class).setParameter("user", user);
        if (situation.topic() != null) {
            query.setParameter("topic", situation.topic());
        }
        return query.getResultList();
    }

    /** Öffentliche Übungen anderer – gleiche Regel wie in der Sichtbarkeits-Komponente. */
    private List<Exercise> publicExercisesOfOthers(AppUser user, Situation situation) {
        String jpql = "select e from Exercise e join e.folder f join fetch e.owner where e.owner <> :user"
                + " and (e.visibility = :public or f.visibility = :public)"
                + (situation.topic() != null ? " and e.topic = :topic" : "");
        TypedQuery<Exercise> query = em.createQuery(jpql, Exercise.class)
                .setParameter("user", user)
                .setParameter("public", Visibility.PUBLIC)
                .setMaxResults(500);
        if (situation.topic() != null) {
            query.setParameter("topic", situation.topic());
        }
        return query.getResultList();
    }
}
