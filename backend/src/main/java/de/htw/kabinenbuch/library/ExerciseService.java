package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.common.BadRequestException;
import de.htw.kabinenbuch.common.NotFoundException;
import de.htw.kabinenbuch.diagram.DiagramValidator;
import de.htw.kabinenbuch.media.MediaLink;
import de.htw.kabinenbuch.media.MediaLinkService;
import de.htw.kabinenbuch.user.AppUser;
import de.htw.kabinenbuch.visibility.Visibility;
import de.htw.kabinenbuch.visibility.VisibilityPolicy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Fachlogik für Übungen (Komponente Übungsbibliothek).
 */
@ApplicationScoped
public class ExerciseService {

    @Inject
    ExerciseRepository exercises;

    @Inject
    FolderService folderService;

    @Inject
    VisibilityPolicy visibility;

    @Inject
    MediaLinkService mediaLinkService;

    @Inject
    RatingLookup ratings;

    @Inject
    DiagramValidator diagrams;

    @Inject
    DialogLookup dialogs;

    /** Übungen eines Ordners, gefiltert nach dem, was der Nutzer sehen darf. */
    public List<ExerciseSummaryDto> listInFolder(AppUser viewer, long folderId) {
        Folder folder = folderService.findVisible(viewer, folderId);
        return exercises.listByFolder(folder).stream()
                .filter(e -> visibility.canView(viewer, e))
                .map(ExerciseSummaryDto::from)
                .toList();
    }

    public ExerciseDto get(AppUser viewer, long id) {
        return toDto(findVisible(viewer, id), viewer);
    }

    /** Vollständige Ausgabe inklusive eigener Bewertung und Verweis auf das Original. */
    public ExerciseDto toDto(Exercise exercise, AppUser viewer) {
        Integer myRating = viewer == null ? null : ratings.ratingOf(viewer, exercise);
        boolean basedOnVisible = exercise.basedOn != null && visibility.canView(viewer, exercise.basedOn);
        return ExerciseDto.from(exercise, viewer, myRating, basedOnVisible, diagrams.fromJson(exercise.diagramJson),
                exercise.trainingDialogId == null ? null : dialogs.find(exercise.trainingDialogId).orElse(null));
    }

    @Transactional
    public ExerciseDto create(AppUser user, ExerciseRequest request) {
        Folder folder = folderService.findEditable(user, request.folderId());
        List<MediaLink> links = mediaLinkService.parseAll(request.mediaLinksOrEmpty());
        Exercise exercise = new Exercise();
        exercise.owner = user;
        apply(exercise, folder, request, links);
        exercise.diagramJson = diagrams.toJson(request.diagram());
        exercise.trainingDialogId = checkedDialogId(request.trainingDialogId());
        exercises.persist(exercise);
        return toDto(exercise, user);
    }

    @Transactional
    public ExerciseDto update(AppUser user, long id, ExerciseRequest request) {
        Exercise exercise = findEditable(user, id);
        Folder folder = folderService.findEditable(user, request.folderId());
        List<MediaLink> links = mediaLinkService.parseAll(request.mediaLinksOrEmpty());
        apply(exercise, folder, request, links);
        exercise.diagramJson = diagrams.toJson(request.diagram());
        exercise.trainingDialogId = checkedDialogId(request.trainingDialogId());
        exercises.flush();
        return toDto(exercise, user);
    }

    /** Einzelne Übung veröffentlichen oder wieder privat machen. */
    @Transactional
    public ExerciseDto setVisibility(AppUser user, long id, Visibility visibility) {
        Exercise exercise = findEditable(user, id);
        exercise.visibility = visibility;
        exercises.flush();
        return toDto(exercise, user);
    }

    @Transactional
    public void delete(AppUser user, long id) {
        Exercise exercise = findEditable(user, id);
        Exercise original = exercise.basedOn;
        exercises.delete(exercise);
        if (original != null) {
            exercises.flush();
            original.copyCount = (int) exercises.count("basedOn", original);
        }
    }

    public Exercise findVisible(AppUser viewer, long id) {
        return exercises.findByIdOptional(id)
                .filter(e -> visibility.canView(viewer, e))
                .orElseThrow(() -> new NotFoundException("Übung nicht gefunden"));
    }

    public Exercise findEditable(AppUser user, long id) {
        return exercises.findByIdOptional(id)
                .filter(e -> visibility.canEdit(user, e))
                .orElseThrow(() -> new NotFoundException("Übung nicht gefunden"));
    }

    /** Prüft, ob der angegebene Trainingsdialog existiert. */
    private Long checkedDialogId(Long id) {
        if (id == null) {
            return null;
        }
        return dialogs.find(id).map(DialogRef::id)
                .orElseThrow(() -> new BadRequestException("Trainingsdialog nicht gefunden"));
    }

    /** Überträgt die Eingaben auf die Entität; Material und Varianten werden komplett ersetzt. */
    private static void apply(Exercise exercise, Folder folder, ExerciseRequest request, List<MediaLink> links) {
        exercise.folder = folder;
        exercise.title = request.title().trim();
        exercise.description = FolderService.blankToNull(request.description());
        exercise.topic = request.topic();
        exercise.ageGroup = request.ageGroup();
        exercise.minPlayers = request.minPlayers();
        exercise.maxPlayers = request.maxPlayers();
        exercise.fieldSize = request.fieldSize();
        exercise.durationMinutes = request.durationMinutes();
        exercise.materials.clear();
        request.materialsOrEmpty().forEach(m -> exercise.materials.add(m.toEntity()));
        exercise.variants.clear();
        request.variantsOrEmpty().forEach(v -> exercise.variants.add(v.toEntity()));
        exercise.mediaLinks.clear();
        exercise.mediaLinks.addAll(links);
    }
}
