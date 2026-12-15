package de.htw.kabinenbuch.knowledge;

import de.htw.kabinenbuch.common.ConflictException;
import de.htw.kabinenbuch.common.NotFoundException;
import de.htw.kabinenbuch.library.Topic;
import de.htw.kabinenbuch.search.DiscoverFilter;
import de.htw.kabinenbuch.search.SearchService;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Fachlogik der Komponente „DFB-Wissen“: Trainingsdialoge und Spielphilosophie.
 * Lesen darf jeder, ändern nur Admins (geprüft in {@link KnowledgeResource}).
 */
@ApplicationScoped
public class KnowledgeService {

    static final int MAX_EXERCISES_PER_DIALOG = 50;

    @Inject
    SearchService searchService;

    /** Alle Trainingsdialoge, neueste zuerst, optional gefiltert nach Suchtext und Thema. */
    public List<TrainingDialogDto> dialogs(String text, Topic topic) {
        String needle = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        Map<Long, Long> counts = searchService.publicCountByTrainingDialog();
        return TrainingDialog.<TrainingDialog>listAll(Sort.descending("number")).stream()
                .filter(d -> topic == null || topic == d.topic)
                .filter(d -> needle.isEmpty() || matches(d, needle))
                .map(d -> TrainingDialogDto.from(d, counts.getOrDefault(d.id, 0L)))
                .toList();
    }

    public TrainingDialogDetailDto dialog(Long id) {
        TrainingDialog d = find(id);
        var page = searchService.discover(DiscoverFilter.byTrainingDialog(id), 0, MAX_EXERCISES_PER_DIALOG);
        return new TrainingDialogDetailDto(TrainingDialogDto.from(d, page.total()), page.items());
    }

    @Transactional
    public TrainingDialogDto create(TrainingDialogRequest request) {
        checkNumberFree(request.number(), null);
        TrainingDialog d = new TrainingDialog();
        apply(d, request);
        d.persist();
        return TrainingDialogDto.from(d, 0);
    }

    @Transactional
    public TrainingDialogDto update(Long id, TrainingDialogRequest request) {
        TrainingDialog d = find(id);
        checkNumberFree(request.number(), id);
        apply(d, request);
        return TrainingDialogDto.from(d, searchService.publicCountByTrainingDialog().getOrDefault(id, 0L));
    }

    /** Löscht den Dialog; zugeordnete Übungen bleiben erhalten (Zuordnung wird in der Datenbank entfernt). */
    @Transactional
    public void delete(Long id) {
        find(id).delete();
    }

    public List<PhilosophySectionDto> philosophy() {
        return PhilosophySection.<PhilosophySection>listAll(Sort.ascending("position", "id")).stream()
                .map(PhilosophySectionDto::from)
                .toList();
    }

    @Transactional
    public PhilosophySectionDto createSection(PhilosophySectionRequest request) {
        PhilosophySection s = new PhilosophySection();
        apply(s, request);
        s.persist();
        return PhilosophySectionDto.from(s);
    }

    @Transactional
    public PhilosophySectionDto updateSection(Long id, PhilosophySectionRequest request) {
        PhilosophySection s = PhilosophySection.<PhilosophySection>findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Abschnitt nicht gefunden"));
        apply(s, request);
        return PhilosophySectionDto.from(s);
    }

    @Transactional
    public void deleteSection(Long id) {
        if (!PhilosophySection.deleteById(id)) {
            throw new NotFoundException("Abschnitt nicht gefunden");
        }
    }

    TrainingDialog find(Long id) {
        return TrainingDialog.<TrainingDialog>findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Trainingsdialog nicht gefunden"));
    }

    private static boolean matches(TrainingDialog d, String needle) {
        return contains(d.title, needle) || contains(d.summary, needle) || contains(d.keyPoints, needle)
                || String.valueOf(d.number).equals(needle);
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private static void checkNumberFree(int number, Long ownId) {
        TrainingDialog existing = TrainingDialog.find("number", number).firstResult();
        if (existing != null && !existing.id.equals(ownId)) {
            throw new ConflictException("Es gibt schon einen Trainingsdialog Nr. " + number);
        }
    }

    private static void apply(TrainingDialog d, TrainingDialogRequest r) {
        d.number = r.number();
        d.title = r.title().trim();
        d.heldOn = r.heldOn();
        d.period = blankToNull(r.period());
        d.summary = r.summary().trim();
        d.keyPoints = blankToNull(r.keyPoints());
        d.topic = r.topic();
        d.audience = blankToNull(r.audience());
        d.sourceUrl = blankToNull(r.sourceUrl());
    }

    private static void apply(PhilosophySection s, PhilosophySectionRequest r) {
        s.position = r.position();
        s.title = r.title().trim();
        s.body = r.body().trim();
        s.sourceUrl = blankToNull(r.sourceUrl());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
