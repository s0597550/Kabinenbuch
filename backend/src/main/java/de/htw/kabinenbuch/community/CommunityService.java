package de.htw.kabinenbuch.community;

import de.htw.kabinenbuch.common.BadRequestException;
import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.ExerciseDto;
import de.htw.kabinenbuch.library.ExerciseRepository;
import de.htw.kabinenbuch.library.ExerciseService;
import de.htw.kabinenbuch.library.Folder;
import de.htw.kabinenbuch.library.FolderService;
import de.htw.kabinenbuch.library.Material;
import de.htw.kabinenbuch.library.Variant;
import de.htw.kabinenbuch.media.MediaLink;
import de.htw.kabinenbuch.user.AppUser;
import de.htw.kabinenbuch.visibility.Visibility;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.Objects;

/**
 * Community-Komponente: Bewerten (Daumen hoch/runter) und Übernehmen öffentlicher Übungen.
 */
@ApplicationScoped
public class CommunityService {

    @Inject
    ExerciseService exerciseService;

    @Inject
    ExerciseRepository exercises;

    @Inject
    FolderService folderService;

    @Inject
    RatingRepository ratings;

    /**
     * Setzt oder ändert die eigene Bewertung. Eigene Übungen können nicht bewertet werden.
     */
    @Transactional
    public RatingSummary rate(AppUser user, long exerciseId, int value) {
        Exercise exercise = exerciseService.findVisible(user, exerciseId);
        if (Objects.equals(exercise.owner.id, user.id)) {
            throw new BadRequestException("Eigene Übungen kannst du nicht bewerten");
        }
        Rating rating = ratings.findBy(user, exercise).orElseGet(() -> {
            Rating r = new Rating();
            r.user = user;
            r.exercise = exercise;
            return r;
        });
        rating.value = (short) value;
        ratings.persist(rating);
        return refreshCounts(exercise, value);
    }

    /** Nimmt die eigene Bewertung zurück (falls vorhanden). */
    @Transactional
    public RatingSummary removeRating(AppUser user, long exerciseId) {
        Exercise exercise = exerciseService.findVisible(user, exerciseId);
        ratings.findBy(user, exercise).ifPresent(ratings::delete);
        return refreshCounts(exercise, null);
    }

    /**
     * Übernimmt eine sichtbare Übung als private Kopie in einen eigenen Ordner.
     * Die Kopie verweist auf das Original; das Original zählt seine Übernahmen.
     */
    @Transactional
    public ExerciseDto copy(AppUser user, long exerciseId, long folderId) {
        Exercise original = exerciseService.findVisible(user, exerciseId);
        Folder target = folderService.findEditable(user, folderId);

        Exercise copy = new Exercise();
        copy.owner = user;
        copy.folder = target;
        copy.visibility = Visibility.PRIVATE;
        copy.basedOn = original;
        copy.title = original.title;
        copy.description = original.description;
        copy.topic = original.topic;
        copy.ageGroup = original.ageGroup;
        copy.minPlayers = original.minPlayers;
        copy.maxPlayers = original.maxPlayers;
        copy.fieldSize = original.fieldSize;
        copy.durationMinutes = original.durationMinutes;
        copy.diagramJson = original.diagramJson;
        copy.trainingDialogId = original.trainingDialogId;
        original.materials.forEach(m -> copy.materials.add(new Material(m.type, m.quantity)));
        original.variants.forEach(v -> copy.variants.add(
                new Variant(v.minPlayers, v.maxPlayers, v.fieldSize, v.description)));
        original.mediaLinks.forEach(l -> copy.mediaLinks.add(new MediaLink(l.url, l.platform, l.videoId)));
        exercises.persist(copy);
        exercises.flush();

        original.copyCount = (int) exercises.count("basedOn", original);
        return exerciseService.toDto(copy, user);
    }

    /** Zähler aus der Bewertungstabelle neu berechnen, damit sie nie auseinanderlaufen. */
    private RatingSummary refreshCounts(Exercise exercise, Integer myRating) {
        ratings.flush();
        exercise.likeCount = ratings.countValue(exercise, 1);
        exercise.dislikeCount = ratings.countValue(exercise, -1);
        return new RatingSummary(exercise.likeCount, exercise.dislikeCount, myRating);
    }
}
