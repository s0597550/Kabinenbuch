package de.htw.kabinenbuch.search;

import de.htw.kabinenbuch.diagram.DiagramValidator;
import de.htw.kabinenbuch.library.AgeGroup;
import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.visibility.Visibility;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Such-Komponente: findet öffentliche Übungen anhand der Filter der Startseite.
 * Öffentlich ist eine Übung, wenn sie selbst oder ihr Ordner veröffentlicht wurde
 * (gleiche Regel wie in der Sichtbarkeits-Komponente).
 */
@ApplicationScoped
public class SearchService {

    @Inject
    EntityManager em;

    @Inject
    DiagramValidator diagrams;

    public DiscoverPage discover(DiscoverFilter filter, int page, int size) {
        Map<String, Object> params = new HashMap<>();
        String where = buildWhere(filter, params);

        TypedQuery<Long> countQuery = em.createQuery(
                "select count(e) from Exercise e join e.folder f where " + where, Long.class);
        params.forEach(countQuery::setParameter);
        long total = countQuery.getSingleResult();

        TypedQuery<Exercise> query = em.createQuery(
                "select e from Exercise e join e.folder f join fetch e.owner where " + where
                        + (filter.popular()
                            ? " order by (e.likeCount - e.dislikeCount) desc, e.copyCount desc, e.createdAt desc, e.id desc"
                            : " order by e.createdAt desc, e.id desc"), Exercise.class);
        params.forEach(query::setParameter);
        List<PublicExerciseDto> items = query
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList()
                .stream()
                .map(e -> PublicExerciseDto.from(e, diagrams.fromJson(e.diagramJson)))
                .toList();
        return new DiscoverPage(items, total, page, size);
    }

    /** Zahlen für die Startseite: öffentliche Übungen und wie viele Trainer etwas geteilt haben. */
    public CommunityStats stats() {
        Object[] row = em.createQuery(
                        "select count(e), count(distinct e.owner) from Exercise e join e.folder f"
                                + " where e.visibility = :public or f.visibility = :public", Object[].class)
                .setParameter("public", Visibility.PUBLIC)
                .getSingleResult();
        return new CommunityStats(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
    }

    /** Anzahl öffentlicher Übungen je Trainingsdialog (für die Übersicht „DFB-Wissen“). */
    public Map<Long, Long> publicCountByTrainingDialog() {
        Map<Long, Long> counts = new HashMap<>();
        em.createQuery("select e.trainingDialogId, count(e) from Exercise e join e.folder f"
                        + " where e.trainingDialogId is not null and (e.visibility = :public or f.visibility = :public)"
                        + " group by e.trainingDialogId", Object[].class)
                .setParameter("public", Visibility.PUBLIC)
                .getResultList()
                .forEach(row -> counts.put((Long) row[0], ((Number) row[1]).longValue()));
        return counts;
    }

    private static String buildWhere(DiscoverFilter filter, Map<String, Object> params) {
        List<String> conditions = new ArrayList<>();
        conditions.add("(e.visibility = :public or f.visibility = :public)");
        params.put("public", Visibility.PUBLIC);

        if (filter.text() != null && !filter.text().isBlank()) {
            conditions.add("lower(e.title) like :text");
            params.put("text", "%" + filter.text().trim().toLowerCase(Locale.ROOT) + "%");
        }
        if (filter.ownerId() != null) {
            conditions.add("e.owner.id = :ownerId");
            params.put("ownerId", filter.ownerId());
        }
        if (filter.trainingDialogId() != null) {
            conditions.add("e.trainingDialogId = :dialogId");
            params.put("dialogId", filter.trainingDialogId());
        }
        if (filter.topic() != null) {
            conditions.add("e.topic = :topic");
            params.put("topic", filter.topic());
        }
        if (filter.ageGroup() != null) {
            // Übungen für „alle Altersklassen“ passen immer
            conditions.add("e.ageGroup in (:age, :allAges)");
            params.put("age", filter.ageGroup());
            params.put("allAges", AgeGroup.ALLE);
        }
        if (filter.field() != null) {
            conditions.add("e.fieldSize in (:fields)");
            params.put("fields", fittingSizes(filter.field()));
        }
        if (filter.players() != null) {
            conditions.add("((e.minPlayers <= :players and e.maxPlayers >= :players) or exists ("
                    + "select 1 from Exercise e2 join e2.variants v where e2.id = e.id"
                    + " and v.minPlayers <= :players and v.maxPlayers >= :players))");
            params.put("players", filter.players());
        }
        return String.join(" and ", conditions);
    }

    /** Alle Platzgrößen, die auf den verfügbaren Platz passen (Viertel &lt; Halb &lt; Ganz). */
    static List<FieldSize> fittingSizes(FieldSize available) {
        return Arrays.stream(FieldSize.values()).filter(s -> s.fitsInto(available)).toList();
    }
}
